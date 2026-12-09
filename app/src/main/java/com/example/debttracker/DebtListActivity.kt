package com.example.debttracker

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class DebtListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DebtAdapter
    private lateinit var searchInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_debt_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))
        supportActionBar?.title = "Your Debts"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        recyclerView =
            findViewById(R.id.debtsRecyclerView)

        adapter = DebtAdapter(
            debts = AppData.debts.findAll(),

            onEdit = { debt ->
                editDebt(debt)
            },

            onDelete = { debt ->
                deleteDebt(debt)
            }

        )

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        searchInput =
            findViewById(R.id.searchInput)

        searchInput.doAfterTextChanged {
            showDebts()
        }

        findViewById<Button>(R.id.deleteAllButton).setOnClickListener {
            deleteAllDebts()
        }
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            showDebts()
        }
    }

    private fun editDebt(debt: Debt){
        val intent =
            Intent(this, AddEditDebtActivity::class.java)

        intent.putExtra("id", debt.id)

        startActivity(intent)
    }

    private fun deleteDebt(debt: Debt) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete debt?")
            .setMessage("Delete ${debt.name}'s debt of €%.2f?".format(debt.amount))
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                AppData.debts.delete(debt.id)
                showDebts()
            }
            .show()
    }

    private fun deleteAllDebts() {
        val count = AppData.debts.findAll().size

        if (count == 0) {
            Toast.makeText(this, "There are no debts to delete", Toast.LENGTH_SHORT).show()
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Delete all debts?")
            .setMessage("This deletes all $count debts and cannot be undone.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete all") { _, _ ->
                AppData.debts.deleteAll()
                showDebts()
            }
            .show()
    }

    private fun showDebts() {
        val query =
            searchInput.text.toString().trim()

        val debts =
            AppData.debts.findAll().filter { debt ->
                debt.name.contains(query, ignoreCase = true) ||
                        debt.reason.contains(query, ignoreCase=true) ||
                        debt.revtag.contains(query, ignoreCase=true)
            }
        adapter.updateDebts(debts)

        supportActionBar?.subtitle =
            "Total owed: €%.2f".format(debts.sumOf { it.amount })
    }
}