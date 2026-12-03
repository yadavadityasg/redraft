package com.quillwrite.app

import android.app.Application
import com.quillwrite.app.data.HistoryRepository
import com.quillwrite.app.data.RestoreBus
import com.quillwrite.app.data.SecretStore
import com.quillwrite.app.data.SettingsRepository
import com.quillwrite.app.data.WritingRepository

class RedraftApp : Application() {
    lateinit var settings: SettingsRepository
        private set
    lateinit var history: HistoryRepository
        private set
    lateinit var restore: RestoreBus
        private set
    lateinit var writing: WritingRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        history = HistoryRepository(this)
        restore = RestoreBus()
        writing = WritingRepository(SecretStore(this))
    }
}
