package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Embedded
import androidx.room.Relation

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["customerId"])]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerId: Long,
    val type: String, // "due" or "paid"
    val amount: Double,
    val note: String = "",
    val date: String, // YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomerWithTransactions(
    @Embedded
    val customer: CustomerEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "customerId"
    )
    val transactions: List<TransactionEntity> = emptyList()
) {
    val netBalance: Double
        get() = transactions.fold(0.0) { acc, tx ->
            if (tx.type == "due") acc + tx.amount else acc - tx.amount
        }

    val isDue: Boolean
        get() = netBalance > 0.001

    val totalDue: Double
        get() = transactions.filter { it.type == "due" }.sumOf { it.amount }

    val totalPaid: Double
        get() = transactions.filter { it.type == "paid" }.sumOf { it.amount }
}
