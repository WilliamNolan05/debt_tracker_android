package com.example.debttracker

import android.content.Context
import java.io.File

object AppData {

    lateinit var debts: DebtStore
        private set

    fun initialize(context: Context) {
        val file = File(context.filesDir, "debts.json")
        debts = DebtJSONStore(file)
    }
}
