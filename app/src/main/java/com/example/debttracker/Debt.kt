package com.example.debttracker

data class Debt(
    var id: Long = 0L,
    var name: String = "",
    var reason: String = "",
    var amount: Double = 0.0,
    var revtag: String = "",
    var dueDate: String = "",
    var imageUri: String? = null
) {
    // Called when saving, not in init, so a Debt can be built while the form is being filled in
    fun validate() {
        require(name.isNotBlank()) {
            "Name must not be empty."
        }

        require(amount.isFinite() && amount > 0) {
            "Amount must be a number greater than 0."
        }
    }
}
