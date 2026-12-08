package com.redspace.gamespace

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import kotlin.concurrent.thread

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var crosshairView: CrosshairView? = null
    private var joyRingView: JoyRingView? = null
    private var leftGuardView: View? = null
    private var rightGuardView: View? = null
    private var fabView: View? = null
    private var drawerView: View? = null

    private var mediaProjection: MediaProjection? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        initProjectionIfAvailable()
        setupEdgeGuards()
        setupCrosshair()
        setupJoyRing()
        setupAiAssistantOverlay()
    }

    private fun startForegroundNotification() {
        val channelId = "redspace_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, "RedSpace Game Overlay", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
        val notif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("RedSpace GameSpace activo")
                .setContentText("Mira, bloqueo de bordes y AI Assistant listos sobre tus juegos")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("RedSpace GameSpace activo")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .build()
        }
        startForeground(101, notif)
    }

    private fun initProjectionIfAvailable() {
        val data = ScreenCaptureHolder.resultData ?: return
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = mgr.getMediaProjection(ScreenCaptureHolder.resultCode, data)
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    private fun setupEdgeGuards() {
        if (!ConfigManager.isEdgeGuardEnabled(this)) return
        val w = ConfigManager.getEdgeWidth(this)

        val leftParams = WindowManager.LayoutParams(
            w,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.START or Gravity.TOP }

        val rightParams = WindowManager.LayoutParams(
            w,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.END or Gravity.TOP }

        leftGuardView = View(this).apply { setBackgroundColor(0x22FF2A55) }
        rightGuardView = View(this).apply { setBackgroundColor(0x22FF2A55) }

        wm.addView(leftGuardView, leftParams)
        wm.addView(rightGuardView, rightParams)
    }

    private fun setupCrosshair() {
        if (!ConfigManager.isCrosshairEnabled(this)) return
        val size = ConfigManager.getCrosshairSize(this) * 2
        val params = WindowManager.LayoutParams(
            size,
            size,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }

        crosshairView = CrosshairView(this)
        wm.addView(crosshairView, params)
    }

    private fun setupJoyRing() {
        if (!ConfigManager.isJoyRingEnabled(this)) return
        val size = ConfigManager.getJoySize(this)
        val params = WindowManager.LayoutParams(
            size,
            size,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = ConfigManager.getJoyX(this@OverlayService)
            y = ConfigManager.getJoyY(this@OverlayService)
        }

        joyRingView = JoyRingView(this).apply {
            var startX = 0
            var startY = 0
            var touchX = 0f
            var touchY = 0f
            setOnTouchListener { _, ev ->
                when (ev.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        touchX = ev.rawX
                        touchY = ev.rawY
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (ev.rawX - touchX).toInt()
                        params.y = startY + (ev.rawY - touchY).toInt()
                        wm.updateViewLayout(this, params)
                        ConfigManager.setJoyPos(this@OverlayService, params.x, params.y)
                        true
                    }
                    else -> false
                }
            }
        }
        wm.addView(joyRingView, params)
    }

    private fun setupAiAssistantOverlay() {
        val inflater = LayoutInflater.from(this)
        fabView = inflater.inflate(R.layout.overlay_fab, null)
        drawerView = inflater.inflate(R.layout.overlay_drawer, null)

        val fabParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 20
            y = 180
        }

        val drawerParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        var dOpen = false
        val btnFab = fabView!!.findViewById<Button>(R.id.btnFloatingAi)
        btnFab.setOnClickListener {
            if (!dOpen) {
                wm.addView(drawerView, drawerParams)
                dOpen = true
            } else {
                wm.removeView(drawerView)
                dOpen = false
            }
        }

        val txtOut = drawerView!!.findViewById<TextView>(R.id.txtAiResult)
        val edtPrompt = drawerView!!.findViewById<EditText>(R.id.edtAiPrompt)

        drawerView!!.findViewById<Button>(R.id.btnCloseDrawer).setOnClickListener {
            if (dOpen) {
                wm.removeView(drawerView)
                dOpen = false
            }
        }

        drawerView!!.findViewById<Button>(R.id.btnAnalyzeScreen).setOnClickListener {
            txtOut.text = "Capturando pantalla y analizando con Gemini..."
            captureAndQuery(
                "Analiza esta captura de mi juego y dame 3 consejos tácticos breves y claros en español.",
                txtOut
            )
        }

        drawerView!!.findViewById<Button>(R.id.btnSendAi).setOnClickListener {
            val q = edtPrompt.text.toString().ifBlank {
                "Dame consejos de control de retroceso y sensibilidad para shooters."
            }
            txtOut.text = "Consultando Gemini..."
            captureAndQuery(q, txtOut)
        }

        wm.addView(fabView, fabParams)
    }

    private fun captureAndQuery(prompt: String, outView: TextView) {
        val bmp = grabScreenBitmap()
        val key = ConfigManager.getApiKey(this)
        val model = ConfigManager.getModelName(this)
        thread {
            val reply = GeminiClient.analyze(key, model, prompt, bmp)
            Handler(Looper.getMainLooper()).post {
                outView.text = reply
            }
        }
    }

    private fun grabScreenBitmap(): Bitmap? {
        val proj = mediaProjection ?: return null
        return try {
            val metrics: DisplayMetrics = resources.displayMetrics
            val w = metrics.widthPixels / 2
            val h = metrics.heightPixels / 2
            val density = metrics.densityDpi

            val reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2)
            val vd: VirtualDisplay = proj.createVirtualDisplay(
                "RedSpaceCap", w, h, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.surface, null, null
            )
            Thread.sleep(160)
            val image = reader.acquireLatestImage()
            var bitmap: Bitmap? = null
            if (image != null) {
                val plane = image.planes[0]
                val buffer = plane.buffer
                val pixelStride = plane.pixelStride
                val rowStride = plane.rowStride
                val rowPadding = rowStride - pixelStride * w
                val temp = Bitmap.createBitmap(w + rowPadding / pixelStride, h, Bitmap.Config.ARGB_8888)
                temp.copyPixelsFromBuffer(buffer)
                bitmap = Bitmap.createBitmap(temp, 0, 0, w, h)
                image.close()
            }
            vd.release()
            reader.close()
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        listOf(crosshairView, joyRingView, leftGuardView, rightGuardView, fabView, drawerView).forEach { v ->
            try { if (v != null && v.isAttachedToWindow) wm.removeView(v) } catch (_: Exception) {}
        }
        mediaProjection?.stop()
    }
}
