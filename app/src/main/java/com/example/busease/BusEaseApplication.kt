package com.example.busease

import android.app.Application
import android.content.Context
import android.system.Os
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BusEaseApplication : Application() {

    init {
        applySoftwareRenderingEnvironment()
    }

    override fun attachBaseContext(base: Context?) {
        applySoftwareRenderingEnvironment()
        super.attachBaseContext(base)
    }

    override fun onCreate() {
        applySoftwareRenderingEnvironment()
        super.onCreate()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val repo = com.example.busease.data.repository.BusRepository.getInstance(this@BusEaseApplication)
                repo.getAllStops()
                repo.getFareStops()
            } catch (_: Throwable) {}
        }
    }

    companion object {
        init {
            applySoftwareRenderingEnvironment()
        }

        fun applySoftwareRenderingEnvironment() {
            try {
                Os.setenv("LIBGL_ALWAYS_SOFTWARE", "1", true)
                Os.setenv("LIBGL_DEBUG", "quiet", true)
                Os.setenv("MESA_LOADER_DRIVER_OVERRIDE", "swrast", true)
                Os.setenv("MESA_DEBUG", "0", true)
                Os.setenv("MESA_LOG_LEVEL", "-1", true)
                Os.setenv("MESA_SILENT", "1", true)
                Os.setenv("GALLIUM_DRIVER", "llvmpipe", true)
            } catch (_: Throwable) {}
        }
    }
}
