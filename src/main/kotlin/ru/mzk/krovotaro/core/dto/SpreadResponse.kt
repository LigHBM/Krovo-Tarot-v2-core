package ru.mzk.krovotaro.core.dto

data class SpreadResponse(
    val uuid: String,
    val status: String // "PENDING", "COMPLETED", "FAILED"
)