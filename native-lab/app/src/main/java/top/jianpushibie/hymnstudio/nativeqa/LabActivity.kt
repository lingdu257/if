package top.jianpushibie.hymnstudio.nativeqa

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** P02 startup only. This is intentionally not a claimed recreation of the old UI. */
class LabActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        LabJournal.event("activity.create")
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32,32,32,32)
            setBackgroundColor(Color.rgb(16,31,46))
        }
        root.addView(TextView(this).apply {
            text = "圣诗工坊·原生测试"
            textSize = 24f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "P02 隔离启动验证\n功能尚未迁移 · 无网络权限\n"+BuildConfig.LAB_COMMIT.take(8)
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(154,218,225))
        })
        root.addView(Button(this).apply {
            text = "导出本地诊断日志"
            setOnClickListener {
                startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    type="application/json"
                    addCategory(Intent.CATEGORY_OPENABLE)
                    putExtra(Intent.EXTRA_TITLE,"HymnStudio-NativeQA-diagnostics.jsonl")
                }, 41)
            }
        })
        setContentView(root)
        LabJournal.event("activity.content_ready")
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
