package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AttendanceRecord
import com.example.data.model.Student
import com.example.ui.components.AttendanceOverviewChartCard
import com.example.ui.components.BlueSearchBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorNoticeCard
import com.example.ui.components.LoadingCard
import com.example.ui.components.MonthlyAttendanceCalendarCard
import com.example.ui.components.OutlineBlueButton
import com.example.ui.components.PrimaryBlueButton
import com.example.ui.components.SectionCard
import com.example.ui.components.StatMetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.BlueSemantic
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NeutralGrey
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusLeave
import com.example.ui.theme.StatusLeaveBg
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusUnmarked
import com.example.ui.theme.StatusUnmarkedBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAttendanceScreen(viewModel: AdminViewModel) {
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val classesState by viewModel.classesState.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()

    val classes = (classesState as? UiState.Success)?.data.orEmpty()
    val allStudents = (studentsState as? UiState.Success)?.data.orEmpty()
    val allAttendance = (attendanceState as? UiState.Success)?.data.orEmpty()
    val isLoading = studentsState is UiState.Loading
    val loadError = (studentsState as? UiState.Error)?.message

    var subTab by remember { mutableIntStateOf(0) }
    var dateInput by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var monthInput by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM", Locale.US).format(Date()))
    }
    var selectedClassFilter by remember { mutableStateOf("All Classes") }
    var searchQuery by remember { mutableStateOf("") }
    var classDropdownExpanded by remember { mutableStateOf(false) }

    var selectedStudentForAnalytics by remember { mutableStateOf<Student?>(null) }

    val draftStatuses = remember { mutableStateMapOf<String, String>() }

    val filteredStudents = remember(allStudents, selectedClassFilter, searchQuery) {
        allStudents.filter { s ->
            val matchesClass = selectedClassFilter == "All Classes" ||
                s.className.equals(selectedClassFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                s.name.lowercase().contains(q) ||
                s.rollNumber.lowercase().contains(q)
            matchesClass && matchesQuery
        }
    }

    val studentIds = remember(filteredStudents) { filteredStudents.map { it.id }.toSet() }
    val filteredAttendance = remember(allAttendance, studentIds) {
        allAttendance.filter { it.studentId in studentIds }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // 1. Tab Row
            item {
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
                    Tab(
                        selected = subTab == 0,
                        onClick = { subTab = 0; selectedStudentForAnalytics = null },
                        text = { Text("Mark & Edit Daily") }
                    )
                    Tab(
                        selected = subTab == 1,
                        onClick = { subTab = 1; selectedStudentForAnalytics = null },
                        text = { Text("Class Analytics") }
                    )
                    Tab(
                        selected = subTab == 2,
                        onClick = { subTab = 2 },
                        text = { Text("Student Graphs") }
                    )
                }
            }

            if (subTab != 2) {
                // 2. Filters & Search Toolbar for Tabs 0 & 1
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (subTab == 0) {
                                OutlinedTextField(
                                    value = dateInput,
                                    onValueChange = {
                                        dateInput = it
                                        draftStatuses.clear()
                                    },
                                    label = { Text("Date (YYYY-MM-DD)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                OutlinedTextField(
                                    value = monthInput,
                                    onValueChange = { monthInput = it },
                                    label = { Text("Month (YYYY-MM)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            ExposedDropdownMenuBox(
                                expanded = classDropdownExpanded,
                                onExpandedChange = { classDropdownExpanded = !classDropdownExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedClassFilter,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Class") },
                                    shape = RoundedCornerShape(12.dp),
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = classDropdownExpanded,
                                    onDismissRequest = { classDropdownExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("All Classes") },
                                        onClick = {
                                            selectedClassFilter = "All Classes"
                                            classDropdownExpanded = false
                                        }
                                    )
                                    classes.forEach { cls ->
                                        val label = "${cls.name} ${cls.section}".trim()
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                selectedClassFilter = label
                                                classDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        BlueSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search student name or roll number..."
                        )
                    }
                }
            }

            if (isLoading) {
                item { LoadingCard("Loading students...") }
            } else if (loadError != null) {
                item { Box(Modifier.padding(16.dp)) { ErrorNoticeCard(loadError) } }
            } else if (subTab == 2) {
                // Tab 2: Individual Student Analytics
                val student = selectedStudentForAnalytics
                if (student == null) {
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Individual Student Attendance Analytics",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Select any student below to view their complete individual attendance graphs, monthly calendar, and performance statistics.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExposedDropdownMenuBox(
                                    expanded = classDropdownExpanded,
                                    onExpandedChange = { classDropdownExpanded = !classDropdownExpanded },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = selectedClassFilter,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Class Filter") },
                                        shape = RoundedCornerShape(12.dp),
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = classDropdownExpanded,
                                        onDismissRequest = { classDropdownExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("All Classes") },
                                            onClick = {
                                                selectedClassFilter = "All Classes"
                                                classDropdownExpanded = false
                                            }
                                        )
                                        classes.forEach { cls ->
                                            val label = "${cls.name} ${cls.section}".trim()
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = {
                                                    selectedClassFilter = label
                                                    classDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            BlueSearchBar(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                placeholder = "Search student by name or roll number..."
                            )
                        }
                    }

                    if (filteredStudents.isEmpty()) {
                        item {
                            Box(Modifier.padding(16.dp)) {
                                EmptyStateCard(
                                    title = "No Students Found",
                                    subtitle = "Try adjusting your search query or class filter."
                                )
                            }
                        }
                    } else {
                        items(filteredStudents, key = { it.id }) { stu ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                SectionCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            StudentAvatar(
                                                name = stu.name,
                                                photoBase64 = stu.photoBase64,
                                                photoUrl = stu.photoUrl,
                                                size = 42.dp
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(stu.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "Roll: ${stu.rollNumber} • ${stu.className}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        PrimaryBlueButton(
                                            text = "View Graphs",
                                            icon = Icons.Default.Visibility,
                                            onClick = { selectedStudentForAnalytics = stu },
                                            modifier = Modifier.testTag("view_student_graphs_${stu.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Display Selected Student's Individual Attendance Dashboard
                    val studentAttendance = allAttendance.filter { it.studentId == student.id }
                    val present = studentAttendance.count { it.status == "Present" }
                    val absent = studentAttendance.count { it.status == "Absent" }
                    val leave = studentAttendance.count { it.status == "Leave" }
                    val markedTotal = present + absent + leave
                    val pct = if (markedTotal > 0) (present * 100f) / markedTotal else 0f

                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlineBlueButton(
                                    text = "Back to List",
                                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                                    onClick = { selectedStudentForAnalytics = null },
                                    modifier = Modifier.testTag("back_to_student_list")
                                )
                                StatusPill(
                                    text = String.format(Locale.US, "%.1f%% Attendance", pct),
                                    containerColor = if (pct >= 75f) StatusPresentBg else StatusAbsentBg,
                                    contentColor = if (pct >= 75f) StatusPresent else StatusAbsent
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            SectionCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StudentAvatar(
                                        name = student.name,
                                        photoBase64 = student.photoBase64,
                                        photoUrl = student.photoUrl,
                                        size = 56.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(student.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Text(
                                            "Roll: ${student.rollNumber} • Class: ${student.className}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "Father: ${student.fatherName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatMetricCard("Present", "$present", "Days", Icons.Default.CheckCircle, StatusPresent, modifier = Modifier.weight(1f))
                                StatMetricCard("Absent", "$absent", "Days", Icons.Default.EventBusy, StatusAbsent, modifier = Modifier.weight(1f))
                                StatMetricCard("Leave", "$leave", "Days", Icons.Default.EventAvailable, StatusLeave, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        Box(modifier = Modifier.padding(16.dp)) {
                            AttendanceOverviewChartCard(
                                records = studentAttendance,
                                title = "${student.name} — Attendance Overview"
                            )
                        }
                    }

                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            MonthlyAttendanceCalendarCard(
                                records = studentAttendance,
                                title = "${student.name} — Monthly Calendar"
                            )
                        }
                    }

                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Attendance History (${studentAttendance.size} records)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    if (studentAttendance.isEmpty()) {
                        item {
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                EmptyStateCard(
                                    title = "No Attendance Records",
                                    subtitle = "No attendance entries found for this student in database."
                                )
                            }
                        }
                    } else {
                        items(studentAttendance.sortedByDescending { it.date }, key = { it.id }) { rec ->
                            val (bg, fg) = when (rec.status) {
                                "Present" -> StatusPresentBg to StatusPresent
                                "Absent" -> StatusAbsentBg to StatusAbsent
                                else -> StatusLeaveBg to StatusLeave
                            }
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                SectionCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rec.date, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = rec.className + if (rec.remarks.isNotBlank()) " • ${rec.remarks}" else "",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        StatusPill(text = rec.status, containerColor = bg, contentColor = fg)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (filteredStudents.isEmpty()) {
                item {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            title = "No Matching Students",
                            subtitle = "Adjust class or search filter, or add students first."
                        )
                    }
                }
            } else if (subTab == 0) {
                // Tab 0: Mark & Edit Daily
                val presentCount = filteredStudents.count { stu ->
                    val existing = allAttendance.find { it.date == dateInput && it.studentId == stu.id }
                    (draftStatuses[stu.id] ?: existing?.status ?: "Present") == "Present"
                }
                val absentCount = filteredStudents.count { stu ->
                    val existing = allAttendance.find { it.date == dateInput && it.studentId == stu.id }
                    (draftStatuses[stu.id] ?: existing?.status) == "Absent"
                }
                val leaveCount = filteredStudents.count { stu ->
                    val existing = allAttendance.find { it.date == dateInput && it.studentId == stu.id }
                    (draftStatuses[stu.id] ?: existing?.status) == "Leave"
                }
                val unmarkedCount = filteredStudents.size - (presentCount + absentCount + leaveCount)

                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill("P: $presentCount", StatusPresentBg, StatusPresent)
                            StatusPill("A: $absentCount", StatusAbsentBg, StatusAbsent)
                            StatusPill("L: $leaveCount", StatusLeaveBg, StatusLeave)
                            StatusPill("Unmarked: $unmarkedCount", StatusUnmarkedBg, StatusUnmarked)
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlineBlueButton(
                                text = "All Present",
                                icon = Icons.Default.DoneAll,
                                onClick = {
                                    filteredStudents.forEach { draftStatuses[it.id] = "Present" }
                                },
                                modifier = Modifier.weight(1f).testTag("mark_all_present_button")
                            )
                            PrimaryBlueButton(
                                text = "Save Attendance",
                                icon = Icons.Default.Save,
                                onClick = {
                                    val batch = filteredStudents.mapNotNull { student ->
                                        val existing = allAttendance.find {
                                            it.date == dateInput && it.studentId == student.id
                                        }
                                        val status = draftStatuses[student.id] ?: existing?.status ?: "Present"
                                        AttendanceRecord(
                                            id = existing?.id ?: "${dateInput}_${student.id}",
                                            studentId = student.id,
                                            studentUid = student.studentUid,
                                            studentName = student.name,
                                            rollNumber = student.rollNumber,
                                            classId = student.classId,
                                            className = student.className,
                                            date = dateInput,
                                            month = dateInput.take(7),
                                            status = status,
                                            createdAt = existing?.createdAt
                                        )
                                    }
                                    viewModel.saveAttendanceBatch(batch)
                                },
                                modifier = Modifier.weight(1.1f).testTag("save_attendance_button")
                            )
                        }
                    }
                }

                items(filteredStudents, key = { it.id }) { student ->
                    val existing = allAttendance.find {
                        it.date == dateInput && it.studentId == student.id
                    }
                    val currentStatus = draftStatuses[student.id] ?: existing?.status
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    StudentAvatar(
                                        name = student.name,
                                        photoBase64 = student.photoBase64,
                                        photoUrl = student.photoUrl,
                                        size = 42.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Roll: ${student.rollNumber} • ${student.className}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (existing != null) {
                                    val (bg, fg) = when (currentStatus) {
                                        "Absent" -> StatusAbsentBg to StatusAbsent
                                        "Leave" -> StatusLeaveBg to StatusLeave
                                        else -> StatusPresentBg to StatusPresent
                                    }
                                    StatusPill(
                                        text = "Saved",
                                        containerColor = bg,
                                        contentColor = fg
                                    )
                                } else if (currentStatus == null) {
                                    StatusPill(
                                        text = "Unmarked",
                                        containerColor = StatusUnmarkedBg,
                                        contentColor = StatusUnmarked
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AttendanceStatusButton(
                                    label = "Present",
                                    icon = Icons.Default.CheckCircle,
                                    selected = currentStatus == "Present",
                                    selectedColor = SuccessGreen,
                                    onClick = { draftStatuses[student.id] = "Present" },
                                    modifier = Modifier.weight(1f).testTag("att_present_${student.id}")
                                )
                                AttendanceStatusButton(
                                    label = "Absent",
                                    icon = Icons.Default.Cancel,
                                    selected = currentStatus == "Absent",
                                    selectedColor = DangerRed,
                                    onClick = { draftStatuses[student.id] = "Absent" },
                                    modifier = Modifier.weight(1f).testTag("att_absent_${student.id}")
                                )
                                AttendanceStatusButton(
                                    label = "Leave",
                                    icon = Icons.Default.EventBusy,
                                    selected = currentStatus == "Leave",
                                    selectedColor = NeutralGrey,
                                    onClick = { draftStatuses[student.id] = "Leave" },
                                    modifier = Modifier.weight(1f).testTag("att_leave_${student.id}")
                                )
                            }
                        }
                    }
                }
            } else {
                // Tab 1: Class Calendar & Analytics
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AttendanceOverviewChartCard(
                            records = filteredAttendance,
                            title = "Filtered Class Attendance Overview"
                        )
                        MonthlyAttendanceCalendarCard(
                            records = filteredAttendance,
                            title = "Monthly Class Calendar Grid"
                        )
                        Text(
                            text = "Student Monthly Breakdown ($monthInput)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                items(filteredStudents, key = { it.id }) { student ->
                    val monthRecords = allAttendance.filter {
                        it.studentId == student.id && it.month == monthInput
                    }
                    val present = monthRecords.count { it.status == "Present" }
                    val absent = monthRecords.count { it.status == "Absent" }
                    val leave = monthRecords.count { it.status == "Leave" }
                    val pct = if (monthRecords.isNotEmpty()) (present * 100) / monthRecords.size else 0
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(student.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Roll: ${student.rollNumber} • ${student.className}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (monthRecords.isNotEmpty()) "$pct%" else "—",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        monthRecords.isEmpty() -> StatusUnmarked
                                        pct >= 75 -> StatusPresent
                                        else -> StatusAbsent
                                    }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill("P: $present", StatusPresentBg, StatusPresent)
                                StatusPill("A: $absent", StatusAbsentBg, StatusAbsent)
                                StatusPill("L: $leave", StatusLeaveBg, StatusLeave)
                                if (monthRecords.isEmpty()) {
                                    StatusPill("Unmarked", StatusUnmarkedBg, StatusUnmarked)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceStatusButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedColor else BlueSemantic.border
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) selectedColor else MaterialTheme.colorScheme.surface,
            contentColor = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
