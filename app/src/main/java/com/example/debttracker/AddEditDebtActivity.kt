package com.example.debttracker

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.EditText
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.app.DatePickerDialog
import java.util.Calendar
import com.google.android.material.appbar.MaterialToolbar

class AddEditDebtActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var reasonInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var revtagInput: EditText
    private lateinit var dueDateButton: Button
    private lateinit var imagePreview: ImageView

    private var selectedImageUri: Uri? = null

    private var dueDate: String = ""
    private var editingId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit_debt)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))
        supportActionBar?.title = "Add Debt"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        nameInput =
            findViewById(R.id.nameInput)
        reasonInput =
            findViewById(R.id.reasonInput)
        amountInput =
            findViewById(R.id.amountInput)
        revtagInput =
            findViewById(R.id.revtagInput)
        dueDateButton =
            findViewById(R.id.dueDateButton)
        imagePreview =
            findViewById(R.id.imagePreview)

        // Opens the system file picker; the result comes back to this lambda
        val imagePicker =
            registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null) {
                    // Keep read access to the image after the app restarts, when supported
                    try {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) {
                        // Some providers may not grant persistable access
                    }

                    selectedImageUri = uri
                    imagePreview.setImageURI(uri)
                }
            }

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        val saveButton =
            findViewById<Button>(R.id.saveButton)

        editingId =
            intent.getLongExtra("id", -1L)
                .takeIf { it != -1L }

        if (editingId != null) {
            supportActionBar?.title = "Edit Debt"

            loadExistingDebt(editingId!!)
        }

        saveButton.setOnClickListener {
            saveDebt()
        }

        dueDateButton.setOnClickListener {
            pickDueDate()
        }
    }

    private fun loadExistingDebt(id: Long){
        val debt =
            AppData.debts.findOne(id)

            if (debt == null) {

                Toast.makeText(
                    this,
                    "Debt not found",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
                return
            }

            nameInput.setText(debt.name)
            reasonInput.setText(debt.reason)
            amountInput.setText(debt.amount.toString())
            revtagInput.setText(debt.revtag)
            dueDate = debt.dueDate

            selectedImageUri = debt.imageUri?.let { Uri.parse(it) }

            if (selectedImageUri != null) {
                imagePreview.setImageURI(selectedImageUri)
            } else {
                imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        if (dueDate.isNotEmpty()) {
            dueDateButton.text = "Due: $dueDate"
        }
        }

    private fun saveDebt() {
        var revtag =
            revtagInput.text.toString().trim()

        if (revtag.isNotEmpty() && !revtag.startsWith("@")) revtag = "@$revtag"

        try {
            val debt = Debt(
                id = editingId ?: 0L,
                name = nameInput.text.toString().trim(),
                reason = reasonInput.text.toString().trim(),
                // an empty or invalid amount becomes NaN, which validate() rejects
                amount = amountInput.text.toString().toDoubleOrNull() ?: Double.NaN,
                revtag = revtag,
                dueDate = dueDate,
                imageUri = selectedImageUri?.toString()
            )

            debt.validate()

            if (editingId == null) {
                AppData.debts.create(debt)
                Toast.makeText(this, "Debt Created", Toast.LENGTH_SHORT).show()
            } else {
                AppData.debts.update(debt)
                Toast.makeText(this, "Debt Updated", Toast.LENGTH_SHORT).show()
            }

            finish()
        } catch (e: IllegalArgumentException) {
            Toast.makeText(
                this,
                e.message ?: "Please check the entered values.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun pickDueDate() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            {_, year, month, day ->
                dueDate = "%02d/%02d/%d".format(day, month + 1, year)
                dueDateButton.text = "Due: $dueDate"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}