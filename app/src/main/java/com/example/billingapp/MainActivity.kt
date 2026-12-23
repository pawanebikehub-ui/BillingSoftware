package com.example.billingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.billingapp.backup.DriveAuthHelper
import com.example.billingapp.data.BillingDatabase
import com.example.billingapp.data.Invoice
import com.example.billingapp.data.InvoiceItem
import com.example.billingapp.data.Product
import com.example.billingapp.pdf.InvoicePdfGenerator
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            BillingDatabase::class.java,
            DriveAuthHelper.DB_NAME
        ).build()

        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                BillingScreen(db)
            }
        }
    }
}

@Composable
fun BillingScreen(db: BillingDatabase) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = db.billingDao()

    val products by dao.observeProducts().collectAsState(initial = emptyList())
    val invoices by dao.observeInvoices().collectAsState(initial = emptyList())

    var itemName by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Ready") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Store Item / Value", style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Item Name") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = itemPrice,
                onValueChange = { itemPrice = it },
                label = { Text("Price") },
                modifier = Modifier.weight(0.6f)
            )
        }

        Button(
            onClick = {
                val price = itemPrice.toDoubleOrNull()
                if (itemName.isNotBlank() && price != null && price > 0) {
                    scope.launch {
                        dao.insertProduct(Product(name = itemName.trim(), price = price))
                        itemName = ""
                        itemPrice = ""
                        statusMessage = "Item saved to Room DB"
                    }
                } else {
                    statusMessage = "Enter valid item name and price"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Item")
        }

        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Customer Name for Invoice") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (products.isEmpty()) {
                    statusMessage = "Add at least one item first"
                    return@Button
                }
                val customer = customerName.ifBlank { "Walk-in Customer" }
                val subtotal = products.sumOf { it.price }
                val tax = subtotal * 0.18
                val total = subtotal + tax
                val invNumber = "INV-${UUID.randomUUID().toString().take(6).uppercase()}"

                scope.launch {
                    val invId = dao.insertInvoice(
                        Invoice(
                            invoiceNumber = invNumber,
                            customerName = customer,
                            dateEpochMillis = System.currentTimeMillis(),
                            subtotal = subtotal,
                            taxAmount = tax,
                            totalAmount = total
                        )
                    )
                    dao.insertInvoiceItems(
                        products.map {
                            InvoiceItem(
                                invoiceId = invId,
                                productName = it.name,
                                quantity = 1,
                                unitPrice = it.price,
                                lineTotal = it.price
                            )
                        }
                    )
                    val pdfFile = InvoicePdfGenerator.generate(
                        context = context,
                        invoiceNumber = invNumber,
                        customerName = customer,
                        items = products.map { it.name to it.price },
                        subtotal = subtotal,
                        taxAmount = tax,
                        total = total
                    )
                    statusMessage = "Created $invNumber & PDF: ${pdfFile.name}"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Bill & PDF Invoice")
        }

        Text("Status: $statusMessage", style = MaterialTheme.typography.bodySmall)

        Text("Saved Invoices (${invoices.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(invoices) { inv ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("${inv.invoiceNumber} — ${inv.customerName}")
                        Text("Total: ${String.format("%.2f", inv.totalAmount)}")
                    }
                }
            }
        }
    }
}
