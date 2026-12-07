package com.smartgreen.app

import android.app.Application
import com.smartgreen.app.di.AppContainer
import com.smartgreen.app.di.DemoAppContainer

class SmartGreenApplication : Application() {
    val container: AppContainer by lazy { DemoAppContainer() }
}
