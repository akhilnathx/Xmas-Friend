package com.example.data

import kotlinx.coroutines.flow.Flow

class KrisKringleRepository(private val dao: KrisKringleDao) {

    val participants: Flow<List<ParticipantEntity>> = dao.observeParticipants()
    val roundsWithPairs: Flow<List<RoundWithPairs>> = dao.observeRoundsWithPairs()
    val allPairs: Flow<List<DrawnPairEntity>> = dao.observeAllPairs()

    suspend fun addParticipant(name: String, wishlist: String): Result<ParticipantEntity> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("EMPTY_NAME"))
        }
        val existing = dao.getParticipants()
        if (existing.any { it.name.equals(trimmedName, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("DUPLICATE_NAME"))
        }
        val alias = AliasGenerator.generateUniqueAlias(existing.map { it.alias }.toSet())
        val entity = ParticipantEntity(
            name = trimmedName,
            wishlist = wishlist.trim(),
            alias = alias,
            colorIndex = existing.size,
        )
        val id = dao.insertParticipant(entity)
        return Result.success(entity.copy(id = id))
    }

    suspend fun restoreParticipant(participant: ParticipantEntity) {
        val existing = dao.getParticipants()
        if (existing.none { it.name.equals(participant.name, ignoreCase = true) }) {
            dao.insertParticipant(participant.copy(id = 0))
        }
    }

    suspend fun updateParticipant(participant: ParticipantEntity, newName: String, newWishlist: String): Result<Unit> {
        val trimmedName = newName.trim()
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("EMPTY_NAME"))
        }
        val existing = dao.getParticipants()
        if (existing.any { it.id != participant.id && it.name.equals(trimmedName, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("DUPLICATE_NAME"))
        }
        dao.updateParticipant(
            participant.copy(
                name = trimmedName,
                wishlist = newWishlist.trim(),
            ),
        )
        return Result.success(Unit)
    }

    suspend fun deleteParticipant(id: Long) {
        dao.deleteParticipantById(id)
    }

    suspend fun clearAllParticipants() {
        dao.deleteAllParticipants()
    }

    suspend fun createNewRound(avoidReversePairs: Boolean): Pair<PairingResult, List<DrawnPairEntity>> {
        val currentParticipants = dao.getParticipants()
        val pastPairs = dao.getAllPairs()
        val result = PairingEngine.generateRoundPairs(
            participants = currentParticipants,
            pastHistory = pastPairs,
            avoidReversePairs = avoidReversePairs,
        )
        if (result is PairingResult.Success) {
            val nextNumber = dao.getMaxRoundNumber() + 1
            val roundId = dao.insertRound(
                DrawRoundEntity(roundNumber = nextNumber),
            )
            val pairEntities = result.assignments.map { (giver, receiver) ->
                DrawnPairEntity(
                    roundId = roundId,
                    giverId = giver.id,
                    receiverId = receiver.id,
                    giverName = giver.name,
                    giverAlias = giver.alias,
                    receiverName = receiver.name,
                    receiverAlias = receiver.alias,
                    receiverWishlistSnapshot = receiver.wishlist,
                    isRevealed = false,
                    drawnAt = null,
                )
            }
            val insertedIds = dao.insertPairs(pairEntities)
            val persisted = pairEntities.mapIndexed { idx, entity ->
                entity.copy(id = insertedIds[idx])
            }
            return result to persisted
        }
        return result to emptyList()
    }

    suspend fun markPairRevealed(pairId: Long, roundId: Long, isLastUnrevealedInRound: Boolean) {
        dao.markPairRevealed(pairId, System.currentTimeMillis())
        if (isLastUnrevealedInRound) {
            dao.setRoundCompleted(roundId, true)
        }
    }

    suspend fun revealAllInRound(roundId: Long) {
        dao.markAllPairsRevealedInRound(roundId, System.currentTimeMillis())
        dao.setRoundCompleted(roundId, true)
    }

    suspend fun clearAllHistory() {
        dao.deleteAllRounds()
    }
}
