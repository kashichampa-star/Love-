package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomerWithTransactions
import com.example.data.model.TransactionEntity
import com.example.data.util.KhataBackupManager
import com.example.ui.components.CustomerLedgerHeader
import com.example.ui.components.TransactionActionButtons
import com.example.ui.components.TransactionRowItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerLedgerScreen(
    customerWithTxs: CustomerWithTransactions,
    onBack: () -> Unit,
    onAddDue: () -> Unit,
    onAddPaid: () -> Unit,
    onDeleteCustomer: () -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    isEmbeddedInWideScreen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customer = customerWithTxs.customer
    val sortedTransactions = customerWithTxs.transactions.sortedWith(
        compareByDescending<TransactionEntity> { it.date }.thenByDescending { it.id }
    )

    if (!isEmbeddedInWideScreen) {
        BackHandler {
            onBack()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = customer.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (customer.phone.isNotBlank()) customer.phone else "হিসাব খাতা",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    if (!isEmbeddedInWideScreen) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("btn_ledger_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to customers"
                            )
                        }
                    }
                },
                actions = {
                    if (customer.phone.isNotBlank()) {
                        IconButton(
                            onClick = { KhataBackupManager.openDialer(context, customer.phone) },
                            modifier = Modifier.testTag("btn_top_call")
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call Customer")
                        }
                    }

                    IconButton(
                        onClick = {
                            val statement = KhataBackupManager.generateCustomerStatement(customerWithTxs)
                            KhataBackupManager.shareText(context, statement, "Share Statement")
                        },
                        modifier = Modifier.testTag("btn_top_share_statement")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Statement")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Customer Header & Balance Card
            item {
                CustomerLedgerHeader(
                    customerWithTxs = customerWithTxs,
                    onDeleteCustomer = onDeleteCustomer
                )
            }

            // Quick Add Due / Add Paid Action Buttons
            item {
                TransactionActionButtons(
                    onAddDue = onAddDue,
                    onAddPaid = onAddPaid
                )
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "লেনদেনের ইতিহাস (${sortedTransactions.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "নতুন থেকে পুরনো",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Transactions List
            if (sortedTransactions.isEmpty()) {
                item {
                    EmptyTransactionState()
                }
            } else {
                items(
                    items = sortedTransactions,
                    key = { it.id }
                ) { tx ->
                    TransactionRowItem(
                        transaction = tx,
                        onDelete = { onDeleteTransaction(tx.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyTransactionState(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(50.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "এখনও কোনো লেনদেন যোগ করা হয়নি",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "উপরের লাল (+ বাকি) বা সবুজ (- জমা) বাটন চেপে প্রথম লেনদেনটি এন্ট্রি করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
