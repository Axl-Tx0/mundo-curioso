package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccountDoc(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "student",
    val status: String = "ACTIVA",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminEntryDoc(
    val adminUid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "admin",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChildProfileSyncDoc(
    val userId: String = "",
    val childName: String = "Esperanza",
    val avatarKey: String = "buho_estrella",
    val linkedMomUid: String? = null,
    val totalStars: Long = 0L,
    val storiesCompletedCount: Long = 0L,
    val writingEntriesCount: Long = 0L,
    val badgesUnlockedCount: Long = 0L,
    val totalMinutesLearned: Long = 0L,
    val todayChallengesCompleted: Long = 0L,
    val reinforcementTopics: List<String> = emptyList(),
    val subjectBreakdown: String = "",
    val lastExamSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SyncedMomActivityDoc(
    @DocumentId val id: String = "",
    val childUid: String = "",
    val momUid: String = "",
    val title: String = "",
    val subjectId: String = "matematicas",
    val topic: String = "",
    val difficulty: Long = 1L,
    val instructions: String = "",
    val suggestedDate: String = "",
    val questionsJson: String = "[]",
    val childAnswersJson: String = "{}",
    val momReviewJson: String = "[]",
    val status: String = "PENDIENTE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyInviteDoc(
    @DocumentId val id: String = "",
    val momUid: String = "",
    val momDisplayName: String = "",
    val status: String = "ACTIVO",
    val childUid: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ManagedAccountDoc(
    @DocumentId val id: String = "",
    val identifier: String = "",
    val identifierType: String = "EMAIL",
    val displayName: String = "",
    val role: String = "student",
    val status: String = "INVITACION_PENDIENTE",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLogDoc(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val target: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminProvisionedCredentialDoc(
    val username: String = "",
    val displayName: String = "",
    val role: String = "student",
    val status: String = "ACTIVA",
    val saltHex: String = "",
    val passwordHashHex: String = "",
    val selfChangeSaltHex: String = "",
    val selfChangeVerifierHex: String = "",
    val adminCapabilitySaltHex: String = "",
    val capabilityVerifierHex: String = "",
    val mustChangePassword: Boolean = true,
    val providedByEmail: String = "axeldelvalle737@gmail.com",
    val createdByUid: String = "",
    val createdByUsername: String = "",
    val lastTxId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoginLookupDoc(
    val username: String = "",
    val displayName: String = "",
    val role: String = "student",
    val status: String = "ACTIVA",
    val saltHex: String = "",
    val passwordHashHex: String = "",
    val selfChangeSaltHex: String = "",
    val adminCapabilitySaltHex: String = "",
    val mustChangePassword: Boolean = true,
    val providedByEmail: String = "axeldelvalle737@gmail.com",
    val createdByUsername: String = "",
    val lastTxId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ChildProfileSyncPayload(
    val childName: String,
    val avatarKey: String,
    val totalStars: Long,
    val storiesCompletedCount: Long,
    val writingEntriesCount: Long,
    val badgesUnlockedCount: Long,
    val totalMinutesLearned: Long,
    val todayChallengesCompleted: Long,
    val reinforcementTopics: List<String>,
    val subjectBreakdown: String,
    val lastExamSummary: String
)

@Keep
@IgnoreExtraProperties
data class ApprovedTutorDoc(
    @DocumentId val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val status: String = "ACTIVA",
    val grantedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentActivityReportDoc(
    @DocumentId val id: String = "",
    val reportKey: String = "",
    val ownerUid: String = "",
    val accountUsername: String = "",
    val accountRole: String = "student",
    val studentProfileId: String = "esperanza",
    val childName: String = "Esperanza",
    val avatarKey: String = "buho_estrella",
    val linkedMomUid: String = "",
    val totalStars: Long = 0L,
    val storiesCompletedCount: Long = 0L,
    val writingEntriesCount: Long = 0L,
    val badgesUnlockedCount: Long = 0L,
    val totalMinutesLearned: Long = 0L,
    val todayChallengesCompleted: Long = 0L,
    val attemptsTotalCount: Long = 0L,
    val attemptsCorrectCount: Long = 0L,
    val lastActivitySummary: String = "",
    val subjectBreakdown: String = "",
    val lastExamSummary: String = "",
    val reinforcementTopics: List<String> = emptyList(),
    val recentActivities: List<String> = emptyList(),
    val syncedAtLabel: String = "",
    val lastTxId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class StudentActivityReportPayload(
    val studentProfileId: String,
    val childName: String,
    val avatarKey: String,
    val linkedMomUid: String,
    val totalStars: Long,
    val storiesCompletedCount: Long,
    val writingEntriesCount: Long,
    val badgesUnlockedCount: Long,
    val totalMinutesLearned: Long,
    val todayChallengesCompleted: Long,
    val attemptsTotalCount: Long,
    val attemptsCorrectCount: Long,
    val lastActivitySummary: String,
    val subjectBreakdown: String,
    val lastExamSummary: String,
    val reinforcementTopics: List<String>,
    val recentActivities: List<String>,
    val syncedAtLabel: String
)

@Keep
@IgnoreExtraProperties
data class AppUpdateConfigDoc(
    val configId: String = "updates",
    val githubRepo: String = "",
    val latestVersionCode: Long = 0L,
    val latestVersionName: String = "",
    val downloadUrl: String = "",
    val releaseNotes: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppUpdateConfigDoc(
    val configId: String = "updates",
    val githubRepo: String = "",
    val latestVersionCode: Long = 0L,
    val latestVersionName: String = "",
    val downloadUrl: String = "",
    val releaseNotes: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

