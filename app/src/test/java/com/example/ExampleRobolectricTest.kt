package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CustomerEntity
import com.example.data.model.CustomerWithTransactions
import com.example.data.model.TransactionEntity
import com.example.data.util.KhataBackupManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `test customer balance calculations`() {
        val customer = CustomerEntity(id = 1, name = "Rahul Das", phone = "9876543210")
        val txs = listOf(
            TransactionEntity(id = 1, customerId = 1, type = "due", amount = 1000.0, note = "Goods", date = "2026-12-17"),
            TransactionEntity(id = 2, customerId = 1, type = "due", amount = 500.0, note = "Extra", date = "2026-12-17"),
            TransactionEntity(id = 3, customerId = 1, type = "paid", amount = 300.0, note = "Cash", date = "2026-12-17")
        )
        val customerWithTxs = CustomerWithTransactions(customer, txs)

        assertEquals(1200.0, customerWithTxs.netBalance, 0.001)
        assertTrue(customerWithTxs.isDue)
        assertEquals(1500.0, customerWithTxs.totalDue, 0.001)
        assertEquals(300.0, customerWithTxs.totalPaid, 0.001)
    }

    @Test
    fun `test json backup and restore cycle with robolectric`() {
        val customer = CustomerEntity(id = 1, name = "Suman Biswas", phone = "9832104567")
        val txs = listOf(
            TransactionEntity(id = 1, customerId = 1, type = "due", amount = 2500.0, note = "Cement", date = "2026-12-17"),
            TransactionEntity(id = 2, customerId = 1, type = "paid", amount = 2500.0, note = "UPI", date = "2026-12-17")
        )
        val list = listOf(CustomerWithTransactions(customer, txs))

        val json = KhataBackupManager.exportToJson(list)
        assertTrue(json.contains("Suman Biswas"))
        assertTrue(json.contains("2500"))

        val parsed = KhataBackupManager.parseFromJson(json)
        assertEquals(1, parsed.size)
        assertEquals("Suman Biswas", parsed[0].first.name)
        assertEquals(2, parsed[0].second.size)
    }

    @Test
    fun `test customer statement text generation`() {
        val customer = CustomerEntity(id = 1, name = "Md. Ariful Islam", phone = "9812345678")
        val txs = listOf(
            TransactionEntity(id = 1, customerId = 1, type = "due", amount = 500.0, note = "Invoice #1", date = "2026-12-17")
        )
        val customerWithTxs = CustomerWithTransactions(customer, txs)
        val statement = KhataBackupManager.generateCustomerStatement(customerWithTxs)

        assertTrue(statement.contains("Md. Ariful Islam"))
        assertTrue(statement.contains("9812345678"))
        assertTrue(statement.contains("500"))
    }
}
