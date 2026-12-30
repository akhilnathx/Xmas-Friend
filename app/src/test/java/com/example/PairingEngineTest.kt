package com.example

import com.example.data.AliasGenerator
import com.example.data.DrawnPairEntity
import com.example.data.PairingEngine
import com.example.data.PairingResult
import com.example.data.ParticipantEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PairingEngineTest {

    private fun makeParticipants(count: Int): List<ParticipantEntity> {
        return (1..count).map { i ->
            ParticipantEntity(
                id = i.toLong(),
                name = "Friend $i",
                wishlist = "Gift idea $i",
                alias = "Alias $i",
                colorIndex = i,
            )
        }
    }

    @Test
    fun requiresAtLeastTwoParticipants() {
        val result = PairingEngine.generateRoundPairs(
            participants = makeParticipants(1),
            pastHistory = emptyList(),
        )
        assertTrue(result is PairingResult.NotEnoughParticipants)
    }

    @Test
    fun generatesValidNonRepeatingRoundsAcrossAllPossiblePairs() {
        val participants = makeParticipants(4) // 4 * 3 = 12 directed pairs -> 3 full disjoint rounds
        val history = mutableListOf<DrawnPairEntity>()
        val seenKeys = mutableSetOf<String>()

        for (round in 1..3) {
            val result = PairingEngine.generateRoundPairs(
                participants = participants,
                pastHistory = history,
                avoidReversePairs = false,
                random = Random(round * 31L),
            )
            assertTrue("Round $round should succeed", result is PairingResult.Success)
            val assignments = (result as PairingResult.Success).assignments
            assertEquals(participants.size, assignments.size)
            assertEquals(participants.size, assignments.map { it.first.id }.toSet().size)
            assertEquals(participants.size, assignments.map { it.second.id }.toSet().size)

            for ((giver, receiver) in assignments) {
                assertNotEquals("No self-pairing", giver.id, receiver.id)
                val key = PairingEngine.normalizePairKey(giver.name, receiver.name)
                assertTrue("Pair $key must not repeat", seenKeys.add(key))
                history.add(
                    DrawnPairEntity(
                        roundId = round.toLong(),
                        giverId = giver.id,
                        receiverId = receiver.id,
                        giverName = giver.name,
                        giverAlias = giver.alias,
                        receiverName = receiver.name,
                        receiverAlias = receiver.alias,
                        receiverWishlistSnapshot = receiver.wishlist,
                    ),
                )
            }
        }

        // 4th round must report Exhausted
        val exhaustedResult = PairingEngine.generateRoundPairs(
            participants = participants,
            pastHistory = history,
            random = Random(99L),
        )
        assertTrue(exhaustedResult is PairingResult.Exhausted)
    }

    @Test
    fun respectsAvoidReversePairsWhenPossible() {
        val participants = makeParticipants(6)
        val result = PairingEngine.generateRoundPairs(
            participants = participants,
            pastHistory = emptyList(),
            avoidReversePairs = true,
            random = Random(7L),
        )
        assertTrue(result is PairingResult.Success)
        val assignments = (result as PairingResult.Success).assignments
        val pairSet = assignments.map { it.first.id to it.second.id }.toSet()
        for ((g, r) in pairSet) {
            assertTrue("Mutual pair ($g, $r) should be avoided", (r to g) !in pairSet)
        }
    }

    @Test
    fun generatesUniqueAnonymousAliases() {
        val created = mutableSetOf<String>()
        repeat(20) {
            val alias = AliasGenerator.generateUniqueAlias(created)
            assertTrue("Alias should be unique: $alias", created.add(alias))
        }
    }
}
