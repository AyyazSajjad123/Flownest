package com.flownest.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp     // ✅ required for Hilt to initialize at app start
class FlowNestApp : Application()
