package me.dinitha.livetv

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class GardenApp : Application() {
    val appScope = CoroutineScope(SupervisorJob())
}
