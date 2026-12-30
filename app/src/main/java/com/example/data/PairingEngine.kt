package com.example.data

import kotlin.random.Random

sealed interface PairingResult {
    data class Success(val assignments: List<Pair<ParticipantEntity, ParticipantEntity>>) : PairingResult
    data class NotEnoughParticipants(val count: Int) : PairingResult
    data class Exhausted(val usedPairsCount: Int, val maxPossiblePairs: Int) : PairingResult
}

/**
 * Pure Kotlin non-repeating Secret Santa pairing engine.
 *
 * Uses randomized backtracking with a Minimum Remaining Values (MRV) heuristic so every
 * participant gives to exactly one other participant, receives from exactly one other participant,
 * never draws themselves, and never repeats a previously recorded (giver -> receiver) pairing.
 */
object PairingEngine {

    fun normalizePairKey(giverName: String, receiverName: String): String {
        return "${giverName.trim().lowercase()}->${receiverName.trim().lowercase()}"
    }

    fun buildForbiddenKeySet(history: List<DrawnPairEntity>): Set<String> {
        return history.map { normalizePairKey(it.giverName, it.receiverName) }.toSet()
    }

    fun maxPossibleDirectedPairs(participantCount: Int): Int {
        if (participantCount < 2) return 0
        return participantCount * (participantCount - 1)
    }

    fun countUsedPairsForParticipants(
        participants: List<ParticipantEntity>,
        history: List<DrawnPairEntity>,
    ): Int {
        val activeNames = participants.map { it.name.trim().lowercase() }.toSet()
        return history
            .filter {
                it.giverName.trim().lowercase() in activeNames &&
                    it.receiverName.trim().lowercase() in activeNames &&
                    it.giverName.trim().lowercase() != it.receiverName.trim().lowercase()
            }
            .map { normalizePairKey(it.giverName, it.receiverName) }
            .toSet()
            .size
    }

    fun generateRoundPairs(
        participants: List<ParticipantEntity>,
        pastHistory: List<DrawnPairEntity>,
        avoidReversePairs: Boolean = false,
        random: Random = Random.Default,
    ): PairingResult {
        if (participants.size < 2) {
            return PairingResult.NotEnoughParticipants(participants.size)
        }

        val forbiddenKeys = buildForbiddenKeySet(pastHistory)
        val n = participants.size
        val disallowReverse = avoidReversePairs && n >= 4

        // Build allowed receiver indices per giver
        val allowed = Array(n) { giverIdx ->
            val giver = participants[giverIdx]
            (0 until n).filter { receiverIdx ->
                if (receiverIdx == giverIdx) return@filter false
                val receiver = participants[receiverIdx]
                normalizePairKey(giver.name, receiver.name) !in forbiddenKeys
            }.toMutableList()
        }

        // Quick feasibility check: every giver must have >= 1 option and every receiver must be reachable
        val receiverReachable = BooleanArray(n)
        for (i in 0 until n) {
            if (allowed[i].isEmpty()) {
                return PairingResult.Exhausted(
                    usedPairsCount = countUsedPairsForParticipants(participants, pastHistory),
                    maxPossiblePairs = maxPossibleDirectedPairs(n),
                )
            }
            for (r in allowed[i]) receiverReachable[r] = true
        }
        if (receiverReachable.any { !it }) {
            return PairingResult.Exhausted(
                usedPairsCount = countUsedPairsForParticipants(participants, pastHistory),
                maxPossiblePairs = maxPossibleDirectedPairs(n),
            )
        }

        // Shuffle candidate order for true randomness
        for (list in allowed) {
            list.shuffle(random)
        }

        val assignment = IntArray(n) { -1 }
        val usedReceiver = BooleanArray(n)
        var stepBudget = 150_000

        fun backtrack(assignedCount: Int): Boolean {
            if (assignedCount == n) return true
            if (--stepBudget <= 0) return false

            // MRV: pick unassigned giver with fewest remaining valid receivers (tie-break randomly)
            var bestGiver = -1
            var bestOptions: List<Int> = emptyList()
            var bestSize = Int.MAX_VALUE

            for (g in 0 until n) {
                if (assignment[g] != -1) continue
                val options = allowed[g].filter { r ->
                    !usedReceiver[r] && (!disallowReverse || assignment[r] != g)
                }
                if (options.isEmpty()) return false
                if (options.size < bestSize) {
                    bestSize = options.size
                    bestGiver = g
                    bestOptions = options
                    if (bestSize == 1) break
                }
            }

            if (bestGiver == -1) return false

            for (r in bestOptions) {
                assignment[bestGiver] = r
                usedReceiver[r] = true
                if (backtrack(assignedCount + 1)) return true
                assignment[bestGiver] = -1
                usedReceiver[r] = false
            }
            return false
        }

        val found = backtrack(0)
        if (!found) {
            // If reverse-pair avoidance prevented a solution on a heavily constrained history,
            // fall back cleanly to allowing mutual pairs before declaring exhaustion.
            if (disallowReverse) {
                return generateRoundPairs(
                    participants = participants,
                    pastHistory = pastHistory,
                    avoidReversePairs = false,
                    random = random,
                )
            }
            return PairingResult.Exhausted(
                usedPairsCount = countUsedPairsForParticipants(participants, pastHistory),
                maxPossiblePairs = maxPossibleDirectedPairs(n),
            )
        }

        val resultPairs = (0 until n).map { g ->
            participants[g] to participants[assignment[g]]
        }.shuffled(random)

        return PairingResult.Success(resultPairs)
    }
}
