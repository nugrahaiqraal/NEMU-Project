package com.unipma.nemu

data class Report(
    var id: String = "",        // Ubah dari val ke var
    var userId: String = "",    // Ubah dari val ke var
    val type: String = "",
    val itemName: String = "",
    val category: String = "",
    val description: String = "",
    val location: String = "",
    val imageUrl: String = "",
    val status: String = "Dicari",
    val time: String = ""
)