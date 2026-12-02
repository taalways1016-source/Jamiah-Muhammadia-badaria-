package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Announcement
import com.example.data.model.AttendanceRecord
import com.example.data.model.ExamResult
import com.example.data.model.FeeRecord
import com.example.data.model.InstituteSettings
import com.example.data.model.Student
import com.example.data.remote.extractFirestoreMessage
import com.example.data.repository.InstituteRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class StudentPortalViewModel(
    private val repository: InstituteRepository,
    private val studentUid: String,
) : ViewModel() {

    private fun <T> Flow<T>.toStudentState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(extractFirestoreMessage(rootError, "Failed to load $label")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val studentProfile: StateFlow<UiState<Student?>> =
        repository.observeMyStudentProfile(studentUid).toStudentState("profile")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeStudentAttendance(studentUid).toStudentState("attendance")

    val feesState: StateFlow<UiState<List<FeeRecord>>> =
        repository.observeStudentFees(studentUid).toStudentState("fees")

    val resultsState: StateFlow<UiState<List<ExamResult>>> =
        repository.observeStudentPublishedResults(studentUid).toStudentState("results")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements().toStudentState("announcements")

    val portalSettingsState: StateFlow<UiState<InstituteSettings>> =
        repository.observePortalSettings().toStudentState("settings")

    private companion object {
        const val TAG = "StudentVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
