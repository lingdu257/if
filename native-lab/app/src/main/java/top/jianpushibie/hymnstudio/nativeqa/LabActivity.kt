package top.jianpushibie.hymnstudio.nativeqa

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle

/** Independent P03-A source-derived lab. P02 journal stays active. */
class LabActivity : Activity() {
    private var main:H37Main?=null
    private var modernBack: android.window.OnBackInvokedCallback? = null
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        LabJournal.event("activity.create")
        if(android.os.Build.VERSION.SDK_INT>=30)window.setDecorFitsSystemWindows(false)
        LabJournal.event("p03.native.construct.begin")
        main=H37Main(this){exportDiagnostics()}
        LabJournal.event("p03.native.construct.end")
        setContentView(main!!.create())
        LabJournal.event("p03.native.set_content_view.end")
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            val callback = android.window.OnBackInvokedCallback {
                LabJournal.event("activity.back_invoked")
                if (main?.back() != true) {
                    if (!isTaskRoot || !moveTaskToBack(true)) finish()
                }
            }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback)
            modernBack = callback
        }
        LabJournal.event("activity.content_ready")
        if(state?.getBoolean("lab.stage.open")==true)main?.restoreStage()
    }
    override fun onSaveInstanceState(outState:Bundle){
        outState.putBoolean("lab.stage.open",main?.stageIsOpen()==true)
        super.onSaveInstanceState(outState)
    }
    private fun exportDiagnostics(){
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            type="application/json"
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_TITLE,"HymnStudio-NativeQA-diagnostics.jsonl")
        },41)
    }
    // API 33+ is registered via OnBackInvokedDispatcher. This path supports API 24–32.
    @SuppressLint("GestureBackNavigation")
    @Deprecated("Legacy back dispatch retained for API 24-32")
    override fun onBackPressed(){if(main?.back()!=true)super.onBackPressed()}
    override fun onDestroy() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            modernBack?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
            modernBack = null
        }
        main?.destroy(); main=null; super.onDestroy()
    }
    override fun onResume() { super.onResume(); LabJournal.event("activity.resume") }
    override fun onPause() { LabJournal.event("activity.pause"); super.onPause() }
    override fun onStop() { LabJournal.event("activity.stop"); super.onStop() }
    @Deprecated("Activity result is intentionally limited to a user-chosen log file")
    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request,result,data)
        if (request != 41 || result != RESULT_OK) return
        val uri = data?.data ?: return
        Thread {
            val ok = runCatching {
                contentResolver.openOutputStream(uri,"w")?.use { it.write(LabJournal.snapshot()) }
                    ?: error("no output stream")
            }.isSuccess
            LabJournal.event(if(ok) "diagnostics.export_ok" else "diagnostics.export_failed")
            runOnUiThread {
                android.widget.Toast.makeText(this, if(ok) "已导出日志" else "导出失败",android.widget.Toast.LENGTH_SHORT).show()
            }
        }.start()
    }
}
