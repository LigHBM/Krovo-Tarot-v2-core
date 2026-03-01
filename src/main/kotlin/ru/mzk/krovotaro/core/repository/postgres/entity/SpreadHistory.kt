package ru.mzk.krovotaro.core.repository.postgres.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.proxy.HibernateProxy
import java.time.Instant

@Entity
@Table(name = "spread_history")
data class SpreadHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne
    @JoinColumn(name = "user_id")
    val user: User? = null,

    val spreadType: String,            // enum, но в БД храним строку

    @Column(columnDefinition = "TEXT")
    val question: String,

    @Column(columnDefinition = "TEXT")
    var fullPrediction: String? = null,

    @Column(columnDefinition = "TEXT")
    var summary: String? = null,

    val cards: String,                 // JSON с массивом выпавших карт (id, reversed)

    var status: String,                 // PENDING, COMPLETED, FAILED

    val uuid: String,                   // UUID запроса

    @CreationTimestamp
    val createdAt: Instant = Instant.now(),

    var completedAt: Instant? = null
) {
    final override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        val oEffectiveClass =
            if (other is HibernateProxy) other.hibernateLazyInitializer.persistentClass else other.javaClass
        val thisEffectiveClass =
            if (this is HibernateProxy) this.hibernateLazyInitializer.persistentClass else this.javaClass
        if (thisEffectiveClass != oEffectiveClass) return false
        other as SpreadHistory

        return id != null && id == other.id
    }

    final override fun hashCode(): Int =
        if (this is HibernateProxy) this.hibernateLazyInitializer.persistentClass.hashCode() else javaClass.hashCode()

    @Override
    override fun toString(): String {
        return this::class.simpleName + "(  id = $id   ,   spreadType = $spreadType   ,   question = $question   ,   fullPrediction = $fullPrediction   ,   summary = $summary   ,   cards = $cards   ,   status = $status   ,   uuid = $uuid   ,   createdAt = $createdAt   ,   completedAt = $completedAt )"
    }
}