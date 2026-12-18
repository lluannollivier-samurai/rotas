package com.rotas.entregas

import android.app.Application
import com.rotas.entregas.data.DbHelper
import com.rotas.entregas.util.Prefs

class App : Application() {
    lateinit var db: DbHelper
        private set

    override fun onCreate() {
        super.onCreate()
        Prefs.applyTheme(this)
        db = DbHelper(this)
    }
}
