package com.example.data.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.CustomerEntity
import com.example.data.model.CustomerWithTransactions
import com.example.data.model.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object KhataBackupManager {

    fun formatMoney(amount: Double): String {
        return try {
            val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            format.format(amount)
        } catch (e: Exception) {
            "₹%.2f".format(Locale.US, amount)
        }
    }

    fun exportToJson(customers: List<CustomerWithTransactions>): String {
        val root = JSONObject()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        root.put("exportDate", today)
        root.put("appName", "Customer Balance Khata")
        root.put("version", "1.0")

        val customersArray = JSONArray()
        for (item in customers) {
            val custObj = JSONObject()
            custObj.put("id", "c_${item.customer.id}")
            custObj.put("name", item.customer.name)
            custObj.put("phone", item.customer.phone)
            custObj.put("address", item.customer.address)

            val txArray = JSONArray()
            for (tx in item.transactions) {
                val txObj = JSONObject()
                txObj.put("id", "t_${tx.id}")
                txObj.put("type", tx.type)
                txObj.put("amount", tx.amount)
                txObj.put("note", tx.note)
                txObj.put("date", tx.date)
                txArray.put(txObj)
            }
            custObj.put("transactions", txArray)
            customersArray.put(custObj)
        }
        root.put("customers", customersArray)
        return root.toString(2)
    }

    fun parseFromJson(jsonString: String): List<Pair<CustomerEntity, List<TransactionEntity>>> {
        val list = mutableListOf<Pair<CustomerEntity, List<TransactionEntity>>>()
        val root = JSONObject(jsonString)
        val customersArray = root.optJSONArray("customers") ?: JSONArray()

        for (i in 0 until customersArray.length()) {
            val custObj = customersArray.getJSONObject(i)
            val name = custObj.optString("name", "Unknown")
            val phone = custObj.optString("phone", "")
            val address = custObj.optString("address", "")
            val customer = CustomerEntity(name = name, phone = phone, address = address)

            val txList = mutableListOf<TransactionEntity>()
            val txArray = custObj.optJSONArray("transactions")
            if (txArray != null) {
                for (j in 0 until txArray.length()) {
                    val txObj = txArray.getJSONObject(j)
                    val type = txObj.optString("type", "due")
                    val amount = txObj.optDouble("amount", 0.0)
                    val note = txObj.optString("note", "")
                    val date = txObj.optString(
                        "date",
                        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    )
                    txList.add(
                        TransactionEntity(
                            customerId = 0,
                            type = type,
                            amount = amount,
                            note = note,
                            date = date
                        )
                    )
                }
            }
            list.add(customer to txList)
        }
        return list
    }

    fun generateCustomerStatement(item: CustomerWithTransactions): String {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val sb = StringBuilder()
        sb.append("📋 *কাস্টমার হিসাব বিবরণী (Khata Statement)*\n")
        sb.append("👤 নাম: ${item.customer.name}\n")
        if (item.customer.phone.isNotBlank()) {
            sb.append("📞 ফোন: ${item.customer.phone}\n")
        }
        sb.append("📅 তারিখ: $today\n")
        sb.append("─────────────────────────\n")
        sb.append("মোট বাকি (Total Due): ${formatMoney(item.totalDue)}\n")
        sb.append("মোট জমা (Total Paid): ${formatMoney(item.totalPaid)}\n")
        sb.append("─────────────────────────\n")
        if (item.isDue) {
            sb.append("🔴 *বর্তমান পাওনা বাকি: ${formatMoney(item.netBalance)}*\n")
            sb.append("অনুগ্রহ করে দ্রুত আপনার বাকি পরিশোধ করার জন্য অনুরোধ রইল।\n")
        } else if (item.netBalance < -0.01) {
            sb.append("🟢 *বর্তমান জমা/অ্যাডভান্স: ${formatMoney(-item.netBalance)}*\n")
        } else {
            sb.append("✅ *হিসাব সম্পূর্ণ ক্লিয়ার (Nil Balance)*\n")
        }
        sb.append("─────────────────────────\n")
        sb.append("সর্বশেষ লেনদেন:\n")
        val recentTxs = item.transactions.take(5)
        if (recentTxs.isEmpty()) {
            sb.append("(কোনো লেনদেন রেকর্ড নেই)\n")
        } else {
            for (tx in recentTxs) {
                val sign = if (tx.type == "due") "+বাকি" else "-জমা"
                sb.append("• ${tx.date} | $sign: ${formatMoney(tx.amount)} (${tx.note})\n")
            }
        }
        sb.append("─────────────────────────\n")
        sb.append("Customer Balance Khata দ্বারা প্রস্তুত")
        return sb.toString()
    }

    fun shareText(context: Context, text: String, title: String = "Share Statement") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun openDialer(context: Context, phone: String) {
        if (phone.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phone")
        }
        context.startActivity(intent)
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        try {
            val cleanPhone = phone.replace("+", "").replace("-", "").replace(" ", "").trim()
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(message)}")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (e: Exception) {
            shareText(context, message, "Send via")
        }
    }
}
