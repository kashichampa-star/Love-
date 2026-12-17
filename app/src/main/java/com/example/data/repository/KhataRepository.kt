package com.example.data.repository

import com.example.data.dao.CustomerDao
import com.example.data.model.CustomerEntity
import com.example.data.model.CustomerWithTransactions
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KhataRepository(private val customerDao: CustomerDao) {

    val allCustomers: Flow<List<CustomerWithTransactions>> =
        customerDao.getAllCustomersWithTransactions()

    fun getCustomer(customerId: Long): Flow<CustomerWithTransactions?> =
        customerDao.getCustomerWithTransactions(customerId)

    suspend fun addCustomer(
        name: String,
        phone: String = "",
        address: String = "",
        openingDue: Double = 0.0
    ): Long = withContext(Dispatchers.IO) {
        val customer = CustomerEntity(
            name = name.trim(),
            phone = phone.trim(),
            address = address.trim()
        )
        val customerId = customerDao.insertCustomer(customer)

        if (openingDue > 0.0) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val tx = TransactionEntity(
                customerId = customerId,
                type = "due",
                amount = openingDue,
                note = "শুরুর বাকি (Opening Balance)",
                date = today
            )
            customerDao.insertTransaction(tx)
        }

        customerId
    }

    suspend fun updateCustomer(customer: CustomerEntity) = withContext(Dispatchers.IO) {
        customerDao.updateCustomer(customer)
    }

    suspend fun deleteCustomer(customerId: Long) = withContext(Dispatchers.IO) {
        customerDao.deleteCustomerById(customerId)
    }

    suspend fun addTransaction(
        customerId: Long,
        type: String, // "due" or "paid"
        amount: Double,
        note: String,
        date: String
    ): Long = withContext(Dispatchers.IO) {
        val tx = TransactionEntity(
            customerId = customerId,
            type = type,
            amount = amount,
            note = note.trim().ifEmpty { if (type == "due") "বাকি হিসাব" else "জমা পেমেন্ট" },
            date = date
        )
        customerDao.insertTransaction(tx)
    }

    suspend fun deleteTransaction(transactionId: Long) = withContext(Dispatchers.IO) {
        customerDao.deleteTransactionById(transactionId)
    }

    suspend fun restoreData(
        customersWithTxs: List<Pair<CustomerEntity, List<TransactionEntity>>>
    ) = withContext(Dispatchers.IO) {
        customerDao.clearAllTransactions()
        customerDao.clearAllCustomers()

        for ((customer, txList) in customersWithTxs) {
            val newCustomerId = customerDao.insertCustomer(customer.copy(id = 0))
            for (tx in txList) {
                customerDao.insertTransaction(tx.copy(id = 0, customerId = newCustomerId))
            }
        }
    }
}
