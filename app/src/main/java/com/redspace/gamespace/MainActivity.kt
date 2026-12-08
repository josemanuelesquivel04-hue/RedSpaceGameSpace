package com.redspace.gamespace

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var installedPackages = listOf<String>()

    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            ScreenCaptureHolder.resultCode = result.resultCode
            ScreenCaptureHolder.resultData = result.data
            Toast.makeText(this, "Captura de pantalla lista para AI Assistant", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val edtApiKey = findViewById<EditText>(R.id.edtApiKey)
        val edtModel = findViewById<EditText>(R.id.edtModelName)
        val chkCrosshair = findViewById<CheckBox>(R.id.chkCrosshair)
        val seekCrosshair = findViewById<SeekBar>(R.id.seekCrosshairSize)
        val chkEdge = findViewById<CheckBox>(R.id.chkEdgeGuard)
        val seekEdge = findViewById<SeekBar>(R.id.seekEdgeWidth)
        val chkJoy = findViewById<CheckBox>(R.id.chkJoyRing)
        val seekJoy = findViewById<SeekBar>(R.id.seekJoySize)
        val spinnerApps = findViewById<Spinner>(R.id.spinnerApps)

        // Cargar valores editables guardados
        edtApiKey.setText(ConfigManager.getApiKey(this))
        edtModel.setText(ConfigManager.getModelName(this))
        chkCrosshair.isChecked = ConfigManager.isCrosshairEnabled(this)
        seekCrosshair.progress = ConfigManager.getCrosshairSize(this)
        chkEdge.isChecked = ConfigManager.isEdgeGuardEnabled(this)
        seekEdge.progress = ConfigManager.getEdgeWidth(this)
        chkJoy.isChecked = ConfigManager.isJoyRingEnabled(this)
        seekJoy.progress = ConfigManager.getJoySize(this)

        // Cargar apps/juegos instalados
        val pm = packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val apps = pm.queryIntentActivities(mainIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(pm).toString() }

        val labels = apps.map { it.loadLabel(pm).toString() }
        installedPackages = apps.map { it.activityInfo.packageName }
        spinnerApps.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

        // Color de mira editable
        findViewById<Button>(R.id.btnColorGreen).setOnClickListener {
            ConfigManager.setCrosshairColor(this, 0xFF00FF88.toInt())
            Toast.makeText(this, "Mira Verde Neón", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnColorCyan).setOnClickListener {
            ConfigManager.setCrosshairColor(this, 0xFF00E5FF.toInt())
            Toast.makeText(this, "Mira Cian", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnColorRed).setOnClickListener {
            ConfigManager.setCrosshairColor(this, 0xFFFF2A55.toInt())
            Toast.makeText(this, "Mira Roja", Toast.LENGTH_SHORT).show()
        }

        // Guardar toda la configuración editable
        findViewById<Button>(R.id.btnSaveConfig).setOnClickListener {
            ConfigManager.setApiKey(this, edtApiKey.text.toString())
            ConfigManager.setModelName(this, edtModel.text.toString().ifBlank { "gemini-2.5-flash" })
            ConfigManager.setCrosshairEnabled(this, chkCrosshair.isChecked)
            ConfigManager.setCrosshairSize(this, seekCrosshair.progress.coerceAtLeast(14))
            ConfigManager.setEdgeGuardEnabled(this, chkEdge.isChecked)
            ConfigManager.setEdgeWidth(this, seekEdge.progress.coerceAtLeast(10))
            ConfigManager.setJoyRingEnabled(this, chkJoy.isChecked)
            ConfigManager.setJoySize(this, seekJoy.progress.coerceAtLeast(90))
            Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show()
        }

        // Permiso captura para AI Assistant
        findViewById<Button>(R.id.btnGrantCapture).setOnClickListener {
            val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            captureLauncher.launch(mgr.createScreenCaptureIntent())
        }

        // Iniciar Overlay flotante sobre juegos
        findViewById<Button>(R.id.btnStartOverlay).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                stopService(Intent(this, OverlayService::class.java))
                val svc = Intent(this, OverlayService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc)
                else startService(svc)
                Toast.makeText(this, "Overlay activo. Abre tu juego.", Toast.LENGTH_SHORT).show()
            }
        }

        // Detener Overlay
        findViewById<Button>(R.id.btnStopOverlay).setOnClickListener {
            stopService(Intent(this, OverlayService::class.java))
        }

        // Lanzar juego seleccionado con overlay activo
        findViewById<Button>(R.id.btnLaunchGame).setOnClickListener {
            val idx = spinnerApps.selectedItemPosition
            if (idx in installedPackages.indices) {
                val launch = pm.getLaunchIntentForPackage(installedPackages[idx])
                if (launch != null) startActivity(launch)
            }
        }
    }
}
