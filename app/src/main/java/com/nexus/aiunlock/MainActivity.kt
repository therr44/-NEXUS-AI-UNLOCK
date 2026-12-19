package com.nexus.aiunlock

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var statusText: TextView
    private val voicePhrase = "nexus confirm access"
    private val audioPermissionRequest = 401

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(Color.rgb(8, 8, 8))
        }

        val title = TextView(this).apply {
            text = "NEXUS AI"
            textSize = 32f
            setTextColor(Color.rgb(255, 48, 48))
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "ระบบยืนยันตัวตนอัจฉริยะ"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        statusText = TextView(this).apply {
            text = "ระบบพร้อมใช้งาน\nยืนยันตัวตนภายในแอป"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 40, 12, 40)
        }

        root.addView(title, matchWrap())
        root.addView(subtitle, matchWrap())
        root.addView(statusText, matchWrap())
        root.addView(makeButton("ยืนยันตัวตนด้วยชีวมิติ") { authenticateBiometric() }, buttonParams())
        root.addView(makeButton("ยืนยันด้วยวลีเสียง") { beginVoiceConfirmation() }, buttonParams())
        root.addView(makeButton("ผู้ช่วยแนะนำการกู้คืน") { showRecoveryGuide() }, buttonParams())

        val note = TextView(this).apply {
            text = "หมายเหตุ: แอปนี้ยืนยันตัวตนเฉพาะภายในแอป ไม่สามารถปลดล็อกหน้าจอ Android หรือข้าม PIN / Pattern / Password / FRP ได้"
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(8, 28, 8, 8)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun buttonParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = 14 }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(150, 15, 25))
        setOnClickListener { action() }
    }

    private fun setStatus(message: String) {
        statusText.text = message
    }

    private fun authenticateBiometric() {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val manager = BiometricManager.from(this)
        when (manager.canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                val prompt = BiometricPrompt(
                    this,
                    ContextCompat.getMainExecutor(this),
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            setStatus("ยืนยันตัวตนสำเร็จ\nอนุญาตให้ใช้งานภายในแอป")
                            Toast.makeText(this@MainActivity, "ยืนยันตัวตนสำเร็จ", Toast.LENGTH_SHORT).show()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            setStatus("การยืนยันตัวตนหยุดลง\n$errString")
                        }

                        override fun onAuthenticationFailed() {
                            setStatus("ยืนยันตัวตนไม่สำเร็จ\nกรุณาลองอีกครั้ง")
                        }
                    }
                )
                val info = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("NEXUS AI UNLOCK")
                    .setSubtitle("ยืนยันตัวตนเพื่อใช้งานภายในแอป")
                    .setAllowedAuthenticators(authenticators)
                    .build()
                prompt.authenticate(info)
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                setStatus("ยังไม่ได้ตั้งค่าชีวมิติหรือรหัสล็อกหน้าจอ")
                Toast.makeText(this, "กรุณาตั้งค่าการล็อกหน้าจอใน Android ก่อน", Toast.LENGTH_LONG).show()
            }
            else -> {
                setStatus("อุปกรณ์ไม่รองรับวิธีการยืนยันตัวตนที่พร้อมใช้งาน")
            }
        }
    }

    private fun beginVoiceConfirmation() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            setStatus("ไม่พบบริการรู้จำเสียงในอุปกรณ์")
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), audioPermissionRequest)
            return
        }
        startSpeechRecognition()
    }

    private fun startSpeechRecognition() {
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { setStatus("กำลังฟัง... กรุณาพูดว่า: $voicePhrase") }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { setStatus("กำลังตรวจสอบวลีเสียง...") }
            override fun onError(error: Int) { setStatus("ไม่สามารถรู้จำเสียงได้ กรุณาลองใหม่") }
            override fun onResults(results: Bundle?) {
                val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()?.lowercase(Locale.ROOT)?.trim().orEmpty()
                if (heard == voicePhrase) {
                    setStatus("ตรวจพบวลีเสียงแล้ว\nกรุณายืนยันชีวมิติอีกครั้ง")
                    authenticateBiometric()
                } else {
                    setStatus("วลีเสียงไม่ตรงกัน\nกรุณาพูดว่า: $voicePhrase")
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        speechRecognizer?.startListening(intent)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == audioPermissionRequest && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startSpeechRecognition()
        } else if (requestCode == audioPermissionRequest) {
            setStatus("ไม่ได้รับอนุญาตให้ใช้ไมโครโฟน")
        }
    }

    private fun showRecoveryGuide() {
        AlertDialog.Builder(this)
            .setTitle("ผู้ช่วยแนะนำการกู้คืน NEXUS AI")
            .setMessage(
                "แนวทางกู้คืนอย่างเป็นทางการ:\n\n" +
                "• หากลืม PIN / Pattern / Password ให้ใช้ขั้นตอนกู้คืนของผู้ผลิตอุปกรณ์\n" +
                "• หากติด Google FRP ให้ลงชื่อเข้าใช้ด้วยบัญชี Google ที่เคยซิงก์กับเครื่อง\n" +
                "• หากเป็นเครื่องขององค์กร ให้ติดต่อผู้ดูแลระบบ\n" +
                "• เตรียมหลักฐานการเป็นเจ้าของและติดต่อศูนย์บริการที่ได้รับอนุญาต\n\n" +
                "แอปนี้ไม่สามารถข้ามระบบล็อกหรือ FRP ได้"
            )
            .setPositiveButton("เข้าใจแล้ว", null)
            .show()
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        super.onDestroy()
    }
}
