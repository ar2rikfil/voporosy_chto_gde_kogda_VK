package ru.example.cards.data

import kotlinx.coroutines.flow.Flow

class CardRepository(private val dao: CardDao) {
    val cards: Flow<List<Card>> = dao.observeAll()

    suspend fun all(): List<Card> = dao.getAll()

    suspend fun add(cards: List<Card>): Int =
        dao.insertAll(cards).count { it != -1L }

    suspend fun delete(id: Long) = dao.delete(id)

    suspend fun review(id: Long, known: Boolean) {
        check(dao.review(id, known, System.currentTimeMillis()) == 1) {
            "Карточка больше не существует"
        }
    }

    suspend fun reset() = dao.resetProgress(System.currentTimeMillis())
}
