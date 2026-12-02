package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class AppUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "student",
    val studentId: String = "",
    val rollNumber: String = "",
    val username: String = "",
    @field:PropertyName("isActive") @get:PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class Student(
    @DocumentId val id: String = "",
    val studentUid: String = "",
    val linkedEmail: String = "",
    val name: String = "",
    val fatherName: String = "",
    val rollNumber: String = "",
    val username: String = "",
    val classId: String = "",
    val className: String = "",
    val level: String = "",
    val district: String = "",
    val dateOfBirth: String = "",
    val admissionDate: String = "",
    val contactNumber: String = "",
    val address: String = "",
    val photoBase64: String = "",
    val photoUrl: String = "",
    val claimTokenHash: String = "",
    @field:PropertyName("isActive") @get:PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class AccountClaim(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val username: String = "",
    val rollNumber: String = "",
    val accessCode: String = "",
    val claimTokenHash: String = "",
    val linkedEmail: String = "",
    val studentUid: String = "",
    @field:PropertyName("isActive") @get:PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class ClaimToken(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentUid: String = "",
    @field:PropertyName("isActive") @get:PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class Teacher(
    @DocumentId val id: String = "",
    val name: String = "",
    val qualification: String = "",
    val subjectSpecialty: String = "",
    val phone: String = "",
    val email: String = "",
    val assignedClasses: List<String> = emptyList(),
    @field:PropertyName("isActive") @get:PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class InstituteClass(
    @DocumentId val id: String = "",
    val name: String = "",
    val urduName: String = "",
    val level: String = "",
    val section: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val roomNumber: String = "",
    val academicYear: String = "2026-2027",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class Subject(
    @DocumentId val id: String = "",
    val name: String = "",
    val urduName: String = "",
    val code: String = "",
    val classId: String = "",
    val className: String = "",
    val totalMarks: Double = 100.0,
    val passingMarks: Double = 40.0,
    val displayOrder: Int = 0,
    val teacherName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class ExamSession(
    @DocumentId val id: String = "",
    val name: String = "",
    val urduTitle: String = "",
    val academicYear: String = "2026-2027",
    val rollPrefix: String = "JMB",
    val startingRollNumber: Int = 1001,
    @field:PropertyName("isActive") @get:PropertyName("isActive")
    val isActive: Boolean = true,
    @field:PropertyName("isPublished") @get:PropertyName("isPublished")
    val isPublished: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class RollNumberRecord(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val rollNumber: String = "",
    val normalizedRoll: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val className: String = "",
    @field:PropertyName("isActive") @get:PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val rollNumber: String = "",
    val classId: String = "",
    val className: String = "",
    val date: String = "",
    val month: String = "",
    val status: String = "Present", // Present | Absent | Leave
    val remarks: String = "",
    val markedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class FeeRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val rollNumber: String = "",
    val className: String = "",
    val title: String = "",
    val feeType: String = "Tuition",
    val month: String = "",
    val year: String = "",
    val dueDate: String = "",
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val pendingAmount: Double = 0.0,
    val status: String = "Unpaid", // Paid | Partial | Unpaid
    val paymentDate: String = "",
    val receiptNumber: String = "",
    val paymentMethod: String = "",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class ExamSubjectConfig(
    val subjectId: String = "",
    val name: String = "",
    val urduName: String = "",
    val totalMarks: Double = 100.0,
    val passingMarks: Double = 40.0,
    val displayOrder: Int = 0,
)

@IgnoreExtraProperties
data class Examination(
    @DocumentId val id: String = "",
    val name: String = "",
    val sessionId: String = "",
    val sessionName: String = "",
    val term: String = "",
    val academicYear: String = "2026-2027",
    val classId: String = "",
    val className: String = "",
    val examDate: String = "",
    @field:PropertyName("isPublished") @get:PropertyName("isPublished")
    val isPublished: Boolean = false,
    val subjects: List<ExamSubjectConfig> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class SubjectMark(
    val subjectId: String = "",
    val subjectName: String = "",
    val urduName: String = "",
    val obtainedMarks: Double = 0.0,
    val totalMarks: Double = 100.0,
    val passingMarks: Double = 40.0,
    val percentage: Double = 0.0,
    @field:PropertyName("isEntered") @get:PropertyName("isEntered")
    val isEntered: Boolean = true,
)

@IgnoreExtraProperties
data class SubjectMarkEntry(
    val subjectId: String = "",
    val subjectName: String = "",
    val urduName: String = "",
    val obtainedMarks: Double? = null,
    val maxMarks: Double = 100.0,
    val passingMarks: Double = 40.0,
    @field:PropertyName("isEntered") @get:PropertyName("isEntered")
    val isEntered: Boolean = false,
)

@IgnoreExtraProperties
data class StudentMarksSheet(
    @DocumentId val id: String = "",
    val examId: String = "",
    val sessionId: String = "",
    val studentId: String = "",
    val rollNumber: String = "",
    val classId: String = "",
    val entries: List<SubjectMarkEntry> = emptyList(),
    val missingSubjectsCount: Int = 0,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class ExamResult(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examName: String = "",
    val sessionId: String = "",
    val sessionName: String = "",
    val academicYear: String = "",
    val studentId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val fatherName: String = "",
    val rollNumber: String = "",
    val classId: String = "",
    val className: String = "",
    val district: String = "",
    val subjectMarks: List<SubjectMark> = emptyList(),
    val totalMarks: Double = 0.0,
    val obtainedMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val grade: String = "F",
    val urduDivision: String = "فیل",
    val passFailStatus: String = "Fail", // Pass | Fail | Incomplete
    val resultState: String = "Finalized", // Finalized | Incomplete
    val missingSubjectsCount: Int = 0,
    val cardStatus: String = "Pending", // Pending | Generated
    val cardId: String = "",
    @field:PropertyName("isPublished") @get:PropertyName("isPublished")
    val isPublished: Boolean = false,
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class GeneratedResultCard(
    @DocumentId val id: String = "",
    val resultId: String = "",
    val examId: String = "",
    val examName: String = "",
    val sessionId: String = "",
    val sessionName: String = "",
    val academicYear: String = "",
    val studentId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val fatherName: String = "",
    val rollNumber: String = "",
    val classId: String = "",
    val className: String = "",
    val district: String = "",
    val subjectMarks: List<SubjectMark> = emptyList(),
    val totalMarks: Double = 0.0,
    val obtainedMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val grade: String = "F",
    val urduDivision: String = "اول",
    val passFailStatus: String = "Pass",
    val templateId: String = "jamiah_urdu_v1",
    @field:PropertyName("isPublished") @get:PropertyName("isPublished")
    val isPublished: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class PublicExam(
    @DocumentId val id: String = "",
    val examName: String = "",
    val academicYear: String = "",
    val className: String = "",
    @field:PropertyName("isPublished") @get:PropertyName("isPublished")
    val isPublished: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class PublicResult(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examName: String = "",
    val sessionId: String = "",
    val sessionName: String = "",
    val academicYear: String = "",
    val studentName: String = "",
    val fatherName: String = "",
    val rollNumber: String = "",
    val className: String = "",
    val district: String = "",
    val subjectMarks: List<SubjectMark> = emptyList(),
    val totalMarks: Double = 0.0,
    val obtainedMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val grade: String = "F",
    val urduDivision: String = "",
    val passFailStatus: String = "Fail",
    val cardId: String = "",
    @field:PropertyName("isPublished") @get:PropertyName("isPublished")
    val isPublished: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class InstituteSettings(
    @DocumentId val id: String = "",
    val instituteName: String = "Jamiah Muhammadia Badaria",
    val tagline: String = "Center for Islamic & Modern Academic Excellence",
    val address: String = "",
    val phone: String = "",
    val email: String = "",
    val academicYear: String = "2026-2027",
    @field:PropertyName("isResultPortalOpen") @get:PropertyName("isResultPortalOpen")
    val isResultPortalOpen: Boolean = true,
    val portalClosedMessage: String = "The Online Result Portal is currently closed by the administration.",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class GradingBand(
    val grade: String = "A+",
    val minPercentage: Double = 85.0,
    val urduDivision: String = "ممتاز",
)

@IgnoreExtraProperties
data class GradingConfig(
    @DocumentId val id: String = "grading",
    val requireAllSubjectsPassed: Boolean = true,
    val passStatusUrdu: String = "پاس",
    val failStatusUrdu: String = "فیل",
    val bands: List<GradingBand> = defaultBands(),
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        fun defaultBands(): List<GradingBand> = listOf(
            GradingBand(grade = "A+", minPercentage = 85.0, urduDivision = "ممتاز"),
            GradingBand(grade = "A", minPercentage = 70.0, urduDivision = "اول"),
            GradingBand(grade = "B", minPercentage = 55.0, urduDivision = "دوم"),
            GradingBand(grade = "C", minPercentage = 40.0, urduDivision = "سوم"),
            GradingBand(grade = "F", minPercentage = 0.0, urduDivision = "فیل"),
        )
    }
}

@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val audience: String = "All",
    val priority: String = "Normal",
    val postedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class ActivityLog(
    @DocumentId val id: String = "",
    val action: String = "",
    val category: String = "",
    val description: String = "",
    val actorEmail: String = "",
    val actorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class ResultAuditEntry(
    @DocumentId val id: String = "",
    val resultId: String = "",
    val examId: String = "",
    val studentId: String = "",
    val rollNumber: String = "",
    val action: String = "",
    val summary: String = "",
    val previousState: String = "",
    val newState: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

object ResultCalculator {
    fun computeGrade(percentage: Double): String = when {
        percentage >= 85.0 -> "A+"
        percentage >= 70.0 -> "A"
        percentage >= 55.0 -> "B"
        percentage >= 40.0 -> "C"
        else -> "F"
    }

    fun normalizeIdPart(raw: String): String =
        raw.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "_")

    fun publicResultKey(examId: String, rollNumber: String): String =
        "${examId.trim()}_${normalizeIdPart(rollNumber)}"

    fun publicRollKey(rollNumber: String): String =
        normalizeIdPart(rollNumber)

    fun sessionRollKey(sessionId: String, rollNumber: String): String =
        "${normalizeIdPart(sessionId)}__${normalizeIdPart(rollNumber)}"
}

