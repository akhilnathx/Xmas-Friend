package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KrisKringleDao {

    @Query("SELECT * FROM participants ORDER BY createdAt ASC, id ASC")
    fun observeParticipants(): Flow<List<ParticipantEntity>>

    @Query("SELECT * FROM participants ORDER BY createdAt ASC, id ASC")
    suspend fun getParticipants(): List<ParticipantEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertParticipant(participant: ParticipantEntity): Long

    @Update
    suspend fun updateParticipant(participant: ParticipantEntity)

    @Query("DELETE FROM participants WHERE id = :id")
    suspend fun deleteParticipantById(id: Long)

    @Query("DELETE FROM participants")
    suspend fun deleteAllParticipants()

    @Transaction
    @Query("SELECT * FROM draw_rounds ORDER BY roundNumber DESC")
    fun observeRoundsWithPairs(): Flow<List<RoundWithPairs>>

    @Query("SELECT * FROM drawn_pairs")
    fun observeAllPairs(): Flow<List<DrawnPairEntity>>

    @Query("SELECT * FROM drawn_pairs")
    suspend fun getAllPairs(): List<DrawnPairEntity>

    @Query("SELECT COALESCE(MAX(roundNumber), 0) FROM draw_rounds")
    suspend fun getMaxRoundNumber(): Int

    @Insert
    suspend fun insertRound(round: DrawRoundEntity): Long

    @Insert
    suspend fun insertPairs(pairs: List<DrawnPairEntity>): List<Long>

    @Query("UPDATE drawn_pairs SET isRevealed = 1, drawnAt = :drawnAt WHERE id = :pairId")
    suspend fun markPairRevealed(pairId: Long, drawnAt: Long)

    @Query("UPDATE drawn_pairs SET isRevealed = 1, drawnAt = COALESCE(drawnAt, :drawnAt) WHERE roundId = :roundId")
    suspend fun markAllPairsRevealedInRound(roundId: Long, drawnAt: Long)

    @Query("UPDATE draw_rounds SET isCompleted = :completed WHERE id = :roundId")
    suspend fun setRoundCompleted(roundId: Long, completed: Boolean)

    @Query("DELETE FROM draw_rounds")
    suspend fun deleteAllRounds()
}
