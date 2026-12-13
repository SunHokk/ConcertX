package com.example.concertx.ui

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.concertx.R
import com.example.concertx.util.OtpManager
import com.example.concertx.util.SessionManager

class OtpActivity : AppCompatActivity() {

    private lateinit var etOtp: EditText
    private lateinit var btnSubmit: Button
    private lateinit var tvResend: TextView

    private var userId = -1
    private var phone = ""
    private var isCooldown = false
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        userId = intent.getIntExtra("user_id", -1)
        phone = intent.getStringExtra("phone") ?: ""

        etOtp = findViewById(R.id.etOtp)
        btnSubmit = findViewById(R.id.btnSubmit)
        tvResend = findViewById(R.id.tvResend)

        btnSubmit.setOnClickListener {
            submitOtp()
        }

        tvResend.setOnClickListener {
            resendOtp()
        }
    }

    private fun submitOtp() {
        val code = etOtp.text.toString().trim()

        if (code.isEmpty()) {
            Toast.makeText(this, "Kode OTP harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (OtpManager.isExpired()) {
            Toast.makeText(this, "Kode OTP sudah expired", Toast.LENGTH_SHORT).show()
            return
        }

        if (code != OtpManager.currentOtp) {
            Toast.makeText(this, "Kode OTP salah", Toast.LENGTH_SHORT).show()
            return
        }

        SessionManager(this).saveSession(userId)

        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun resendOtp() {
        if (isCooldown) {
            return
        }

        if (OtpManager.resendCount >= OtpManager.MAX_RESEND) {
            Toast.makeText(this, "Batas kirim ulang sudah habis", Toast.LENGTH_SHORT).show()
            return
        }

        OtpManager.resendCount++
        val otp = OtpManager.generateOtp()

        Toast.makeText(this, "OTP: $otp", Toast.LENGTH_LONG).show()

        if (!OtpManager.sendSms(this, phone)) {
            Toast.makeText(this, "Gagal mengirim SMS", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Kode baru sudah dikirim", Toast.LENGTH_SHORT).show()
        startCooldown()
    }

    private fun startCooldown() {
        isCooldown = true
        timer = object : CountDownTimer(OtpManager.RESEND_COOLDOWN_MS, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val detik = millisUntilFinished / 1000
                tvResend.text = "Resend Code ($detik detik)"
            }

            override fun onFinish() {
                isCooldown = false
                tvResend.text = "Resend Code"
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}