package com.example.android_test1.lab4

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.android_test1.R
import com.google.android.material.appbar.MaterialToolbar

/**
 * 实验四 · 实验二：使用隐式 Intent 调用系统应用（Intent 工具箱）
 *
 * 七个按钮对应七种常见 Intent 用法，重点是把 Action、Data、Category、MIME Type
 * 组合成正确的隐式 Intent：
 *
 * | 按钮         | Action            | Data                         | 说明                        |
 * |--------------|-------------------|------------------------------|-----------------------------|
 * | 打开网页     | ACTION_VIEW       | https://...                  | 交给浏览器                  |
 * | 打开拨号界面 | ACTION_DIAL       | tel:10086                    | 只填号码，不直接拨号        |
 * | 编辑短信     | ACTION_SENDTO     | smsto:10086 + sms_body       | 预填内容，不直接发送        |
 * | 打开地图     | ACTION_VIEW       | geo:0,0?q=地址               | 交给地图应用搜索            |
 * | 编辑邮件     | ACTION_SENDTO     | mailto:...?subject=&body=    | 预填收件人/主题/正文        |
 * | 分享文本     | ACTION_SEND       | text/plain + EXTRA_TEXT      | 系统分享面板                |
 * | 打开系统设置 | ACTION_SETTINGS   | 无                           | 进入设备设置                |
 *
 * 目标应用缺失时会抛 ActivityNotFoundException（例如设备没装地图），
 * 这里统一捕获并提示，避免应用崩溃。
 */
class IntentToolboxActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.lab4_intent_toolbox)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationIcon(R.drawable.lab4_ic_back)
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<View>(R.id.btn_web).setOnClickListener { openWeb() }
        findViewById<View>(R.id.btn_dial).setOnClickListener { openDial() }
        findViewById<View>(R.id.btn_sms).setOnClickListener { openSms() }
        findViewById<View>(R.id.btn_map).setOnClickListener { openMap() }
        findViewById<View>(R.id.btn_mail).setOnClickListener { openMail() }
        findViewById<View>(R.id.btn_share).setOnClickListener { shareText() }
        findViewById<View>(R.id.btn_settings).setOnClickListener { openSettings() }
    }

    /** 打开网页：ACTION_VIEW + https 地址，由浏览器响应 */
    private fun openWeb() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.lab4_web_url)))
        launch(intent)
    }

    /** 打开拨号界面：ACTION_DIAL 只填入号码，不会直接拨出（不需要 CALL_PHONE 权限） */
    private fun openDial() {
        val uri = Uri.parse("tel:" + getString(R.string.lab4_dial_number))
        launch(Intent(Intent.ACTION_DIAL, uri))
    }

    /** 编辑短信：ACTION_SENDTO + smsto: 号码，正文放在 sms_body 里 */
    private fun openSms() {
        val uri = Uri.parse("smsto:" + getString(R.string.lab4_sms_number))
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            putExtra("sms_body", getString(R.string.lab4_sms_body))
        }
        launch(intent)
    }

    /** 打开地图：geo: 协议，q 参数是搜索关键字 */
    private fun openMap() {
        val query = Uri.encode(getString(R.string.lab4_map_query))
        launch(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")))
    }

    /**
     * 编辑邮件：ACTION_SENDTO + mailto，主题和正文要作为 URI 的 query 参数传，
     * 用 EXTRA_SUBJECT 这种写法大多数邮件客户端不会读。
     */
    private fun openMail() {
        val to = getString(R.string.lab4_mail_to)
        val subject = Uri.encode(getString(R.string.lab4_mail_subject))
        val body = Uri.encode(getString(R.string.lab4_mail_body))
        val uri = Uri.parse("mailto:$to?subject=$subject&body=$body")
        launch(Intent(Intent.ACTION_SENDTO, uri))
    }

    /** 分享文本：ACTION_SEND + MIME 类型 text/plain，外面再包一层 createChooser */
    private fun shareText() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getString(R.string.lab4_share_text))
        }
        launch(Intent.createChooser(send, getString(R.string.lab4_share_title)))
    }

    /** 打开系统设置：Settings.ACTION_SETTINGS */
    private fun openSettings() {
        launch(Intent(Settings.ACTION_SETTINGS))
    }

    /**
     * 统一的安全启动：设备上没有匹配的应用时给出提示，而不是崩溃。
     */
    private fun launch(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.lab4_toast_no_app, Toast.LENGTH_SHORT).show()
        }
    }
}
