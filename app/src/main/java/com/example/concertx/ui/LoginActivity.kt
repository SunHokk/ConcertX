package com.example.concertx.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.concertx.R
import com.example.concertx.data.DatabaseHelper
import com.example.concertx.data.User
import com.example.concertx.util.OtpManager
import com.example.concertx.util.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView
    private lateinit var db: DatabaseHelper

    private var pendingUser: User? = null

    private val SMS_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)
        if (session.isLoggedIn()) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        db = DatabaseHelper(this)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)

        btnLogin.setOnClickListener {
            doLogin()
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun doLogin() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()

        if (username.isEmpty()) {
            Toast.makeText(this, "Username harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Password harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (!db.isUsernameTaken(username)) {
            Toast.makeText(this, "Username belum terdaftar", Toast.LENGTH_SHORT).show()
            return
        }

        val user = db.loginUser(username, password)
        if (user == null) {
            Toast.makeText(this, "Password salah", Toast.LENGTH_SHORT).show()
            return
        }

        pendingUser = user
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            sendOtpAndOpenOtpPage()
        } else {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.SEND_SMS), SMS_PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendOtpAndOpenOtpPage()
            } else {
                Toast.makeText(this, "Izin SMS ditolak, OTP tidak bisa dikirim", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendOtpAndOpenOtpPage() {
        val user = pendingUser ?: return

        OtpManager.resendCount = 0
        val otp = OtpManager.generateOtp()

        Toast.makeText(this, "OTP: $otp", Toast.LENGTH_LONG).show()

        val success = OtpManager.sendSms(this, user.phone)
        if (!success) {
            Toast.makeText(this, "Gagal mengirim SMS", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, OtpActivity::class.java)
        intent.putExtra("user_id", user.id)
        intent.putExtra("phone", user.phone)
        startActivity(intent)
    }
}