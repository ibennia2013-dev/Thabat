package com.sourcecore.thabat

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.sourcecore.thabat.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var streakManager: StreakManager
    private lateinit var programAdapter: ProgramDayAdapter

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no extra action: ReminderReceiver already checks the current grant state */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        streakManager = StreakManager(this)

        setUpStreakCard()
        setUpToolCards()
        setUpProgramList()

        NotificationHelper.ensureChannel(this)
        requestNotificationPermissionIfNeeded()
        ReminderScheduler.scheduleDaily(this)
    }

    private fun setUpStreakCard() {
        renderStreak(streakManager.currentStreak())

        binding.buttonMarkToday.setOnClickListener {
            when (val result = streakManager.markTodayDone()) {
                is StreakManager.MarkResult.Marked -> {
                    renderStreak(result.newStreak)
                    Toast.makeText(this, getString(R.string.day_done), Toast.LENGTH_SHORT).show()
                }
                is StreakManager.MarkResult.AlreadyMarkedToday -> {
                    renderStreak(result.currentStreak)
                }
            }
        }

        binding.buttonResetStreak.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.reset_confirm_title)
                .setMessage(R.string.reset_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm) { _, _ ->
                    streakManager.resetStreak()
                    renderStreak(0)
                }
                .show()
        }
    }

    private fun renderStreak(count: Int) {
        binding.textStreakCount.text = count.toString()
    }

    private fun setUpToolCards() {
        binding.toolBreathing.toolTitle.text = getString(R.string.tool_breathing_title)
        binding.toolBreathing.toolDesc.text = getString(R.string.tool_breathing_desc)

        binding.toolDelay.toolTitle.text = getString(R.string.tool_delay_title)
        binding.toolDelay.toolDesc.text = getString(R.string.tool_delay_desc)

        binding.toolNote.toolTitle.text = getString(R.string.tool_note_title)
        binding.toolNote.toolDesc.text = getString(R.string.tool_note_desc)
    }

    private fun setUpProgramList() {
        val tasks = resources.getStringArray(R.array.daily_program).toList()

        programAdapter = ProgramDayAdapter(
            tasks = tasks,
            isDoneProvider = { index -> streakManager.isProgramDayDone(index) },
            onDoneChanged = { index, done -> streakManager.setProgramDayDone(index, done) }
        )

        binding.recyclerProgram.layoutManager = LinearLayoutManager(this)
        binding.recyclerProgram.adapter = programAdapter
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
