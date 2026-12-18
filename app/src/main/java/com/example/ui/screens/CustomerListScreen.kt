package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomerWithTransactions
import com.example.ui.FilterType
import com.example.ui.components.CustomerListItem
import com.example.ui.components.StatsOverviewSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(
    customers: List<CustomerWithTransactions>,
    filteredCustomers: List<CustomerWithTransactions>,
    selectedCustomerId: Long?,
    searchQuery: String,
    filterType: FilterType,
    totalDue: Double,
    totalReceived: Double,
    totalCustomers: Int,
    onSearchChanged: (String) -> Unit,
    onFilterChanged: (FilterType) -> Unit,
    onSelectCustomer: (Long) -> Unit,
    onOpenAddCustomer: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenBackupDialog: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kashi Das - Customer Khata",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                        Text(
                            text = "কাশি দাস কাস্টমার বাকি ও জমা হিসাব খাতা",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenScanner,
                        modifier = Modifier.testTag("btn_top_scanner")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "QR / Bill Scanner",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onOpenBackupDialog,
                        modifier = Modifier.testTag("btn_top_backup")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Backup and Restore"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenScanner,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_bottom_scanner")
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("📷 স্ক্যানার (Scanner)", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onOpenAddCustomer,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_bottom_add_customer")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("+ কাস্টমার", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Stats Section
            item {
                StatsOverviewSection(
                    totalDue = totalDue,
                    totalReceived = totalReceived,
                    totalCustomers = totalCustomers
                )
            }

            // Search Bar & Filter Chips
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChanged,
                        placeholder = { Text("নাম বা ফোন নম্বর দিয়ে খুঁজুন...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChanged("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_search_customers")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterType == FilterType.ALL,
                            onClick = { onFilterChanged(FilterType.ALL) },
                            label = { Text("সকল (${customers.size})") },
                            modifier = Modifier.testTag("filter_all")
                        )

                        val dueCount = customers.count { it.isDue }
                        FilterChip(
                            selected = filterType == FilterType.DUE_ONLY,
                            onClick = { onFilterChanged(FilterType.DUE_ONLY) },
                            label = { Text("বাকি আছে ($dueCount)") },
                            modifier = Modifier.testTag("filter_due")
                        )

                        val settledCount = customers.count { !it.isDue }
                        FilterChip(
                            selected = filterType == FilterType.SETTLED_ONLY,
                            onClick = { onFilterChanged(FilterType.SETTLED_ONLY) },
                            label = { Text("ক্লিয়ার ($settledCount)") },
                            modifier = Modifier.testTag("filter_settled")
                        )
                    }
                }
            }

            // Customer List
            if (filteredCustomers.isEmpty()) {
                item {
                    EmptyCustomerState(
                        isSearching = searchQuery.isNotEmpty() || filterType != FilterType.ALL,
                        onAddCustomer = onOpenAddCustomer,
                        onLoadSampleData = onLoadSampleData
                    )
                }
            } else {
                items(
                    items = filteredCustomers,
                    key = { it.customer.id }
                ) { item ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        CustomerListItem(
                            customerWithTxs = item,
                            isSelected = item.customer.id == selectedCustomerId,
                            onClick = { onSelectCustomer(item.customer.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyCustomerState(
    isSearching: Boolean,
    onAddCustomer: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(54.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isSearching) "কোনো কাস্টমার খুঁজে পাওয়া যায়নি" else "এখনও কোনো কাস্টমার যুক্ত করা হয়নি",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isSearching) "ফিল্টার বা সার্চ কি-ওয়ার্ড পরিবর্তন করে চেষ্টা করুন।" else "নতুন কাস্টমার যোগ করে বাকি ও জমা হিসাব রাখা শুরু করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onAddCustomer,
                modifier = Modifier.testTag("btn_empty_add_customer")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("নতুন কাস্টমার যোগ করুন")
            }

            if (!isSearching) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onLoadSampleData,
                    modifier = Modifier.testTag("btn_empty_load_sample")
                ) {
                    Text("নমুনা ডেমো ডেটা লোড করুন")
                }
            }
        }
    }
}
