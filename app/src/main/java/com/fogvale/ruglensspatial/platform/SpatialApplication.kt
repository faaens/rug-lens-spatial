package com.fogvale.ruglensspatial.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.fogvale.ruglensspatial.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
