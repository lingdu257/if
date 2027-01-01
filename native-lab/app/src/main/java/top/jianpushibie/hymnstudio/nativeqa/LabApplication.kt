package top.jianpushibie.hymnstudio.nativeqa

import android.app.Application
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors

/** Test-only diagnostics. No user text, path, tokens, or full exception messages are recorded. */
class LabApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LabJournal.init(this)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, failure ->
            LabJournal.crash(thread, failure)
            previous?.uncaughtException(thread, failure)
                ?: android.os.Process.killProcess(android.os.Process.myPid())
        }
    }
}
internal object LabJournal {
    private const val MAX_BYTES = LabLogPolicy.MAX_BYTES
    private val queue = Executors.newSingleThreadExecutor()
    private var folder: File? = null
    private val start = SystemClock.elapsedRealtime()
    private val session = UUID.randomUUID().toString()
    fun init(ctx: Context) {
        folder = File(ctx.filesDir, "lab-diagnostics")
        event("process.start")
        if (Build.VERSION.SDK_INT >= 30) {
            queue.execute {
                runCatching {
                    val manager = ctx.getSystemService(ActivityManager::class.java)
                    val previous = manager.getHistoricalProcessExitReasons(ctx.packageName, 0, 1).firstOrNull()
                    if (previous != null) append(base("previous.exit", Thread.currentThread()).put("reason", previous.reason).put("status", previous.status).put("timestamp", previous.timestamp))
                }
            }
        }
    }
    private fun base(event: String, thread: Thread) = JSONObject()
        .put("schema", 1).put("event", event).put("utc_ms", System.currentTimeMillis())
        .put("elapsed_ms", SystemClock.elapsedRealtime()-start)
        .put("session", session).put("thread_id", thread.id)
        .put("package", BuildConfig.APPLICATION_ID).put("version", BuildConfig.VERSION_NAME)
        .put("version_code", BuildConfig.VERSION_CODE).put("commit", BuildConfig.LAB_COMMIT)
        .put("sdk", Build.VERSION.SDK_INT).put("abi", Build.SUPPORTED_ABIS.joinToString(","))
        .put("source_patch", JSONObject.NULL).put("signed_patch", JSONObject.NULL)
    fun event(label: String) {
        runCatching {
            val entry = base(label, Thread.currentThread())
            queue.execute { runCatching { append(entry) } }
        }
    }
    fun crash(thread: Thread, error: Throwable) {
        runCatching {
            val chain = org.json.JSONArray()
            var cur: Throwable? = error
            repeat(4) {
                val ex = cur ?: return@repeat
                chain.put(JSONObject().put("type", ex.javaClass.name)
                    .put("frames", org.json.JSONArray(ex.stackTrace.take(32).map { it.toString() })))
                cur = ex.cause?.takeUnless { it === ex }
            }
            append(base("process.uncaught", thread).put("causes", chain))
        }
    }
    @Synchronized private fun append(entry: JSONObject) {
        val dir = folder ?: return
        if (!dir.exists() && !dir.mkdirs()) return
        val active = File(dir, "active.jsonl")
        val previous = File(dir, "previous.jsonl")
        val line = entry.toString()+"\n"
        val entryBytes = line.toByteArray(Charsets.UTF_8).size.toLong()
        if (!LabLogPolicy.acceptsEntry(entryBytes)) return
        if (LabLogPolicy.shouldRotate(active.length(), entryBytes)) {
            if (previous.exists() && !previous.delete()) return
            if (!active.renameTo(previous)) return
        }
        active.appendText(line, Charsets.UTF_8)
    }
    @Synchronized fun snapshot(): ByteArray {
        val dir = folder ?: return ByteArray(0)
        return listOf("previous.jsonl","active.jsonl").map { File(dir,it) }
            .filter { it.isFile && it.length() <= MAX_BYTES }
            .fold(ByteArray(0)) { bytes,file -> bytes+file.readBytes() }
    }
}
