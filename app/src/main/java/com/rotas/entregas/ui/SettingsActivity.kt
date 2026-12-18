package com.rotas.entregas.ui

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.GsonBuilder
import com.rotas.entregas.App
import com.rotas.entregas.R
import com.rotas.entregas.data.BackupPayload
import com.rotas.entregas.util.Prefs
import java.io.BufferedReader
import java.io.InputStreamReader

class SettingsActivity : AppCompatActivity() {

    private val gson = GsonBuilder().setPrettyPrinting().create()

    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) exportToUri(uri)
    }

    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) confirmImport(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val radioLight = findViewById<RadioButton>(R.id.radioLight)
        val radioDark = findViewById<RadioButton>(R.id.radioDark)
        when (Prefs.getTheme(this)) {
            "dark" -> radioDark.isChecked = true
            else -> radioLight.isChecked = true
        }
        findViewById<RadioGroup>(R.id.radioTheme).setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioDark -> Prefs.setTheme(this, "dark")
                else -> Prefs.setTheme(this, "light")
            }
            Prefs.applyTheme(this)
        }

        findViewById<Button>(R.id.btnAddReason).setOnClickListener {
            val edt = findViewById<EditText>(R.id.edtNewReason)
            val name = edt.text.toString().trim()
            if (name.isEmpty()) return@setOnClickListener
            (application as App).db.addCancelReason(name)
            edt.setText("")
            Toast.makeText(this, R.string.motivo_salvo, Toast.LENGTH_SHORT).show()
            renderReasons()
        }

        findViewById<Button>(R.id.btnExportBackup).setOnClickListener {
            val fileName = "backup-rotas-${System.currentTimeMillis()}.json"
            exportLauncher.launch(fileName)
        }
        findViewById<Button>(R.id.btnImportBackup).setOnClickListener {
            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        }

        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
        } catch (_: Exception) { "1.0.0" }
        findViewById<TextView>(R.id.txtVersion).text = version

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        renderReasons()
    }

    private fun renderReasons() {
        val container = findViewById<LinearLayout>(R.id.containerReasons)
        container.removeAllViews()
        val reasons = (application as App).db.getCancelReasons(activeOnly = false)
        if (reasons.isEmpty()) {
            val tv = TextView(this)
            tv.text = getString(R.string.sem_motivos)
            tv.setTextColor(getColor(R.color.text_secondary))
            container.addView(tv)
            return
        }
        for (reason in reasons) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 8)
            }
            val cb = CheckBox(this).apply {
                text = reason.name + if (reason.isDefault) " (padrão)" else ""
                isChecked = reason.active
                textSize = 15f
                setTextColor(getColor(R.color.text_primary))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnCheckedChangeListener { _, isChecked ->
                    (application as App).db.updateCancelReason(reason.id, reason.name, isChecked)
                }
            }
            row.addView(cb)

            if (!reason.isDefault) {
                val btnDelete = ImageButton(this).apply {
                    setImageResource(android.R.drawable.ic_menu_delete)
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    contentDescription = "Excluir motivo"
                    setOnClickListener {
                        AlertDialog.Builder(this@SettingsActivity)
                            .setMessage("Excluir o motivo \"${reason.name}\"?")
                            .setPositiveButton(R.string.excluir) { _, _ ->
                                (application as App).db.deleteCancelReason(reason.id)
                                renderReasons()
                            }
                            .setNegativeButton(R.string.cancelar, null)
                            .show()
                    }
                }
                row.addView(btnDelete)
            }
            container.addView(row)
        }
    }

    private fun exportToUri(uri: Uri) {
        try {
            val payload = (application as App).db.exportBackup()
            val json = gson.toJson(payload)
            contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            Toast.makeText(this, R.string.backup_exportado, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, getString(R.string.erro_backup) + " " + (e.message ?: ""), Toast.LENGTH_LONG).show()
        }
    }

    private fun confirmImport(uri: Uri) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirmar_restaurar)
            .setPositiveButton(R.string.confirmar) { _, _ -> importFromUri(uri) }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun importFromUri(uri: Uri) {
        try {
            val json = contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            } ?: throw IllegalStateException("Arquivo vazio")
            val payload = gson.fromJson(json, BackupPayload::class.java)
                ?: throw IllegalStateException("Backup inválido")
            (application as App).db.importBackup(payload)
            Toast.makeText(this, R.string.backup_restaurado, Toast.LENGTH_LONG).show()
            renderReasons()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, getString(R.string.erro_backup) + " " + (e.message ?: ""), Toast.LENGTH_LONG).show()
        }
    }
}
