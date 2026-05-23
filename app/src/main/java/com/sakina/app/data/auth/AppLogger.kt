package com.sakina.app.data.auth

import android.util.Log
import com.sakina.app.BuildConfig

interface AppLogger {
    fun debug(tag: String, message: String)
    fun info(tag: String, message: String)
    fun error(tag: String, message: String, throwable: Throwable? = null)
}

class DefaultLogger(private val isProduction: Boolean) : AppLogger {
    override fun debug(tag: String, message: String) {
        if (!isProduction) Log.d(tag, message)
    }

    override fun info(tag: String, message: String) {
        if (!isProduction) Log.i(tag, message)
    }

    override fun error(tag: String, message: String, throwable: Throwable?) {
        Log.e(tag, message, throwable)
    }
}

val appLogger: AppLogger = DefaultLogger(isProduction = !BuildConfig.DEBUG)