package ir.jaamebaade.dto

import java.io.Serializable

class WordDto (
    val name: String,
    val meaning: String,
    val suggestions: List<String> = emptyList(),
): Serializable