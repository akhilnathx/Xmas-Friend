package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "participants")
data class ParticipantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val wishlist: String = "",
    val alias: String,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "draw_rounds")
data class DrawRoundEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roundNumber: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
)

@Entity(
    tableName = "drawn_pairs",
    foreignKeys = [
        ForeignKey(
            entity = DrawRoundEntity::class,
            parentColumns = ["id"],
            childColumns = ["roundId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("roundId")],
)
data class DrawnPairEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roundId: Long,
    val giverId: Long,
    val receiverId: Long,
    val giverName: String,
    val giverAlias: String,
    val receiverName: String,
    val receiverAlias: String,
    val receiverWishlistSnapshot: String = "",
    val isRevealed: Boolean = false,
    val drawnAt: Long? = null,
)

data class RoundWithPairs(
    @Embedded val round: DrawRoundEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "roundId",
    )
    val pairs: List<DrawnPairEntity>,
)

object AliasGenerator {
    private val adjectives = listOf(
        "Frosty", "Golden", "Cinnamon", "Velvet", "Starlight", "Mistletoe",
        "Jingle", "Sugarplum", "Nutmeg", "Evergreen", "Tinsel", "Silver",
        "Ginger", "Winter", "Holly", "Caramel", "Spruce", "Crystal",
        "Cranberry", "Fireside", "Snowdrift", "Pinecone", "Peppermint", "Aurora",
    )

    private val nouns = listOf(
        "Fox", "Robin", "Owl", "Stag", "Hare", "Wren",
        "Bear", "Bell", "Pine", "Star", "Elk", "Dove",
        "Finch", "Sleigh", "Spark", "Lantern", "Garland", "Berry",
        "Lynx", "Otter", "Swan", "Badger", "Wreath", "Candle",
    )

    fun generateUniqueAlias(existingAliases: Set<String>): String {
        val normalizedExisting = existingAliases.map { it.lowercase() }.toSet()
        val shuffledAdj = adjectives.shuffled()
        val shuffledNouns = nouns.shuffled()
        for (adj in shuffledAdj) {
            for (noun in shuffledNouns) {
                val candidate = "$adj $noun"
                if (candidate.lowercase() !in normalizedExisting) {
                    return candidate
                }
            }
        }
        return "Holiday Guest ${existingAliases.size + 1}"
    }
}
