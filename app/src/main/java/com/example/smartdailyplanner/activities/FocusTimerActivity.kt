package com.example.smartdailyplanner.activities

import android.os.*
import androidx.appcompat.app.AppCompatActivity
import com.example.smartdailyplanner.R
import com.example.smartdailyplanner.databinding.ActivityFocusTimerBinding
import com.example.smartdailyplanner.utils.NotificationHelper

class FocusTimerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFocusTimerBinding
    private lateinit var notificationHelper: NotificationHelper
    private var countDownTimer: CountDownTimer? = null

    private var timerLengthMillis: Long = 25 * 60 * 1000L
    private var timeRemainingMillis: Long = timerLengthMillis
    private var isTimerRunning = false
    private var isPaused = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFocusTimerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        notificationHelper = NotificationHelper(this)
        title = getString(R.string.timer_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupClickListeners()
        updateTimerDisplay()
    }

    private fun setupClickListeners() {
        binding.btnStartPause.setOnClickListener {
            if (isTimerRunning) pauseTimer() else startTimer()
        }

        binding.btnReset.setOnClickListener { resetTimer() }

        binding.etDuration.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && !isTimerRunning) updateTimerLength()
        }
    }

    private fun updateTimerLength() {
        val minutes = binding.etDuration.text.toString().toIntOrNull()?.coerceIn(1, 180) ?: 25
        timerLengthMillis = minutes * 60 * 1000L
        timeRemainingMillis = timerLengthMillis
        updateTimerDisplay()
        updateProgress()
    }

    private fun startTimer() {
        if (!isPaused) updateTimerLength()

        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(timeRemainingMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeRemainingMillis = millisUntilFinished
                updateTimerDisplay()
                updateProgress()
            }

            override fun onFinish() {
                timeRemainingMillis = 0
                isTimerRunning = false
                isPaused = false
                updateTimerDisplay()
                updateProgress()
                onTimerComplete()
            }
        }.start()

        isTimerRunning = true
        isPaused = false
        binding.etDuration.isEnabled = false
        updateUI()
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        isPaused = true
        updateUI()
    }

    private fun resetTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        isPaused = false
        timeRemainingMillis = timerLengthMillis
        updateTimerDisplay()
        updateProgress()
        updateUI()
        binding.etDuration.isEnabled = true
    }

    private fun updateTimerDisplay() {
        val minutes = (timeRemainingMillis / 1000) / 60
        val seconds = (timeRemainingMillis / 1000) % 60
        binding.tvTimer.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateProgress() {
        if (timerLengthMillis <= 0) return
        val progress = ((timerLengthMillis - timeRemainingMillis).toFloat() / timerLengthMillis * 100).toInt()
        binding.progressBar.progress = progress
    }

    private fun updateUI() {
        if (isTimerRunning) {
            binding.btnStartPause.text = getString(R.string.pause)
            binding.tvTimer.setTextColor(getColor(R.color.timer_active))
        } else if (isPaused) {
            binding.btnStartPause.text = getString(R.string.start)
            binding.tvTimer.setTextColor(getColor(R.color.timer_paused))
        } else {
            binding.btnStartPause.text = getString(R.string.start)
            binding.tvTimer.setTextColor(getColor(R.color.primary))
            binding.progressBar.progress = 0
        }
    }

    private fun onTimerComplete() {
        val vibrator = getSystemService(Vibrator::class.java)
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 200, 500), -1))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(longArrayOf(0, 500, 200, 500), -1)
            }
        }

        notificationHelper.showTimerNotification()
        binding.etDuration.isEnabled = true
        resetTimer()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
