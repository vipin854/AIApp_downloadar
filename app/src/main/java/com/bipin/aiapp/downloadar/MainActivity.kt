package com.bipin.aiapp.downloadar

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    private lateinit var urlInput: EditText
    private lateinit var statusText: TextView
    private lateinit var downloadBtn: Button
    
    private var selectedType = "VIDEO"
    private val CYAN = Color.parseColor("#00E5FF")
    private val BLACK = Color.parseColor("#000000")
    private val CARD_BG = Color.parseColor("#121212")
    private val GRAY = Color.parseColor("#888888")

    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            statusText.text = "Status: Download Completed Successfully!"
            Toast.makeText(context, "Saved to Downloads Folder", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BLACK)
            setPadding(40, 40, 40, 40)
        }

        val scrollContainer = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val titleView = TextView(this).apply {
            text = "DOWNLOADAR"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(CYAN)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 8)
        }

        val subtitleView = TextView(this).apply {
            text = "Next-Gen All-Media Engine"
            textSize = 14f
            setTextColor(GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }

        val cardDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(CARD_BG)
            cornerRadius = 32f
            setStroke(2, CYAN)
        }

        val inputCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }

        val labelInput = TextView(this).apply {
            text = "AUTO LINK CAPTURE ACTIVE"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(CYAN)
            setPadding(0, 0, 0, 16)
        }

        urlInput = EditText(this).apply {
            hint = "Paste link or auto-detected..."
            setHintTextColor(GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(20, 20, 20, 20)
        }

        inputCard.addView(labelInput)
        inputCard.addView(urlInput)

        val typeCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }

        val labelType = TextView(this).apply {
            text = "SELECT MEDIA FORMAT"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(CYAN)
            setPadding(0, 0, 0, 16)
        }

        val typeScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val typeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val btnVideo = createFormatButton("VIDEO", true)
        val btnPhoto = createFormatButton("PHOTO", false)
        val btnAudio = createFormatButton("MP3", false)

        typeLayout.addView(btnVideo)
        typeLayout.addView(btnPhoto)
        typeLayout.addView(btnAudio)
        typeScroll.addView(typeLayout)

        typeCard.addView(labelType)
        typeCard.addView(typeScroll)

        val btnBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(CYAN)
            cornerRadius = 32f
        }

        downloadBtn = Button(this).apply {
            text = "START FAST DOWNLOAD"
            setTextColor(BLACK)
            setTypeface(null, Typeface.BOLD)
            background = btnBg
            textSize = 16f
            setPadding(40, 40, 40, 40)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
            setOnClickListener {
                startDownload()
            }
        }

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        statusText = TextView(this).apply {
            text = "Status: Ready for high-speed download..."
            setTextColor(Color.WHITE)
            textSize = 14f
        }

        statusCard.addView(statusText)

        contentLayout.addView(titleView)
        contentLayout.addView(subtitleView)
        contentLayout.addView(inputCard)
        contentLayout.addView(typeCard)
        contentLayout.addView(downloadBtn)
        contentLayout.addView(statusCard)

        scrollContainer.addView(contentLayout)
        rootLayout.addView(scrollContainer)

        val badgeView = TextView(this).apply {
            text = "◈ Crafted by Bipin Kumar"
            textSize = 12f
            setTextColor(GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 0)
        }
        rootLayout.addView(badgeView)

        setContentView(rootLayout)

        setupAutoClipboard()

        btnVideo.setOnClickListener {
            selectedType = "VIDEO"
            updateFormatSelection(typeLayout, btnVideo)
        }
        btnPhoto.setOnClickListener {
            selectedType = "PHOTO"
            updateFormatSelection(typeLayout, btnPhoto)
        }
        btnAudio.setOnClickListener {
            selectedType = "MP3"
            updateFormatSelection(typeLayout, btnAudio)
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(downloadReceiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), RECEIVER_EXPORTED)
        checkClipboard()
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(downloadReceiver)
    }

    private fun createFormatButton(text: String, isSelected: Boolean): Button {
        return Button(this).apply {
            this.text = text
            setTextColor(if (isSelected) BLACK else CYAN)
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(if (isSelected) CYAN else BLACK)
                setStroke(2, CYAN)
                cornerRadius = 24f
            }
            setPadding(40, 20, 40, 20)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = 20 }
        }
    }

    private fun updateFormatSelection(parent: LinearLayout, selectedBtn: Button) {
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i) as Button
            val isTarget = (child == selectedBtn)
            child.setTextColor(if (isTarget) BLACK else CYAN)
            child.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(if (isTarget) CYAN else BLACK)
                setStroke(2, CYAN)
                cornerRadius = 24f
            }
        }
    }

    private fun setupAutoClipboard() {
        urlInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun checkClipboard() {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            if (clipboard.hasPrimaryClip()) {
                val item = clipboard.primaryClip?.getItemAt(0)
                val text = item?.text?.toString() ?: ""
                if (text.startsWith("http://") || text.startsWith("https://")) {
                    if (urlInput.text.toString().isEmpty()) {
                        urlInput.setText(text)
                        statusText.text = "Status: Link auto-captured from clipboard!"
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore clipboard errors
        }
    }

    private fun startDownload() {
        val link = urlInput.text.toString().trim()
        if (link.isEmpty()) {
            Toast.makeText(this, "Please provide a valid link", Toast.LENGTH_SHORT).show()
            return
        }

        statusText.text = "Status: Processing original $selectedType file..."

        try {
            val uri = Uri.parse(link)
            val fileName = "Downloadar_${System.currentTimeMillis()}_${selectedType.lowercase()}" +
                    when (selectedType) {
                        "VIDEO" -> ".mp4"
                        "PHOTO" -> ".jpg"
                        "MP3" -> ".mp3"
                        else -> ".file"
                    }

            val request = DownloadManager.Request(uri).apply {
                setTitle("Downloadar - $selectedType")
                setDescription("Fetching original content...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                allowScanningByMediaScanner()
            }

            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)

            statusText.text = "Status: Downloading original file..."
            Toast.makeText(this, "Download Started...", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            statusText.text = "Status: Download Failed! Invalid Link."
            Toast.makeText(this, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}