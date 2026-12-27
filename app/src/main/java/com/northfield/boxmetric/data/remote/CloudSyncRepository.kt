package com.northfield.boxmetric.data.remote

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.boxmetric.BuildConfig
import com.northfield.boxmetric.domain.model.BoxPresetRecord
import com.northfield.boxmetric.domain.model.CarrierDivisorProfile
import com.northfield.boxmetric.domain.model.ParcelMeasurementRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val userUid: String? = null,
    val userEmail: String? = null,
    val statusMessage: String = "Local-only mode",
)

class CloudSyncRepository(
    context: Context,
) {
    private val appContext = context.applicationContext

    private fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun currentAccountState(): CloudAccountState {
        val ready = isFirebaseReady()
        if (!ready) {
            return CloudAccountState(
                isFirebaseConfigured = false,
                statusMessage = "Offline / Local Preview (Firebase config unbundled)",
            )
        }
        val user = getTenantAuth()?.currentUser
        return CloudAccountState(
            isFirebaseConfigured = true,
            userUid = user?.uid,
            userEmail = user?.email,
            statusMessage = if (user != null) {
                "Signed in (${user.email ?: user.uid})"
            } else {
                "Optional Google Sync ready"
            },
        )
    }

    suspend fun signInWithGoogle(
        activityContext: Context,
        webClientId: String,
    ): Result<CloudAccountState> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Firebase is not configured in this build"))

        runCatching {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activityContext, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            currentAccountState()
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
    }

    suspend fun syncRecordsToCloud(
        measurements: List<ParcelMeasurementRecord>,
        presets: List<BoxPresetRecord>,
        customDivisors: List<CarrierDivisorProfile>,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
        val db = getNamedFirestore()
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid == null) {
            return@withContext Result.failure(IllegalStateException("Sign in to sync measurements across devices"))
        }

        runCatching {
            val batch = db.batch()
            var ops = 0

            measurements.take(100).forEach { m ->
                val ref = db.collection("users").document(uid)
                    .collection("records").document("parcel_measurements")
                    .collection("items").document(m.id)
                batch.set(
                    ref,
                    mapOf(
                        "label" to m.label,
                        "lengthMm" to m.lengthMm,
                        "widthMm" to m.widthMm,
                        "heightMm" to m.heightMm,
                        "actualWeightGrams" to m.actualWeightGrams,
                        "bestCarrierName" to m.bestCarrierName,
                        "billableWeightLb" to m.billableWeightLb,
                        "estimatedSavingsUsd" to m.estimatedSavingsUsd,
                        "calibrationSource" to m.calibrationSource,
                        "createdAtEpochMs" to m.createdAtEpochMs,
                    ),
                )
                ops++
            }

            presets.take(100).forEach { p ->
                val ref = db.collection("users").document(uid)
                    .collection("records").document("box_presets")
                    .collection("items").document(p.id)
                batch.set(
                    ref,
                    mapOf(
                        "skuCode" to p.skuCode,
                        "name" to p.name,
                        "lengthMm" to p.lengthMm,
                        "widthMm" to p.widthMm,
                        "heightMm" to p.heightMm,
                        "tareWeightGrams" to p.tareWeightGrams,
                        "unitCostUsd" to p.unitCostUsd,
                    ),
                )
                ops++
            }

            customDivisors.take(50).forEach { c ->
                val ref = db.collection("users").document(uid)
                    .collection("records").document("carrier_divisors")
                    .collection("items").document(c.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to c.name,
                        "divisorImperial" to c.divisorImperial,
                        "divisorMetric" to c.divisorMetric,
                        "maxLengthPlusGirthIn" to c.maxLengthPlusGirthIn,
                        "oversizeThresholdIn" to c.oversizeThresholdIn,
                        "baseRatePerLbUsd" to c.baseRatePerLbUsd,
                        "oversizeSurchargeUsd" to c.oversizeSurchargeUsd,
                    ),
                )
                ops++
            }

            if (ops > 0) {
                batch.commit().await()
            }
            ops
        }
    }
}
