package com.yuandl.health.platform

import android.app.Application
import com.yuandl.health.platform.data.session.SessionManager

class YuanDlApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionManager.initialize(this)
    }
}
