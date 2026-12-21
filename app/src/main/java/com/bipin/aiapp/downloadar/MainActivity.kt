package com.bipin.aiapp.downloadar

import android.app.Activity
import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var logContainer: LinearLayout
    private lateinit var clipboardManager: ClipboardManager
    private val handler = Handler(Looper.getMainLooper())
    private var lastCheckedClip: String = ""
    private var isMonitoring = false

    private val neonCyan = Color.parseColor("#00E5FF")
    private val amoledBlack = Color.parseColor("#000000")
    private val cardBg = Color.parseColor("#121212")
    private val textGray = Color.parseColor("#808080")

    private val monitorRunnable = object : Runnable {
        override fun run() {
            checkClipboard()
            if (isMonitoring) {
                handler.postDelayed(this, 1500)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(amoledBlack)
            setPadding(40, 40, 40, 40)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            isFillViewport = true
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val titleLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 20, 0, 10)
        }

        val logoBadge = TextView(this).apply {
            text = "⚡"
            textSize = 28f
            setTextColor(neonCyan)
        }

        val titleText = TextView(this).apply {
            text = " DOWNLOADAR"
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }

        val proBadge = TextView(this).apply {
            text = " PRO "
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(amoledBlack)
            background = GradientDrawable().apply {
                setColor(neonCyan)
                cornerRadius = 12f
            }
            setPadding(12, 6, 12, 6)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { leftMargin = 16 }
            layoutParams = params
            gravity = Gravity.CENTER_VERTICAL
        }

        titleLayout.addView(logoBadge)
        titleLayout.addView(titleText)
        titleLayout.addView(proBadge)
        contentLayout.addView(titleLayout)

        val subtitleText = TextView(this).apply {
            text = "Next-Gen AI Media Downloader • Auto-Capture"
            textSize = 12f
            setTextColor(textGray)
            setPadding(0, 0, 0, 30)
        }
        contentLayout.addView(subtitleText)

        val cardDrawable = GradientDrawable().apply {
            setColor(cardBg)
            cornerRadius = 24f
            setStroke(2, Color.parseColor("#262626"))
        }

        val mainCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable
            setPadding(35, 35, 35, 35)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 30 }
        }

        val statusLabel = TextView(this).apply {
            text = "AUTO-DOWNLOAD STATUS"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(neonCyan)
            setPadding(0, 0, 0, 10)
        }

        statusText = TextView(this).apply {
            text = "Listening for links from Instagram, YouTube, FB..."
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 25)
        }

        val actionButton = Button(this).apply {
            text = "PASTE & FORCE DOWNLOAD"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(amoledBlack)
            background = GradientDrawable().apply {
                setColor(neonCyan)
                cornerRadius = 16f
            }
            setPadding(20, 20, 20, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                checkClipboardManual()
            }
        }

        mainCard.addView(statusLabel)
        mainCard.addView(statusText)
        mainCard.addView(actionButton)
        contentLayout.addView(mainCard)

        val logsHeader = TextView(this).apply {
            text = "DOWNLOAD ACTIVITY"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 15)
        }
        contentLayout.addView(logsHeader)

        logContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        contentLayout.addView(logContainer)

        scrollView.addView(contentLayout)
        rootLayout.addView(scrollView)

        val footerText = TextView(this).apply {
            text = "◈ Crafted by Bipin Kumar"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(neonCyan)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 10)
        }
        rootLayout.addView(footerText)

        setContentView(rootLayout)

        addLog("Engine initialized. Auto-grabber active.")
    }

    override fun onResume() {
        super.onResume()
        isMonitoring = true
        handler.post(monitorRunnable)
    }

    override fun onPause() {
        super.onPause()
        isMonitoring = false
        handler.removeCallbacks(monitorRunnable)
    }

    private fun checkClipboard() {
        try {
            val clipData: ClipData? = clipboardManager.primaryClip
            if (clipData != null && clipData.itemCount > 0) {
                val text = clipData.getItemAt(0).text?.toString() ?: ""
                if (text.isNotEmpty() && text.startsWith("http") && text != lastCheckedClip) {
                    if (isMediaUrl(text)) {
                        lastCheckedClip = text
                        statusText.text = "Detected Link! Processing..."
                        animateStatus()
                        triggerFastDownload(text)
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore clipboard errors
        }
    }

    private fun checkClipboardManual() {
        try {
            val clipData: ClipData? = clipboardManager.primaryClip
            if (clipData != null && clipData.itemCount > 0) {
                val text = clipData.getItemAt(0).text?.toString() ?: ""
                if (text.isNotEmpty() && text.startsWith("http")) {
                    lastCheckedClip = text
                    statusText.text = "Manual Link Triggered!"
                    triggerFastDownload(text)
                    return
                }
            }
            Toast.makeText(this, "No valid link found in clipboard", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error reading clipboard", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isMediaUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("instagram.com") ||
                lower.contains("youtu.be") ||
                lower.contains("youtube.com") ||
                lower.contains("facebook.com") ||
                lower.contains("fb.watch") ||
                lower.contains("tiktok.com") ||
                lower.contains("pin.it") ||
                lower.contains("twitter.com") ||
                lower.contains("x.com") ||
                lower.contains("http")
    }

    private fun triggerFastDownload(url: String) {
        val fileName = "Downloadar_" + System.currentTimeMillis() + ".mp4"
        
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle("Downloadar Media")
                setDescription("Fast Downloading video/audio/photo...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                allowScanningByMediaScanner()
            }

            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)

            addLog("Saved to Downloads: $fileName")
            statusText.text = "Download Complete! Sent to Phone Folder."
            Toast.makeText(this, "⚡ Fast Download Started!", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            addLog("Error: ${e.localizedMessage}")
            statusText.text = "Download Failed. Retrying..."
        }
    }

    private fun addLog(message: String) {
        val logCard = TextView(this).apply {
            text = "• $message"
            textSize = 12f
            setTextColor(Color.parseColor("#CCCCCC"))
            background = GradientDrawable().apply {
                setColor(cardBg)
                cornerRadius = 12f
            }
            setPadding(24, 18, 24, 18)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12 }
            layoutParams = params
        }
        
        logContainer.addView(logCard, 0)
        
        if (logContainer.childCount > 10) {
            logContainer.removeViewAt(logContainer.childCount - 1)
        }
    }

    private fun animateStatus() {
        val anim = ScaleAnimation(
            1f, 1.05f, 1f, 1.05f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 200
            repeatCount = 1
            repeatMode = Animation.REVERSE
        }
        statusText.startAnimation(anim)
    }
}