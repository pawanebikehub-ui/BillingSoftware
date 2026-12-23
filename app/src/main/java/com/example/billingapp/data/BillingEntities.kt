package com.example.billingapp.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val price: Double,
    val taxRate: Double = 0.0,
    val unit: String = "pcs"
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerName: String,
    val dateEpochMillis: Long,
    val subtotal: Double,
    val taxAmount: Double,
    val totalAmount: Double
)

@Entity(tableName = "invoice_items")
data class InvoiceItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val lineTotal: Double
)

@Dao
interface BillingDao {
    @Insert
    suspend fun insertProduct(product: Product): Long

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeProducts(): Flow<List<Product>>

    @Insert
    suspend fun insertInvoice(invoice: Invoice): Long

    @Insert
    suspend fun insertInvoiceItems(items: List<InvoiceItem>)

    @Query("SELECT * FROM invoices ORDER BY id DESC")
    fun observeInvoices(): Flow<List<Invoice>>
}

@Database(
    entities = [Product::class, Invoice::class, InvoiceItem::class],
    version = 1,
    exportSchema = false
)
abstract class BillingDatabase : RoomDatabase() {
    abstract fun billingDao(): BillingDao
}
