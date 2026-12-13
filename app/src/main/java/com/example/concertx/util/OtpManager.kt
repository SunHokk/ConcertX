package com.example.concertx.util

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import kotlin.random.Random

object OtpManager {

    const val OTP_EXPIRE_MS = 3 * 60 * 1000L
    const val RESEND_COOLDOWN_MS = 30 * 1000L
    const val MAX_RESEND = 3

    const val USE_TEST_NUMBER = true
    const val TEST_NUMBER = "5554"

    var currentOtp = ""
    var createdTime = 0L
    var resendCount = 0

    fun generateOtp(): String {
        val otp = StringBuilder()
        for (i in 1..6) {
            otp.append(Random.nextInt(10))
        }
        currentOtp = otp.toString()
        createdTime = System.currentTimeMillis()
        return currentOtp
    }

    fun isExpired(): Boolean {
        return System.currentTimeMillis() - createdTime > OTP_EXPIRE_MS
    }

    @Suppress("DEPRECATION")
    fun sendSms(context: Context, phone: String): Boolean {
        return try {
            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= 31) {
                context.getSystemService(SmsManager::class.java)
            } else {
                SmsManager.getDefault()
            }

            val destination = if (USE_TEST_NUMBER) TEST_NUMBER else phone

            smsManager.sendTextMessage(
                destination,
                null,
                "Kode OTP anda adalah $currentOtp",
                null,
                null
            )
            true
        } catch (e: Exception) {
            false
        }
    }
}