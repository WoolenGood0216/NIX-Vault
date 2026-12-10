package com.nixvault.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.spec.KeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class MainActivity : ComponentActivity() {
    private lateinit var root: LinearLayout
    private lateinit var status: TextView
    private lateinit var list: LinearLayout
    private var accounts = JSONArray()
    private var importedBackup: String? = null

    private val openBackup = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) readBackup(uri)
    }
    private val saveBackup = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) writeBackup(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        val saved = File(filesDir, "vault.backup")
        if (saved.exists()) {
            importedBackup = saved.readText()
            askMasterPassword("Buka NIX Vault")
        } else {
            status.text = "Belum ada backup. Impor backup terenkripsi dari NIX Vault di Windows."
        }
    }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(20))
            setBackgroundColor(0xFF0B1020.toInt())
        }
        val title = TextView(this).apply {
            text = "NIX Vault 3.0"
            textSize = 25f
            setTextColor(0xFFEDF2FF.toInt())
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(title)
        val subtitle = TextView(this).apply {
            text = "Brankas lokal terenkripsi · Android"
            textSize = 13f
            setTextColor(0xFF9EACC8.toInt())
            setPadding(0, dp(4), 0, dp(18))
        }
        root.addView(subtitle)
        val import = makeButton("Impor backup terenkripsi") { openBackup.launch(arrayOf("application/json", "text/*")) }
        root.addView(import)
        val export = makeButton("Ekspor backup terenkripsi") { if (importedBackup != null) saveBackup.launch("nix-vault-backup.json") else toast("Belum ada backup") }
        root.addView(export)
        status = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFB8C7E6.toInt())
            setPadding(0, dp(14), 0, dp(12))
        }
        root.addView(status)
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val warning = TextView(this).apply {
            text = "Versi awal: data backup tetap terenkripsi saat disimpan. Aplikasi belum menyediakan autofill Android atau sinkronisasi jaringan."
            textSize = 11f
            setTextColor(0xFF8998B5.toInt())
            setPadding(0, dp(14), 0, 0)
        }
        root.addView(warning)
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun readBackup(uri: Uri) {
        try {
            val raw = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: throw IllegalArgumentException("File tidak dapat dibaca")
            JSONObject(raw).getJSONObject("record")
            importedBackup = raw
            askMasterPassword("Verifikasi backup")
        } catch (e: Exception) {
            toast("Backup tidak valid: ${e.message ?: "format salah"}")
        }
    }

    private fun askMasterPassword(title: String) {
        val field = EditText(this).apply {
            hint = "Master password NIX Vault"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Masukkan master password yang sama dengan brankas Windows.")
            .setView(field)
            .setCancelable(false)
            .setPositiveButton("Buka") { _, _ ->
                val password = field.text.toString()
                try {
                    val raw = importedBackup ?: throw IllegalStateException("Backup kosong")
                    val decrypted = decryptBackup(raw, password)
                    accounts = decrypted
                    File(filesDir, "vault.backup").writeText(raw)
                    renderAccounts()
                    status.text = "Terbuka · ${accounts.length()} akun · backup tersimpan terenkripsi di penyimpanan privat aplikasi."
                } catch (_: Exception) {
                    toast("Gagal membuka. Periksa master password atau file backup.")
                    if (File(filesDir, "vault.backup").exists()) status.text = "Brankas terkunci. Masukkan password yang benar."
                }
            }
            .setNegativeButton("Batal") { _, _ -> status.text = "Brankas terkunci." }
            .show()
    }

    private fun decryptBackup(raw: String, password: String): JSONArray {
        require(password.isNotEmpty()) { "Password kosong" }
        val wrapper = JSONObject(raw)
        val record = wrapper.getJSONObject("record")
        require(record.getInt("version") == 1)
        require(record.getString("algorithm") == "AES-GCM")
        require(record.getString("kdf") == "PBKDF2-SHA256")
        val iterations = record.getInt("iterations")
        require(iterations in 100_000..2_000_000) { "Parameter KDF tidak aman" }
        val decoder = Base64.getDecoder()
        val salt = decoder.decode(record.getString("salt"))
        val iv = decoder.decode(record.getString("iv"))
        val ciphertext = decoder.decode(record.getString("ciphertext"))
        require(salt.size in 16..64 && iv.size == 12 && ciphertext.size >= 16)
        val spec: KeySpec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        val plain = cipher.doFinal(ciphertext)
        val parsed = JSONTokener(String(plain, StandardCharsets.UTF_8)).nextValue()
        return when (parsed) {
            is JSONArray -> parsed
            is JSONObject -> when {
                parsed.has("entries") -> parsed.getJSONArray("entries")
                parsed.has("accounts") -> parsed.getJSONArray("accounts")
                else -> throw IllegalArgumentException("Isi backup bukan daftar akun")
            }
            else -> throw IllegalArgumentException("Format data backup tidak dikenal")
        }
    }

    private fun renderAccounts() {
        list.removeAllViews()
        for (i in 0 until accounts.length()) {
            val item = accounts.optJSONObject(i) ?: continue
            val service = item.optString("service", "Akun tanpa nama")
            val email = item.optString("email", item.optString("username", ""))
            val pass = item.optString("password", "")
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setBackgroundColor(0xFF17243D.toInt())
            }
            val heading = TextView(this).apply {
                text = service
                textSize = 17f
                setTextColor(0xFFEDF2FF.toInt())
            }
            card.addView(heading)
            val user = TextView(this).apply {
                text = email
                textSize = 13f
                setTextColor(0xFFB8C7E6.toInt())
                setPadding(0, dp(5), 0, dp(5))
            }
            card.addView(user)
            val secret = TextView(this).apply {
                text = "Password: ••••••••"
                textSize = 13f
                setTextColor(0xFF9EACC8.toInt())
            }
            card.addView(secret)
            val reveal = Button(this).apply {
                text = "Tampilkan password"
                isAllCaps = false
                setOnClickListener {
                    if (secret.text.toString().contains("••")) {
                        secret.text = "Password: $pass"
                        text = "Sembunyikan password"
                    } else {
                        secret.text = "Password: ••••••••"
                        text = "Tampilkan password"
                    }
                }
            }
            card.addView(reveal)
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
            list.addView(card, params)
        }
        if (accounts.length() == 0) status.text = "Backup berhasil dibuka, tetapi belum ada akun di dalamnya."
    }

    private fun writeBackup(uri: Uri) {
        try {
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(importedBackup ?: "") }
            toast("Backup terenkripsi berhasil diekspor")
        } catch (e: Exception) {
            toast("Ekspor gagal: ${e.message}")
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
