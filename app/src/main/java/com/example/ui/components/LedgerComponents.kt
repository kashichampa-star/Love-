package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomerWithTransactions
import com.example.data.model.TransactionEntity
import com.example.data.util.KhataBackupManager
import com.example.ui.theme.KhataDueRed
import com.example.ui.theme.KhataDueRedContainer
import com.example.ui.theme.KhataPaidGreen
import com.example.ui.theme.KhataPaidGreenContainer
import kotlin.math.abs

@Composable
fun CustomerLedgerHeader(
    customerWithTxs: CustomerWithTransactions,
    onDeleteCustomer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customer = customerWithTxs.customer
    val balance = customerWithTxs.netBalance
    val isDue = customerWithTxs.isDue
    val isAdvance = balance < -0.01

    val balanceColor = when {
        isDue -> KhataDueRed
        isAdvance -> KhataPaidGreen
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val balanceTitle = when {
        isDue -> "বর্তমান বাকি পাওনা (Total Due)"
        isAdvance -> "বর্তমান অ্যাডভান্স জমা (Advance)"
        else -> "বর্তমান ব্যালেন্স (হিসাব ক্লিয়ার)"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("customer_ledger_header"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Customer Details & Delete Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customer.name,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (customer.phone.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "মোবাইল: ${customer.phone}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (customer.address.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ঠিকানা: ${customer.address}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                IconButton(
                    onClick = onDeleteCustomer,
                    modifier = Modifier.testTag("btn_delete_customer")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Customer",
                        tint = KhataDueRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons: Call, WhatsApp Reminder, Share Statement
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (customer.phone.isNotBlank()) {
                    FilledTonalButton(
                        onClick = { KhataBackupManager.openDialer(context, customer.phone) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_call_customer")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("কল করুন", fontSize = 13.sp)
                    }

                    FilledTonalButton(
                        onClick = {
                            val statement = KhataBackupManager.generateCustomerStatement(customerWithTxs)
                            KhataBackupManager.openWhatsApp(context, customer.phone, statement)
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = KhataPaidGreenContainer,
                            contentColor = KhataPaidGreen
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_whatsapp_reminder")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("হোয়াটসঅ্যাপ", fontSize = 13.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            val statement = KhataBackupManager.generateCustomerStatement(customerWithTxs)
                            KhataBackupManager.shareText(context, statement, "Customer Statement")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_share_statement")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("বিবরণী শেয়ার করুন (Share Statement)")
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            // Balance Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    isDue -> KhataDueRedContainer.copy(alpha = 0.6f)
                    isAdvance -> KhataPaidGreenContainer.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = balanceTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = KhataBackupManager.formatMoney(abs(balance)),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = balanceColor
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "মোট বাকি: ${KhataBackupManager.formatMoney(customerWithTxs.totalDue)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KhataDueRed
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "মোট জমা: ${KhataBackupManager.formatMoney(customerWithTxs.totalPaid)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KhataPaidGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionActionButtons(
    onAddDue: () -> Unit,
    onAddPaid: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onAddDue,
            colors = ButtonDefaults.buttonColors(
                containerColor = KhataDueRed,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("btn_quick_add_due")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("+ বাকি দিলাম (Due)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Button(
            onClick = onAddPaid,
            colors = ButtonDefaults.buttonColors(
                containerColor = KhataPaidGreen,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("btn_quick_add_paid")
        ) {
            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("- জমা পেলাম (Paid)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun TransactionRowItem(
    transaction: TransactionEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDue = transaction.type == "due"
    val accentColor = if (isDue) KhataDueRed else KhataPaidGreen
    val containerColor = if (isDue) KhataDueRedContainer else KhataPaidGreenContainer

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("transaction_item_${transaction.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type Badge Icon
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isDue) "বাকি" else "জমা",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Note and Date
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.note.ifEmpty { if (isDue) "বাকি হিসাব" else "জমা পেমেন্ট" },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = transaction.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount
            Text(
                text = "${if (isDue) "+" else "-"}${KhataBackupManager.formatMoney(transaction.amount)}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = accentColor
            )

            Spacer(modifier = Modifier.width(4.dp))

            // Delete action (ensuring 48dp minimum touch target)
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("btn_delete_tx_${transaction.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete Entry",
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
