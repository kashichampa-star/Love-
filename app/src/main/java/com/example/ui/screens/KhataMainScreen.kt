package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CustomerWithTransactions
import com.example.ui.KhataViewModel
import com.example.ui.components.AddCustomerDialog
import com.example.ui.components.AddTransactionDialog
import com.example.ui.components.BackupRestoreDialog
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.ScannerDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KhataMainScreen(
    viewModel: KhataViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var showAddTxDialog by remember { mutableStateOf(false) }
    var addTxType by remember { mutableStateOf("due") }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showScannerDialog by remember { mutableStateOf(false) }

    var customerToDelete by remember { mutableStateOf<CustomerWithTransactions?>(null) }
    var txToDeleteId by remember { mutableStateOf<Long?>(null) }

    // Toast/Snackbar notifications
    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.dismissToast()
        }
    }

    val loadSampleDataAction = {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModel.addCustomer("রাহুল দাস", "9876543210", "বাজার রোড", 1500.0)
        viewModel.addCustomer("সুমন বিশ্বাস", "9832104567", "দোকান নং ১২", 0.0)
        viewModel.addCustomer("মো: আরিফুল ইসলাম", "9812345678", "মেইন রোড", 3200.0)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val isWideScreen = maxWidth >= 760.dp

            if (isWideScreen) {
                // Tablet / Desktop Split View Layout
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    ) {
                        CustomerListScreen(
                            customers = uiState.customers,
                            filteredCustomers = uiState.filteredCustomers,
                            selectedCustomerId = uiState.selectedCustomerId,
                            searchQuery = uiState.searchQuery,
                            filterType = uiState.filterType,
                            totalDue = uiState.totalDue,
                            totalReceived = uiState.totalReceived,
                            totalCustomers = uiState.totalCustomers,
                            onSearchChanged = viewModel::onSearchQueryChanged,
                            onFilterChanged = viewModel::onFilterChanged,
                            onSelectCustomer = { id -> viewModel.selectCustomer(id) },
                            onOpenAddCustomer = { showAddCustomerDialog = true },
                            onOpenScanner = { showScannerDialog = true },
                            onOpenBackupDialog = { showBackupDialog = true },
                            onLoadSampleData = loadSampleDataAction
                        )
                    }

                    VerticalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        thickness = 1.dp
                    )

                    Box(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                    ) {
                        val selected = uiState.selectedCustomer
                        if (selected != null) {
                            CustomerLedgerScreen(
                                customerWithTxs = selected,
                                onBack = { viewModel.selectCustomer(null) },
                                onAddDue = {
                                    addTxType = "due"
                                    showAddTxDialog = true
                                },
                                onAddPaid = {
                                    addTxType = "paid"
                                    showAddTxDialog = true
                                },
                                onDeleteCustomer = { customerToDelete = selected },
                                onDeleteTransaction = { txId -> txToDeleteId = txId },
                                isEmbeddedInWideScreen = true
                            )
                        } else {
                            WideScreenEmptySelection()
                        }
                    }
                }
            } else {
                // Mobile Handheld Single Pane with State Navigation
                if (uiState.selectedCustomerId != null && uiState.selectedCustomer != null) {
                    val customer = uiState.selectedCustomer!!
                    CustomerLedgerScreen(
                        customerWithTxs = customer,
                        onBack = { viewModel.selectCustomer(null) },
                        onAddDue = {
                            addTxType = "due"
                            showAddTxDialog = true
                        },
                        onAddPaid = {
                            addTxType = "paid"
                            showAddTxDialog = true
                        },
                        onDeleteCustomer = { customerToDelete = customer },
                        onDeleteTransaction = { txId -> txToDeleteId = txId },
                        isEmbeddedInWideScreen = false
                    )
                } else {
                    CustomerListScreen(
                        customers = uiState.customers,
                        filteredCustomers = uiState.filteredCustomers,
                        selectedCustomerId = null,
                        searchQuery = uiState.searchQuery,
                        filterType = uiState.filterType,
                        totalDue = uiState.totalDue,
                        totalReceived = uiState.totalReceived,
                        totalCustomers = uiState.totalCustomers,
                        onSearchChanged = viewModel::onSearchQueryChanged,
                        onFilterChanged = viewModel::onFilterChanged,
                        onSelectCustomer = { id -> viewModel.selectCustomer(id) },
                        onOpenAddCustomer = { showAddCustomerDialog = true },
                        onOpenScanner = { showScannerDialog = true },
                        onOpenBackupDialog = { showBackupDialog = true },
                        onLoadSampleData = loadSampleDataAction
                    )
                }
            }
        }
    }

    // Add Customer Dialog
    if (showAddCustomerDialog) {
        AddCustomerDialog(
            onDismiss = { showAddCustomerDialog = false },
            onConfirm = { name, phone, address, openingDue ->
                viewModel.addCustomer(name, phone, address, openingDue)
                showAddCustomerDialog = false
            }
        )
    }

    // Scanner Dialog
    if (showScannerDialog) {
        ScannerDialog(
            onScanSuccess = { scannedText, inferredAmount ->
                showScannerDialog = false
                Toast.makeText(context, "স্ক্যান সফল: $scannedText", Toast.LENGTH_LONG).show()
                // If a customer is selected, we can prompt or add transaction, or if none, search/add
                val selected = uiState.selectedCustomer
                if (selected != null && inferredAmount != null && inferredAmount > 0.0) {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    viewModel.addTransaction(selected.customer.id, "due", inferredAmount, "স্ক্যান বিল: $scannedText", today)
                } else if (uiState.customers.isNotEmpty()) {
                    // Select first customer or search
                    viewModel.onSearchQueryChanged(scannedText.take(10))
                }
            },
            onDismiss = { showScannerDialog = false }
        )
    }

    // Add Transaction Dialog
    if (showAddTxDialog && uiState.selectedCustomer != null) {
        val customer = uiState.selectedCustomer!!
        AddTransactionDialog(
            initialType = addTxType,
            customerName = customer.customer.name,
            onDismiss = { showAddTxDialog = false },
            onConfirm = { type, amount, note, date ->
                viewModel.addTransaction(customer.customer.id, type, amount, note, date)
                showAddTxDialog = false
            }
        )
    }

    // Backup & Restore Dialog
    if (showBackupDialog) {
        BackupRestoreDialog(
            currentJson = viewModel.exportBackupJson(),
            onRestoreJson = { jsonStr ->
                viewModel.importBackupJson(jsonStr) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    if (success) {
                        showBackupDialog = false
                    }
                }
            },
            onLoadSampleData = {
                loadSampleDataAction()
                showBackupDialog = false
            },
            onDismiss = { showBackupDialog = false }
        )
    }

    // Confirm Delete Customer Dialog
    customerToDelete?.let { cust ->
        ConfirmDeleteDialog(
            title = "কাস্টমার মুছে ফেলতে চান?",
            message = "আপনি কি নিশ্চিত যে '${cust.customer.name}' এবং তার সমস্ত বাকি/জমা হিসাব স্থায়ীভাবে মুছে ফেলতে চান?",
            onConfirm = {
                viewModel.deleteCustomer(cust.customer.id)
                customerToDelete = null
            },
            onDismiss = { customerToDelete = null }
        )
    }

    // Confirm Delete Transaction Dialog
    txToDeleteId?.let { txId ->
        ConfirmDeleteDialog(
            title = "লেনদেন মুছে ফেলতে চান?",
            message = "আপনি কি এই এন্ট্রিটি হিসাব খাতা থেকে মুছে ফেলতে চান?",
            onConfirm = {
                viewModel.deleteTransaction(txId)
                txToDeleteId = null
            },
            onDismiss = { txToDeleteId = null }
        )
    }
}

@Composable
fun WideScreenEmptySelection(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.padding(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "কাস্টমার খাতা নির্বাচন করুন",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "বাম পাশের তালিকা থেকে একজন কাস্টমার নির্বাচন করুন অথবা নতুন কাস্টমার যোগ করুন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
