package com.bipin.downloadar

import android.app.Activity
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Gravity
import android.widget.*
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var urlInput: EditText
    private lateinit var statusView: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnVideo: Button
    private lateinit var btnPhoto: Button
    private lateinit var btnMp3: Button
    private lateinit var startBtn: Button

    private var selectedMode = "VIDEO"
    private var engineReady = false
    private var isDownloading = false
    private var lastClip = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(18), dp(28), dp(18), dp(16))
        }

        root.addView(TextView(this).apply {
            text = "DOWNLOADAR"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })

        root.addView(TextView(this).apply {
            text = "Next-Gen All-Media Engine (Real In-App)"
            setTextColor(Color.parseColor("#888888"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(18))
        })

        val linkBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = cardBg("#0A0A0A", "#00E5FF")
        }
        linkBox.addView(TextView(this).apply {
            text = "AUTO LINK CAPTURE ACTIVE"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
        })
        urlInput = EditText(this).apply {
            hint = "Paste link or auto-detected..."
            setHintTextColor(Color.parseColor("#666666"))
            setTextColor(Color.WHITE)
            textSize = 13f
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(0, dp(8), 0, dp(4))
        }
        linkBox.addView(urlInput)
        root.addView(linkBox)

        val fmtBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(12))
            background = cardBg("#0A0A0A", "#00E5FF")
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
        }
        fmtBox.addView(TextView(this).apply {
            text = "SELECT MEDIA FORMAT"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(10))
        })

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        btnVideo = makeFmtBtn("VIDEO") { setMode("VIDEO") }
        btnPhoto = makeFmtBtn("PHOTO") { setMode("PHOTO") }
        btnMp3 = makeFmtBtn("MP3") { setMode("MP3") }
        row.addView(btnVideo)
        row.addView(space(dp(8)))
        row.addView(btnPhoto)
        row.addView(space(dp(8)))
        row.addView(btnMp3)
        fmtBox.addView(row)
        root.addView(fmtBox)

        startBtn = Button(this).apply {
            text = "START FAST DOWNLOAD"
            setTextColor(Color.BLACK)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#00E5FF"))
                cornerRadius = dp(12).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply { topMargin = dp(16) }
            setOnClickListener { startDownload(urlInput.text.toString().trim()) }
        }
        root.addView(startBtn)

        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(16)
            ).apply { topMargin = dp(12) }
        }
        root.addView(progressBar)

        statusView = TextView(this).apply {
            text = "Status: Initializing real media engine..."
            setTextColor(Color.parseColor("#E0E0E0"))
            textSize = 12.5f
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = cardBg("#0A0A0A", "#00E5FF")
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply { topMargin = dp(10) }
        }
        root.addView(statusView)

        root.addView(TextView(this).apply {
            text = "◈ Crafted by Bipin Kumar"
            setTextColor(Color.parseColor("#666666"))
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(4))
        })

        setContentView(root)
        setMode("VIDEO")
        initEngine()
        handleIntent(intent)
        captureClipboard(false)
    }

    private fun initEngine() {
        thread {
            try {
                YoutubeDL.getInstance().init(application)
                FFmpeg.getInstance().init(application)
                engineReady = true
                setStatus("Status: Ready! Koi bhi link copy karo ya paste karo.")
            } catch (e: Exception) {
                setStatus("Status: Engine init error: ${e.message}")
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) captureClipboard(false)
    }

    private fun handleIntent(intent: Intent?) {
        val shared = intent?.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val link = Regex("https?://\\S+").find(shared)?.value ?: return
        urlInput.setText(link)
        setStatus("Status: Shared link captured!")
    }

    private fun captureClipboard(force: Boolean) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val txt = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() ?: return
        val link = Regex("https?://\\S+").find(txt)?.value ?: return
        if (force || link != lastClip) {
            lastClip = link
            urlInput.setText(link)
            setStatus("Status: Auto-detected link from clipboard!")
        }
    }

    private fun startDownload(url: String) {
        if (isDownloading) {
            setStatus("Status: Pehle wala download chal raha hai...")
            return
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            setStatus("Status: Valid http/https link daalo!")
            return
        }
        if (!engineReady && selectedMode != "PHOTO") {
            setStatus("Status: Engine ready ho raha hai, 2 second baad dabao...")
            return
        }

        isDownloading = true
        runOnUiThread {
            progressBar.progress = 0
            startBtn.text = "DOWNLOADING..."
        }

        thread {
            val workDir = File(getExternalFilesDir(null), "work_${System.currentTimeMillis()}").apply { mkdirs() }
            try {
                if (selectedMode == "PHOTO") {
                    setStatus("Status: Original photo download ho rahi hai...")
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = true
                        connectTimeout = 20000
                        readTimeout = 25000
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Android 14; Mobile)")
                    }
                    conn.connect()
                    val ctype = conn.contentType ?: ""
                    if (ctype.startsWith("image/")) {
                        val ext = when {
                            ctype.contains("png", true) -> "png"
                            ctype.contains("webp", true) -> "webp"
                            else -> "jpg"
                        }
                        val outFile = File(workDir, "Photo_${System.currentTimeMillis()}.$ext")
                        conn.inputStream.use { inp -> outFile.outputStream().use { inp.copyTo(it) } }
                        publishToDownloads(outFile, ctype)
                        runOnUiThread { progressBar.progress = 100 }
                        setStatus("Status: ✓ Original Photo saved to Downloads/${outFile.name}")
                        return@thread
                    }
                    conn.disconnect()
                }

                setStatus("Status: Real $selectedMode stream fetch ho raha hai...")
                val req = YoutubeDLRequest(url).apply {
                    addOption("--no-mtime")
                    addOption("--no-playlist")
                    addOption("-o", "${workDir.absolutePath}/%(title).60s.%(ext)s")
                    when (selectedMode) {
                        "MP3" -> {
                            addOption("-x")
                            addOption("--audio-format", "mp3")
                            addOption("--audio-quality", "0")
                        }
                        "PHOTO" -> {
                            addOption("--write-thumbnail")
                            addOption("--skip-download")
                            addOption("--convert-thumbnails", "jpg")
                        }
                        else -> {
                            addOption("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best")
                            addOption("--merge-output-format", "mp4")
                        }
                    }
                }

                YoutubeDL.getInstance().execute(req, "dl_job") { progress: Float, _: Long, line: String ->
                    runOnUiThread {
                        if (progress >= 0f) progressBar.progress = progress.toInt().coerceIn(0, 100)
                        if (line.isNotBlank()) statusView.text = "Status: ${line.take(160)}"
                    }
                }

                val savedFile = workDir.listFiles()
                    ?.filter { it.isFile && it.length() > 1024 && !it.name.endsWith(".part") }
                    ?.maxByOrNull { it.length() }

                if (savedFile == null) {
                    setStatus("Status: Koi original media file nahi mili (private/DRM link ho sakta hai).")
                } else {
                    val mime = when (savedFile.extension.lowercase()) {
                        "mp3" -> "audio/mpeg"
                        "jpg", "jpeg" -> "image/jpeg"
                        "png" -> "image/png"
                        "webp" -> "image/webp"
                        else -> "video/mp4"
                    }
                    publishToDownloads(savedFile, mime)
                    runOnUiThread { progressBar.progress = 100 }
                    setStatus("Status: ✓ DONE! Original file saved:\nDownloads/${savedFile.name} (${savedFile.length() / 1024} KB)")
                }
            } catch (e: Exception) {
                setStatus("Status: Error — ${e.message?.take(220)}")
            } finally {
                workDir.deleteRecursively()
                isDownloading = false
                runOnUiThread { startBtn.text = "START FAST DOWNLOAD" }
            }
        }
    }

    private fun publishToDownloads(src: File, mime: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val cv = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, src.name)
                put(MediaStore.Downloads.MIME_TYPE, mime)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv)
                ?: throw IllegalStateException("Downloads folder write failed")
            contentResolver.openOutputStream(uri)?.use { out ->
                src.inputStream().use { inp -> inp.copyTo(out) }
            }
            cv.clear()
            cv.put(MediaStore.Downloads.IS_PENDING, 0)
            contentResolver.update(uri, cv, null, null)
        } else {
            val dst = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), src.name)
            src.copyTo(dst, overwrite = true)
        }
    }

    private fun setMode(mode: String) {
        selectedMode = mode
        styleFmtBtn(btnVideo, mode == "VIDEO")
        styleFmtBtn(btnPhoto, mode == "PHOTO")
        styleFmtBtn(btnMp3, mode == "MP3")
    }

    private fun makeFmtBtn(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f)
        setOnClickListener { onClick() }
    }

    private fun styleFmtBtn(btn: Button, active: Boolean) {
        btn.setTextColor(if (active) Color.BLACK else Color.parseColor("#00E5FF"))
        btn.background = GradientDrawable().apply {
            setColor(if (active) Color.parseColor("#00E5FF") else Color.parseColor("#080808"))
            setStroke(dp(1), Color.parseColor("#00E5FF"))
            cornerRadius = dp(10).toFloat()
        }
    }

    private fun cardBg(fill: String, stroke: String) = GradientDrawable().apply {
        setColor(Color.parseColor(fill))
        setStroke(dp(1), Color.parseColor(stroke))
        cornerRadius = dp(12).toFloat()
    }

    private fun setStatus(msg: String) = runOnUiThread { statusView.text = msg }
    private fun space(px: Int) = LinearLayout(this).apply { layoutParams = LinearLayout.LayoutParams(px, px) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
