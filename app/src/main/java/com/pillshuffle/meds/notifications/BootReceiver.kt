package com.pillshuffle.meds.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pillshuffle.meds.data.MedicationRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val repo = MedicationRepository.getInstance(context)
        repo.refreshFromDisk()
        MedicationAlarmScheduler.syncAllAlarms(context, repo.state.value)
    }
}
