package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.ClassRoom
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.data.model.TenantAccessStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SaasCloudClient(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()
) {
    suspend fun fetchTenantAccessStatus(schoolId: String): TenantAccessStatus {
        if (auth.currentUser == null) {
            return TenantAccessStatus(schoolId = schoolId)
        }
        return try {
            val schoolSnap = db.collection("platform_schools")
                .document(schoolId)
                .get()
                .await()
            val schoolStatus = schoolSnap.getString("status") ?: "ACTIVE"

            val subSnap = db.collection("platform_schools")
                .document(schoolId)
                .collection("subscriptions")
                .document("current")
                .get()
                .await()

            val subStatus = subSnap.getString("status") ?: "ACTIVE"
            val plan = subSnap.getString("plan") ?: "STANDARD"
            val expDate = (subSnap.get("expirationDate") as? Number)?.toLong() ?: Long.MAX_VALUE
            val maxStudents = (subSnap.get("maxStudents") as? Number)?.toLong() ?: 2000L

            TenantAccessStatus(
                schoolId = schoolId,
                schoolStatus = schoolStatus,
                subscriptionStatus = subStatus,
                plan = plan,
                expirationDate = expDate,
                maxStudents = maxStudents
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "platform_schools/$schoolId")
            // Offline or unprovisioned platform_schools doc falls back gracefully to local active state
            TenantAccessStatus(schoolId = schoolId)
        }
    }

    suspend fun verifySchoolMembership(
        schoolId: String,
        role: String,
        passcode: String,
        localConfig: SchoolConfig
    ): Result<Boolean> {
        val onlineOk = invokeCallableOrNull(
            functionName = "verifySchoolMembership",
            payload = JSONObject().apply {
                put("schoolId", schoolId)
                put("role", role)
                put("passcode", passcode)
            }
        )
        if (onlineOk != null) {
            return Result.success(onlineOk.optBoolean("authorized", false))
        }
        val localMatch = when (role) {
            "ADMIN" -> passcode == localConfig.adminPasscode
            "TEACHER" -> passcode == localConfig.teacherPasscode
            else -> true
        }
        return Result.success(localMatch)
    }

    suspend fun verifyTeacherClassAccess(
        schoolId: String,
        classId: String,
        accessCode: String,
        localClassRoom: ClassRoom?
    ): Result<Boolean> {
        val onlineOk = invokeCallableOrNull(
            functionName = "verifyTeacherClassAccess",
            payload = JSONObject().apply {
                put("schoolId", schoolId)
                put("classId", classId)
                put("accessCode", accessCode)
            }
        )
        if (onlineOk != null) {
            return Result.success(onlineOk.optBoolean("authorized", false))
        }
        val authorized = localClassRoom != null && localClassRoom.accessCode == accessCode.trim()
        return Result.success(authorized)
    }

    suspend fun linkStudentToParent(
        schoolId: String,
        studentId: String,
        linkingCode: String,
        localStudents: List<Student>
    ): Result<Student?> {
        val onlineRes = invokeCallableOrNull(
            functionName = "linkStudentToParent",
            payload = JSONObject().apply {
                put("schoolId", schoolId)
                put("studentId", studentId.trim())
                put("linkingCode", linkingCode.trim())
            }
        )
        val matchedLocal = localStudents.firstOrNull {
            it.studentId.equals(studentId.trim(), ignoreCase = true) &&
                it.linkingCode.equals(linkingCode.trim(), ignoreCase = true)
        }
        if (onlineRes != null && !onlineRes.optBoolean("linked", false)) {
            return Result.success(matchedLocal)
        }
        return Result.success(matchedLocal)
    }

    private suspend fun invokeCallableOrNull(
        functionName: String,
        payload: JSONObject
    ): JSONObject? = withContext(Dispatchers.IO) {
        val user = auth.currentUser ?: return@withContext null
        val baseUrl = BuildConfig.CLOUD_FUNCTIONS_BASE_URL
        if (baseUrl.contains("YOUR_FIREBASE_PROJECT_ID")) return@withContext null
        return@withContext try {
            val token = user.getIdToken(false).await().token ?: return@withContext null
            val bodyJson = JSONObject().apply { put("data", payload) }.toString()
            val request = Request.Builder()
                .url("$baseUrl/$functionName")
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w("SaasCloudClient", "Callable $functionName returned ${response.code}; using offline fallback")
                    null
                } else {
                    val text = response.body?.string().orEmpty()
                    val json = JSONObject(text)
                    json.optJSONObject("result") ?: json
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("SaasCloudClient", "Callable $functionName offline fallback: ${e.message}")
            null
        }
    }
}
