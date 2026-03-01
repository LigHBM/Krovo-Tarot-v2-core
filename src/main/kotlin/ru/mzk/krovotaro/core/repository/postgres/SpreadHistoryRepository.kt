package ru.mzk.krovotaro.core.repository.postgres

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import ru.mzk.krovotaro.repository.postgres.entity.SpreadHistory
import java.util.*

@Repository
interface SpreadHistoryRepository : JpaRepository<SpreadHistory, Long> {
    fun findByUuid(uuid: String): SpreadHistory?
}