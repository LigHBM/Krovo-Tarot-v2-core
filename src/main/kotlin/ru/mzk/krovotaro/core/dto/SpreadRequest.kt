package ru.mzk.krovotaro.core.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SpreadRequest (
    @NotBlank
    val spreadType: String,   // enum на стороне клиента
    @Size(max = 1000)
    val question: String
)