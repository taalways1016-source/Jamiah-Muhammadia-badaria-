package com.example.ui.screens.admin

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FeeRecord
import com.example.data.model.Student
import com.example.ui.components.BlueSearchBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorNoticeCard
import com.example.ui.components.FeeCollectionOverviewCard
import com.example.ui.components.LoadingCard
import com.example.ui.components.OutlineBlueButton
import com.example.ui.components.PrimaryBlueButton
import com.example.ui.components.SectionCard
import com.example.ui.components.StatMetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatAmount
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.PdfExportHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminFeesScreen(
    viewModel: AdminViewModel,
    instituteName: String,
) {
    val context = LocalContext.current
    val feesState by viewModel.feesState.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()

    val students = (studentsState as? UiState.Success)?.data.orEmpty()

    var subTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var paymentTarget by remember { mutableStateOf<FeeRecord?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (subTab == 0) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("add_fee_fab"),
                    containerColor = RoyalBlue,
                    contentColor = PureWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add fee voucher")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxSize()
            ) {
                TabRow(
                    selectedTabIndex = subTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[subTab]),
                            color = PrimaryBlue
                        )
                    }
                ) {
                    Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Fee Vouchers") })
                    Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Monthly & Yearly Reports") })
                }

                when (val state = feesState) {
                    is UiState.Loading -> LoadingCard("Loading fee records...")
                    is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorNoticeCard(state.message) }
                    is UiState.Success -> {
                        val fees = state.data
                        if (subTab == 0) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                BlueSearchBar(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    placeholder = "Search student, roll #, receipt #..."
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("All", "Paid", "Partial", "Unpaid").forEach { st ->
                                        FilterChip(
                                            selected = statusFilter == st,
                                            onClick = { statusFilter = st },
                                            label = { Text(st) }
                                        )
                                    }
                                }
                            }

                            val filtered = fees.filter { fee ->
                                val matchesStatus = statusFilter == "All" || fee.status == statusFilter
                                val q = searchQuery.trim().lowercase()
                                val matchesQ = q.isBlank() ||
                                    fee.studentName.lowercase().contains(q) ||
                                    fee.rollNumber.lowercase().contains(q) ||
                                    fee.receiptNumber.lowercase().contains(q) ||
                                    fee.title.lowercase().contains(q)
                                matchesStatus && matchesQ
                            }

                            if (filtered.isEmpty()) {
                                Box(Modifier.padding(16.dp)) {
                                    EmptyStateCard(
                                        title = "No Fee Records",
                                        subtitle = "Tap + to assign a fee voucher or enter a payment."
                                    )
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filtered, key = { it.id }) { fee ->
                                        val (bg, fg) = when (fee.status) {
                                            "Paid" -> StatusPresentBg to StatusPresent
                                            "Partial" -> StatusWarningBg to StatusWarning
                                            else -> StatusAbsentBg to StatusAbsent
                                        }
                                        SectionCard {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(fee.studentName, style = MaterialTheme.typography.titleMedium)
                                                    Text(
                                                        "${fee.rollNumber} • ${fee.title} (${fee.month}/${fee.year})",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                StatusPill(fee.status, bg, fg)
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                "Total: ${formatAmount(fee.totalAmount)}  •  Paid: ${formatAmount(fee.paidAmount)}  •  Pending: ${formatAmount(fee.pendingAmount)}",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            if (fee.receiptNumber.isNotBlank()) {
                                                Text(
                                                    "Receipt: ${fee.receiptNumber} (${fee.paymentDate})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                PrimaryBlueButton(
                                                    text = if (fee.status == "Paid") "Edit Payment" else "Enter Payment",
                                                    icon = Icons.Default.Payments,
                                                    onClick = { paymentTarget = fee },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (fee.paidAmount > 0) {
                                                    OutlineBlueButton(
                                                        text = "PDF",
                                                        icon = Icons.Default.Download,
                                                        onClick = {
                                                            PdfExportHelper.generateAndShareFeeReceipt(
                                                                context,
                                                                instituteName.ifBlank { "Jamiah Muhammadia Badaria" },
                                                                fee
                                                            ).onFailure {
                                                                Toast.makeText(context, "PDF error: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                                                            }
                                                        }
                                                    )
                                                }
                                                IconButton(onClick = { viewModel.deleteFee(fee) }) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = "Delete fee",
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Monthly & Yearly Reports
                            val totalBilled = fees.sumOf { it.totalAmount }
                            val totalCollected = fees.sumOf { it.paidAmount }
                            val totalPending = fees.sumOf { it.pendingAmount }

                            val byMonth = fees.groupBy { it.month }.toSortedMap(compareByDescending { it })
                            val byYear = fees.groupBy { it.year }.toSortedMap(compareByDescending { it })

                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    FeeCollectionOverviewCard(fees = fees)
                                }
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StatMetricCard(
                                            "Collected",
                                            formatAmount(totalCollected),
                                            "Total Billed: ${formatAmount(totalBilled)}",
                                            Icons.AutoMirrored.Filled.ReceiptLong,
                                            StatusPresent,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatMetricCard(
                                            "Pending Dues",
                                            formatAmount(totalPending),
                                            "${fees.count { it.status != "Paid" }} vouchers pending",
                                            Icons.Default.AccountBalanceWallet,
                                            if (totalPending > 0) StatusAbsent else StatusPresent,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                item { Text("Yearly Fee Summary", style = MaterialTheme.typography.titleMedium) }
                                items(byYear.entries.toList(), key = { "y_${it.key}" }) { (year, list) ->
                                    SectionCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Year $year", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("${list.size} vouchers", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text("Collected: ${formatAmount(list.sumOf { it.paidAmount })}  •  Pending: ${formatAmount(list.sumOf { it.pendingAmount })}")
                                    }
                                }
                                item { Text("Monthly Fee Summary", style = MaterialTheme.typography.titleMedium) }
                                items(byMonth.entries.toList(), key = { "m_${it.key}" }) { (month, list) ->
                                    SectionCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(month, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("${list.count { it.status == "Paid" }}/${list.size} paid", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text("Collected: ${formatAmount(list.sumOf { it.paidAmount })}  •  Pending: ${formatAmount(list.sumOf { it.pendingAmount })}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateFeeDialog(
            students = students,
            onDismiss = { showCreateDialog = false },
            onSave = { fee ->
                viewModel.saveFee(fee)
                showCreateDialog = false
            }
        )
    }

    paymentTarget?.let { target ->
        EnterPaymentDialog(
            fee = target,
            onDismiss = { paymentTarget = null },
            onSave = { updated ->
                viewModel.saveFee(updated)
                paymentTarget = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateFeeDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (FeeRecord) -> Unit,
) {
    val context = LocalContext.current
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var stuExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("Monthly Tuition Fee") }
    var feeType by remember { mutableStateOf("Tuition") }
    var month by remember { mutableStateOf(SimpleDateFormat("yyyy-MM", Locale.US).format(Date())) }
    var year by remember { mutableStateOf(SimpleDateFormat("yyyy", Locale.US).format(Date())) }
    var totalStr by remember { mutableStateOf("2500") }
    var paidStr by remember { mutableStateOf("0") }
    var dueDate by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("Cash") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Student Fee") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExposedDropdownMenuBox(expanded = stuExpanded, onExpandedChange = { stuExpanded = !stuExpanded }) {
                    OutlinedTextField(
                        value = selectedStudent?.let { "${it.name} (${it.rollNumber})" } ?: "No students available",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Student") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stuExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = stuExpanded, onDismissRequest = { stuExpanded = false }) {
                        students.forEach { stu ->
                            DropdownMenuItem(
                                text = { Text("${stu.name} (${stu.rollNumber} • ${stu.className})") },
                                onClick = {
                                    selectedStudent = stu
                                    stuExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Fee Title *") }, singleLine = true)
                OutlinedTextField(value = feeType, onValueChange = { feeType = it }, label = { Text("Fee Type (Tuition / Exam / Admission)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Month") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Year") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = totalStr, onValueChange = { totalStr = it }, label = { Text("Total Amount *") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = paidStr, onValueChange = { paidStr = it }, label = { Text("Initial Paid") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(value = method, onValueChange = { method = it }, label = { Text("Payment Method") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                val stu = selectedStudent
                val total = totalStr.toDoubleOrNull() ?: 0.0
                val paid = paidStr.toDoubleOrNull() ?: 0.0
                if (stu == null || title.isBlank() || total <= 0.0) {
                    Toast.makeText(context, "Select a student and enter a valid fee amount.", Toast.LENGTH_SHORT).show()
                } else {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    onSave(
                        FeeRecord(
                            studentId = stu.id,
                            studentUid = stu.studentUid,
                            studentName = stu.name,
                            rollNumber = stu.rollNumber,
                            className = stu.className,
                            title = title,
                            feeType = feeType.ifBlank { "Tuition" },
                            month = month.ifBlank { today.take(7) },
                            year = year.ifBlank { today.take(4) },
                            dueDate = dueDate,
                            totalAmount = total,
                            paidAmount = paid.coerceAtMost(total),
                            paymentDate = if (paid > 0) today else "",
                            paymentMethod = if (paid > 0) method else ""
                        )
                    )
                }
            }) { Text("Save Fee") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EnterPaymentDialog(
    fee: FeeRecord,
    onDismiss: () -> Unit,
    onSave: (FeeRecord) -> Unit,
) {
    var paidStr by remember { mutableStateOf(fee.totalAmount.toString()) }
    var method by remember { mutableStateOf(fee.paymentMethod.ifBlank { "Cash" }) }
    var paymentDate by remember {
        mutableStateOf(fee.paymentDate.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) })
    }
    var remarks by remember { mutableStateOf(fee.remarks) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Payment • ${fee.studentName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${fee.title} • Total Fee: ${formatAmount(fee.totalAmount)}", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(value = paidStr, onValueChange = { paidStr = it }, label = { Text("Total Paid Amount") }, singleLine = true)
                OutlinedTextField(value = method, onValueChange = { method = it }, label = { Text("Payment Method (Cash / Bank / Online)") }, singleLine = true)
                OutlinedTextField(value = paymentDate, onValueChange = { paymentDate = it }, label = { Text("Payment Date (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Remarks") })
            }
        },
        confirmButton = {
            Button(onClick = {
                val paid = (paidStr.toDoubleOrNull() ?: fee.paidAmount).coerceIn(0.0, fee.totalAmount)
                onSave(
                    fee.copy(
                        paidAmount = paid,
                        paymentMethod = method,
                        paymentDate = paymentDate,
                        remarks = remarks
                    )
                )
            }) { Text("Save Payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
