package com.example.android_test1.lab4

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.android_test1.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

/**
 * 实验四 · 实验一：Photo Picker 图片选择与预览
 *
 * 涉及的知识点：
 * - 跨应用 Activity 的启动与交互：相机/相册不是本应用实现的，而是系统照片选择器
 * - 隐式 Intent 与系统选择器的关联：ActivityResultContracts.PickVisualMedia 内部
 *   在 Android 13+ 发起 MediaStore.ACTION_PICK_IMAGES，低版本自动回退到
 *   ACTION_OPEN_DOCUMENT（不申请存储权限也能选图）
 * - Activity 返回结果：用 Activity Result API 拿回选中图片的 URI
 * - URI 与媒体访问：拿到的不是图片文件本身，而是一个 content:// URI，
 *   用 ImageView.setImageURI() 让 ContentResolver 去读
 */
class PhotoPickerActivity : AppCompatActivity() {

    private lateinit var ivPreview: ImageView
    private lateinit var layoutPlaceholder: View
    private lateinit var btnPick: MaterialButton

    /** 已选图片的 URI，用于屏幕旋转后恢复 */
    private var imageUri: Uri? = null

    /**
     * 注册图片选择的结果回调。
     * PickVisualMedia 只请求"图片"这一种媒体类型，系统会挑最合适的选择器：
     * Android 13+ 用系统 Photo Picker，Android 11/12 走 Play 服务提供的回退，
     * 更早的版本用 ACTION_OPEN_DOCUMENT。
     */
    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) {
            // 用户取消了选择
            Toast.makeText(this, R.string.lab4_toast_pick_cancelled, Toast.LENGTH_SHORT).show()
        } else {
            showImage(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.lab4_photo_picker)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationIcon(R.drawable.lab4_ic_back)
        toolbar.setNavigationOnClickListener { finish() }

        ivPreview = findViewById(R.id.iv_preview)
        layoutPlaceholder = findViewById(R.id.layout_placeholder)
        btnPick = findViewById(R.id.btn_pick)

        // 屏幕旋转等重建场景：恢复已选图片
        savedInstanceState?.getString(KEY_URI)?.let { showImage(Uri.parse(it)) }

        btnPick.setOnClickListener { launchPicker() }
    }

    /**
     * 拉起系统照片选择器。
     */
    private fun launchPicker() {
        try {
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } catch (e: ActivityNotFoundException) {
            // 极少数设备上没有任何可用的图片选择器
            Toast.makeText(this, R.string.lab4_toast_no_picker, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 把选中的图片显示到预览区，并把按钮文字改成"重新选择"。
     */
    private fun showImage(uri: Uri) {
        // 尽量把访问权限持久化（部分 provider 支持），失败也不影响本次显示
        try {
            contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: Exception) {
            // Photo Picker 返回的 URI 通常只授予临时权限，忽略即可
        }

        imageUri = uri
        ivPreview.setImageURI(uri)
        ivPreview.visibility = View.VISIBLE
        layoutPlaceholder.visibility = View.GONE
        btnPick.setText(R.string.lab4_repick_image)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        imageUri?.let { outState.putString(KEY_URI, it.toString()) }
    }

    companion object {
        private const val KEY_URI = "selected_image_uri"
    }
}
