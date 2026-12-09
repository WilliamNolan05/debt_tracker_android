package com.example.debttracker

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.concurrent.atomic.AtomicLong

// Same DebtStore interface as DebtMemStore, but every change is written to a JSON file
class DebtJSONStore(private val file: File) : DebtStore {

    private val debts = ArrayList<Debt>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    override fun findAll(): List<Debt> {
        return debts
    }

    override fun findOne(id: Long): Debt? {
        return debts.find { d -> d.id == id }
    }

    override fun create(debt: Debt) {
        debt.validate()
        debt.id = lastId.incrementAndGet()
        debts.add(debt)
        save()
    }

    override fun update(debt: Debt): Boolean {
        debt.validate()

        val foundDebt = findOne(debt.id) ?: return false
        foundDebt.name = debt.name
        foundDebt.reason = debt.reason
        foundDebt.amount = debt.amount
        foundDebt.revtag = debt.revtag
        foundDebt.dueDate = debt.dueDate
        foundDebt.imageUri = debt.imageUri
        save()
        return true
    }

    override fun delete(id: Long): Boolean {
        val foundDebt = findOne(id) ?: return false
        debts.remove(foundDebt)
        save()
        return true
    }

    override fun deleteAll() {
        debts.clear()
        save()
    }

    private fun load() {
        if (!file.exists()) return

        // TypeToken tells Gson the full generic type, which is erased at runtime
        val type = object : TypeToken<ArrayList<Debt>>() {}.type

        val loaded: ArrayList<Debt> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        debts.clear()
        debts.addAll(loaded)

        // carry on numbering after the highest saved id
        lastId.set(debts.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(debts))
    }
}
