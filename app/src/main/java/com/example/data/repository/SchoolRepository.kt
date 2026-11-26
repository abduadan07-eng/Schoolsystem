package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.LocalRecordDao
import com.example.data.local.LocalRecordEntity
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClassRoom
import com.example.data.model.CollectionNames
import com.example.data.model.DailyAttendance
import com.example.data.model.ExamFolder
import com.example.data.model.ExamResult
import com.example.data.model.ExamStatus
import com.example.data.model.Examination
import com.example.data.model.Fee
import com.example.data.model.FeePayment
import com.example.data.model.Homework
import com.example.data.model.ParentProfile
import com.example.data.model.PaymentStatus
import com.example.data.model.SchoolConfig
import com.example.data.model.SchoolNotification
import com.example.data.model.Student
import com.example.data.model.StudentRemark
import com.example.data.model.SyncState
import com.example.data.model.Teacher
import com.example.data.model.Timetable
import com.example.data.model.UserProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.data.serialization.SchoolJsonCodec
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.random.Random

class SchoolRepository(
    context: Context,
    private val dao: LocalRecordDao,
    private val codec: SchoolJsonCodec,
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    val schoolId: String = BuildConfig.SCHOOL_ID
) {
    private val appContext = context.applicationContext
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()

    private val _isOnline = MutableStateFlow(checkCurrentOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val listeners = mutableListOf<ListenerRegistration>()
    private var activeSyncUid: String? = null

    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
            repoScope.launch { pushPendingChanges() }
        }

        override fun onLost(network: Network) {
            _isOnline.value = checkCurrentOnline()
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val prev = _isOnline.value
            _isOnline.value = hasInternet
            if (!prev && hasInternet) {
                repoScope.launch { pushPendingChanges() }
            }
        }
    }

    init {
        try {
            connectivityManager?.registerDefaultNetworkCallback(networkCallback)
        } catch (e: Exception) {
            Log.w("SchoolRepository", "NetworkCallback unavailable: ${e.message}")
        }
        repoScope.launch {
            ensureDefaultConfigExists()
        }
    }

    private fun checkCurrentOnline(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun ensureDefaultConfigExists() {
        val existing = dao.getRecordOnce(schoolId, CollectionNames.CONFIG, "main")
        if (existing == null) {
            val defaultCfg = SchoolConfig(
                id = "main",
                schoolId = schoolId,
                name = BuildConfig.SCHOOL_DISPLAY_NAME,
                motto = BuildConfig.DEFAULT_MOTTO,
                academicYear = BuildConfig.DEFAULT_ACADEMIC_YEAR,
                adminUid = auth.currentUser?.uid.orEmpty(),
                createdAt = null,
                updatedAt = null
            )
            dao.upsertRecord(
                LocalRecordEntity(
                    collectionName = CollectionNames.CONFIG,
                    docId = "main",
                    schoolId = schoolId,
                    jsonPayload = codec.toJson(defaultCfg),
                    syncState = SyncState.SYNCED.name,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Reactive Observers ---

    fun observePendingCount(): Flow<Int> = dao.observePendingCount(schoolId)

    fun observeConfig(): Flow<SchoolConfig> =
        dao.observeCollection(schoolId, CollectionNames.CONFIG).map { rows ->
            rows.firstNotNullOfOrNull { codec.fromJson<SchoolConfig>(it.jsonPayload)?.copy(id = it.docId) }
                ?: SchoolConfig(schoolId = schoolId)
        }

    fun observeTeachers(): Flow<List<Teacher>> = observeTypedList(CollectionNames.TEACHERS) { row ->
        codec.fromJson<Teacher>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeClasses(): Flow<List<ClassRoom>> = observeTypedList(CollectionNames.CLASSES) { row ->
        codec.fromJson<ClassRoom>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeStudents(): Flow<List<Student>> = observeTypedList(CollectionNames.STUDENTS) { row ->
        codec.fromJson<Student>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeParents(): Flow<List<ParentProfile>> = observeTypedList(CollectionNames.PARENTS) { row ->
        codec.fromJson<ParentProfile>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeAttendance(): Flow<List<DailyAttendance>> = observeTypedList(CollectionNames.ATTENDANCE) { row ->
        codec.fromJson<DailyAttendance>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeExamFolders(): Flow<List<ExamFolder>> = observeTypedList(CollectionNames.EXAM_FOLDERS) { row ->
        codec.fromJson<ExamFolder>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeExaminations(): Flow<List<Examination>> = observeTypedList(CollectionNames.EXAMINATIONS) { row ->
        codec.fromJson<Examination>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeExamResults(): Flow<List<ExamResult>> = observeTypedList(CollectionNames.EXAM_RESULTS) { row ->
        codec.fromJson<ExamResult>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeFees(): Flow<List<Fee>> = observeTypedList(CollectionNames.FEES) { row ->
        codec.fromJson<Fee>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeFeePayments(): Flow<List<FeePayment>> = observeTypedList(CollectionNames.FEE_PAYMENTS) { row ->
        codec.fromJson<FeePayment>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeTimetables(): Flow<List<Timetable>> = observeTypedList(CollectionNames.TIMETABLES) { row ->
        codec.fromJson<Timetable>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeHomework(): Flow<List<Homework>> = observeTypedList(CollectionNames.HOMEWORK) { row ->
        codec.fromJson<Homework>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeRemarks(): Flow<List<StudentRemark>> = observeTypedList(CollectionNames.REMARKS) { row ->
        codec.fromJson<StudentRemark>(row.jsonPayload)?.copy(id = row.docId)
    }

    fun observeNotifications(): Flow<List<SchoolNotification>> = observeTypedList(CollectionNames.NOTIFICATIONS) { row ->
        codec.fromJson<SchoolNotification>(row.jsonPayload)?.copy(id = row.docId)
    }

    private fun <T> observeTypedList(
        collectionName: String,
        mapper: (LocalRecordEntity) -> T?
    ): Flow<List<T>> = dao.observeCollection(schoolId, collectionName).map { rows ->
        rows.mapNotNull(mapper)
    }

    // --- Cloud Sync Lifecycle ---

    fun startSync(uid: String) {
        if (uid.isBlank() || activeSyncUid == uid) return
        stopSync()
        activeSyncUid = uid

        repoScope.launch {
            pushPendingChanges()
        }

        val schoolRef = db.collection("schools").document(schoolId)

        // Listen to school config (single document)
        listeners += schoolRef.collection(CollectionNames.CONFIG).document("main")
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.GET, "schools/$schoolId/config/main")
                    }
                    return@addSnapshotListener
                }
                if (snap != null && snap.exists()) {
                    val cfg = snap.toObject(SchoolConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = snap.id)
                    if (cfg != null) {
                        repoScope.launch {
                            dao.replaceSyncedCollectionForSchool(
                                schoolId,
                                CollectionNames.CONFIG,
                                listOf(
                                    LocalRecordEntity(
                                        collectionName = CollectionNames.CONFIG,
                                        docId = snap.id,
                                        schoolId = schoolId,
                                        jsonPayload = codec.toJson(cfg),
                                        syncState = SyncState.SYNCED.name,
                                        updatedAt = cfg.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                                    )
                                )
                            )
                        }
                    }
                }
            }

        attachCollectionListener<Teacher>(CollectionNames.TEACHERS, uid)
        attachCollectionListener<ClassRoom>(CollectionNames.CLASSES, uid)
        attachCollectionListener<Student>(CollectionNames.STUDENTS, uid)
        attachCollectionListener<ParentProfile>(CollectionNames.PARENTS, uid)
        attachCollectionListener<DailyAttendance>(CollectionNames.ATTENDANCE, uid)
        attachCollectionListener<ExamFolder>(CollectionNames.EXAM_FOLDERS, uid)
        attachCollectionListener<Examination>(CollectionNames.EXAMINATIONS, uid)
        attachCollectionListener<ExamResult>(CollectionNames.EXAM_RESULTS, uid)
        attachCollectionListener<Fee>(CollectionNames.FEES, uid)
        attachCollectionListener<FeePayment>(CollectionNames.FEE_PAYMENTS, uid)
        attachCollectionListener<Timetable>(CollectionNames.TIMETABLES, uid)
        attachCollectionListener<Homework>(CollectionNames.HOMEWORK, uid)
        attachCollectionListener<StudentRemark>(CollectionNames.REMARKS, uid)
        attachCollectionListener<SchoolNotification>(CollectionNames.NOTIFICATIONS, uid)
    }

    private inline fun <reified T : Any> attachCollectionListener(
        collectionName: String,
        uid: String
    ) {
        val query = db.collection("schools")
            .document(schoolId)
            .collection(collectionName)
            .whereEqualTo("ownerUid", uid)
        listeners += query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                if (auth.currentUser?.uid == uid &&
                    error.code != FirebaseFirestoreException.Code.UNAVAILABLE
                ) {
                    handleFirestoreError(error, OperationType.LIST, "schools/$schoolId/$collectionName")
                }
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener
            val remoteEntities = snapshot.documents.mapNotNull { doc ->
                val obj = doc.toObject(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: return@mapNotNull null
                val updatedMillis = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toDate()?.time ?: System.currentTimeMillis()
                LocalRecordEntity(
                    collectionName = collectionName,
                    docId = doc.id,
                    schoolId = schoolId,
                    jsonPayload = codec.toJson(obj),
                    syncState = SyncState.SYNCED.name,
                    updatedAt = updatedMillis
                )
            }
            repoScope.launch {
                dao.replaceSyncedCollectionForSchool(schoolId, collectionName, remoteEntities)
            }
        }
    }

    fun stopSync() {
        listeners.forEach { it.remove() }
        listeners.clear()
        activeSyncUid = null
    }

    suspend fun pushPendingChanges() {
        val uid = auth.currentUser?.uid ?: return
        if (!_isOnline.value) return
        syncMutex.withLock {
            val pending = dao.getPendingRecords(schoolId)
            if (pending.isEmpty()) return
            _isSyncing.value = true
            try {
                val schoolRef = db.collection("schools").document(schoolId)
                for (record in pending) {
                    val docRef = schoolRef.collection(record.collectionName).document(record.docId)
                    if (record.syncState == SyncState.PENDING_DELETE.name) {
                        try {
                            docRef.delete().await()
                            dao.hardDelete(schoolId, record.collectionName, record.docId)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            handleFirestoreError(e, OperationType.DELETE, docRef.path)
                        }
                    } else if (record.syncState == SyncState.PENDING_UPSERT.name) {
                        val payload = codec.toFirestoreMap(record.collectionName, record.jsonPayload, uid)
                        if (payload != null) {
                            try {
                                docRef.set(payload, SetOptions.merge()).await()
                                dao.markSynced(schoolId, record.collectionName, record.docId)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                handleFirestoreError(e, OperationType.WRITE, docRef.path)
                            }
                        }
                    }
                }
            } finally {
                _isSyncing.value = false
            }
        }
    }

    // --- Local-First Mutations (Immediate Room Write + Async Sync) ---

    private suspend fun <T> upsertLocal(
        collectionName: String,
        docId: String,
        item: T,
        jsonSerializer: (T) -> String
    ): Result<Unit> {
        return try {
            dao.upsertRecord(
                LocalRecordEntity(
                    collectionName = collectionName,
                    docId = docId,
                    schoolId = schoolId,
                    jsonPayload = jsonSerializer(item),
                    syncState = SyncState.PENDING_UPSERT.name,
                    updatedAt = System.currentTimeMillis()
                )
            )
            repoScope.launch { pushPendingChanges() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun deleteLocal(collectionName: String, docId: String): Result<Unit> {
        return try {
            val existing = dao.getRecordOnce(schoolId, collectionName, docId)
            if (existing == null) return Result.success(Unit)
            if (auth.currentUser == null) {
                dao.hardDelete(schoolId, collectionName, docId)
            } else {
                dao.upsertRecord(
                    existing.copy(
                        syncState = SyncState.PENDING_DELETE.name,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                repoScope.launch { pushPendingChanges() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Domain Operations ---

    suspend fun saveSchoolConfig(config: SchoolConfig): Result<Unit> {
        val uid = auth.currentUser?.uid.orEmpty()
        val updated = config.copy(
            id = "main",
            schoolId = schoolId,
            adminUid = uid.ifBlank { config.adminUid },
            createdAt = config.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.CONFIG, "main", updated) { codec.toJson(it) }
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        val uid = auth.currentUser?.uid ?: profile.userId.ifBlank { "local_user" }
        val docId = profile.id.ifBlank { uid }
        val updated = profile.copy(
            id = docId,
            userId = uid,
            ownerUid = uid,
            schoolId = schoolId,
            createdAt = profile.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.USERS, docId, updated) { codec.toJson(it) }
    }

    suspend fun saveTeacher(teacher: Teacher): Result<Unit> {
        val docId = teacher.id.ifBlank { "tch_${UUID.randomUUID().toString().take(8)}" }
        val uid = auth.currentUser?.uid.orEmpty()
        val updated = teacher.copy(
            id = docId,
            ownerUid = uid.ifBlank { teacher.ownerUid },
            schoolId = schoolId,
            createdAt = teacher.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.TEACHERS, docId, updated) { codec.toJson(it) }
    }

    suspend fun deleteTeacher(teacherId: String): Result<Unit> =
        deleteLocal(CollectionNames.TEACHERS, teacherId)

    fun generateClassAccessCode(): String =
        Random.nextInt(1000, 10000).toString()

    suspend fun saveClassRoom(classRoom: ClassRoom): Result<Unit> {
        val docId = classRoom.id.ifBlank { "cls_${UUID.randomUUID().toString().take(8)}" }
        val uid = auth.currentUser?.uid.orEmpty()
        val code = classRoom.accessCode.ifBlank { generateClassAccessCode() }
        val studentRows = dao.getCollectionOnce(schoolId, CollectionNames.STUDENTS)
            .mapNotNull { codec.fromJson<Student>(it.jsonPayload) }
            .count { it.classId == docId }
        val updated = classRoom.copy(
            id = docId,
            ownerUid = uid.ifBlank { classRoom.ownerUid },
            schoolId = schoolId,
            accessCode = code,
            studentCount = max(studentRows.toLong(), classRoom.studentCount),
            createdAt = classRoom.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.CLASSES, docId, updated) { codec.toJson(it) }
    }

    suspend fun deleteClassRoom(classId: String): Result<Unit> =
        deleteLocal(CollectionNames.CLASSES, classId)

    suspend fun nextSequentialStudentId(): String {
        val existing = dao.getCollectionOnce(schoolId, CollectionNames.STUDENTS)
            .mapNotNull { codec.fromJson<Student>(it.jsonPayload) }
        val maxNum = existing.mapNotNull { it.studentId.toIntOrNull() }.maxOrNull() ?: 0
        val next = maxNum + 1
        return if (next <= 999) next.toString().padStart(3, '0') else next.toString()
    }

    fun generateLinkingCode(): String =
        Random.nextInt(100000, 1000000).toString()

    suspend fun saveStudent(student: Student): Result<Unit> {
        val studentId = student.studentId.ifBlank { nextSequentialStudentId() }
        val docId = student.id.ifBlank { studentId }
        val uid = auth.currentUser?.uid.orEmpty()
        val code = student.linkingCode.ifBlank { generateLinkingCode() }
        val admission = student.admissionDate.ifBlank { todayIsoDate() }
        val updated = student.copy(
            id = docId,
            ownerUid = uid.ifBlank { student.ownerUid },
            schoolId = schoolId,
            studentId = studentId,
            linkingCode = code,
            admissionDate = admission,
            createdAt = student.createdAt,
            updatedAt = Timestamp.now()
        )
        val res = upsertLocal(CollectionNames.STUDENTS, docId, updated) { codec.toJson(it) }
        recalculateClassStudentCount(updated.classId)
        return res
    }

    suspend fun deleteStudent(student: Student): Result<Unit> {
        val res = deleteLocal(CollectionNames.STUDENTS, student.id.ifBlank { student.studentId })
        recalculateClassStudentCount(student.classId)
        return res
    }

    private suspend fun recalculateClassStudentCount(classId: String) {
        if (classId.isBlank()) return
        val classRec = dao.getRecordOnce(schoolId, CollectionNames.CLASSES, classId) ?: return
        val cls = codec.fromJson<ClassRoom>(classRec.jsonPayload)?.copy(id = classRec.docId) ?: return
        val count = dao.getCollectionOnce(schoolId, CollectionNames.STUDENTS)
            .mapNotNull { codec.fromJson<Student>(it.jsonPayload) }
            .count { it.classId == classId }
        upsertLocal(
            CollectionNames.CLASSES,
            classId,
            cls.copy(studentCount = count.toLong(), updatedAt = Timestamp.now())
        ) { codec.toJson(it) }
    }

    suspend fun saveParentProfile(parent: ParentProfile): Result<Unit> {
        val docId = parent.id.ifBlank { "par_${UUID.randomUUID().toString().take(8)}" }
        val uid = auth.currentUser?.uid.orEmpty()
        val updated = parent.copy(
            id = docId,
            ownerUid = uid.ifBlank { parent.ownerUid },
            schoolId = schoolId,
            createdAt = parent.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.PARENTS, docId, updated) { codec.toJson(it) }
    }

    suspend fun linkStudentToParentProfile(
        parent: ParentProfile,
        student: Student
    ): Result<Unit> {
        val updatedIds = (parent.linkedStudentIds + student.studentId).distinct()
        saveParentProfile(parent.copy(linkedStudentIds = updatedIds))
        val uid = auth.currentUser?.uid.orEmpty()
        if (uid.isNotBlank() && uid !in student.parentUids) {
            saveStudent(student.copy(parentUids = (student.parentUids + uid).distinct()))
        }
        return Result.success(Unit)
    }

    suspend fun saveDailyAttendance(
        classRoom: ClassRoom,
        date: String,
        records: List<AttendanceRecord>
    ): Result<Unit> {
        val docId = "${classRoom.id}_$date"
        val existingRow = dao.getRecordOnce(schoolId, CollectionNames.ATTENDANCE, docId)
        val existing = existingRow?.let { codec.fromJson<DailyAttendance>(it.jsonPayload) }
        val uid = auth.currentUser?.uid.orEmpty()
        val present = records.count { it.status == AttendanceStatus.PRESENT.name }.toLong()
        val absent = records.count { it.status == AttendanceStatus.ABSENT.name }.toLong()
        val late = records.count { it.status == AttendanceStatus.LATE.name }.toLong()
        val excused = records.count { it.status == AttendanceStatus.EXCUSED.name }.toLong()
        val attendance = DailyAttendance(
            id = docId,
            ownerUid = uid.ifBlank { existing?.ownerUid.orEmpty() },
            schoolId = schoolId,
            classId = classRoom.id,
            className = classRoom.name,
            date = date,
            records = records,
            presentCount = present,
            absentCount = absent,
            lateCount = late,
            excusedCount = excused,
            createdAt = existing?.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.ATTENDANCE, docId, attendance) { codec.toJson(it) }
    }

    suspend fun saveExamFolder(folder: ExamFolder): Result<Unit> {
        val docId = folder.id.ifBlank { "fld_${UUID.randomUUID().toString().take(8)}" }
        val uid = auth.currentUser?.uid.orEmpty()
        val updated = folder.copy(
            id = docId,
            ownerUid = uid.ifBlank { folder.ownerUid },
            schoolId = schoolId,
            createdAt = folder.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.EXAM_FOLDERS, docId, updated) { codec.toJson(it) }
    }

    suspend fun deleteExamFolder(folderId: String): Result<Unit> =
        deleteLocal(CollectionNames.EXAM_FOLDERS, folderId)

    suspend fun saveExamination(exam: Examination): Result<Unit> {
        val docId = exam.id.ifBlank { "exm_${UUID.randomUUID().toString().take(8)}" }
        val uid = auth.currentUser?.uid.orEmpty()
        val updated = exam.copy(
            id = docId,
            ownerUid = uid.ifBlank { exam.ownerUid },
            schoolId = schoolId,
            createdAt = exam.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.EXAMINATIONS, docId, updated) { codec.toJson(it) }
    }

    suspend fun submitExamToAdmin(exam: Examination): Result<Unit> =
        saveExamination(exam.copy(status = ExamStatus.SUBMITTED.name))

    suspend fun publishExam(exam: Examination): Result<Unit> {
        saveExamination(exam.copy(status = ExamStatus.PUBLISHED.name))
        val results = dao.getCollectionOnce(schoolId, CollectionNames.EXAM_RESULTS)
            .mapNotNull { row -> codec.fromJson<ExamResult>(row.jsonPayload)?.copy(id = row.docId) }
            .filter { it.examId == exam.id }
        for (res in results) {
            upsertLocal(
                CollectionNames.EXAM_RESULTS,
                res.id,
                res.copy(isPublished = true, updatedAt = Timestamp.now())
            ) { codec.toJson(it) }
        }
        return Result.success(Unit)
    }

    suspend fun lockExam(exam: Examination): Result<Unit> =
        saveExamination(exam.copy(status = ExamStatus.LOCKED.name))

    suspend fun saveExamMarksAndComputeRanks(
        exam: Examination,
        classStudents: List<Student>,
        marksByStudent: Map<String, Map<String, Double>>,
        remarksByStudent: Map<String, String>,
        gradingScale: Map<String, Int>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid.orEmpty()
        val totalMax = exam.subjects.sumOf { it.maxMarks }.coerceAtLeast(1.0)
        val subjectCount = exam.subjects.size.coerceAtLeast(1)
        val existingRows = dao.getCollectionOnce(schoolId, CollectionNames.EXAM_RESULTS)
            .mapNotNull { row -> codec.fromJson<ExamResult>(row.jsonPayload)?.copy(id = row.docId) }
            .filter { it.examId == exam.id }
            .associateBy { it.studentId }

        data class ScoredEntry(
            val student: Student,
            val marks: Map<String, Double>,
            val totalObtained: Double,
            val percentage: Double,
            val average: Double,
            val grade: String,
            val remark: String
        )

        val entries = classStudents.map { student ->
            val rawMarks = marksByStudent[student.studentId] ?: emptyMap()
            val cleanedMarks = exam.subjects.associate { sub ->
                val v = (rawMarks[sub.name] ?: 0.0).coerceIn(0.0, sub.maxMarks)
                sub.name to v
            }
            val totalObtained = cleanedMarks.values.sum()
            val percentage = (totalObtained / totalMax) * 100.0
            val average = totalObtained / subjectCount.toDouble()
            val grade = SchoolConfig.computeGrade(percentage, gradingScale)
            val customRemark = remarksByStudent[student.studentId].orEmpty().trim()
            ScoredEntry(
                student = student,
                marks = cleanedMarks,
                totalObtained = totalObtained,
                percentage = percentage,
                average = average,
                grade = grade,
                remark = customRemark
            )
        }.sortedByDescending { it.totalObtained }

        // Standard competition ranking: 1, 1, 3, 4, 4, 6
        var currentRank = 0L
        var lastScore = Double.NaN
        entries.forEachIndexed { index, entry ->
            if (index == 0 || entry.totalObtained != lastScore) {
                currentRank = (index + 1).toLong()
                lastScore = entry.totalObtained
            }
            val docId = "${exam.id}_${entry.student.studentId}"
            val old = existingRows[entry.student.studentId]
            val result = ExamResult(
                id = docId,
                ownerUid = uid.ifBlank { old?.ownerUid.orEmpty() },
                schoolId = schoolId,
                examId = exam.id,
                examName = exam.name,
                folderId = exam.folderId,
                studentId = entry.student.studentId,
                studentName = entry.student.fullName,
                classId = exam.classId,
                className = exam.className,
                parentUids = entry.student.parentUids,
                subjectMarks = entry.marks,
                totalObtained = entry.totalObtained,
                totalMax = totalMax,
                percentage = entry.percentage,
                average = entry.average,
                grade = entry.grade,
                position = currentRank,
                teacherRemarks = entry.remark,
                isPublished = exam.status == ExamStatus.PUBLISHED.name || (old?.isPublished == true),
                createdAt = old?.createdAt,
                updatedAt = Timestamp.now()
            )
            upsertLocal(CollectionNames.EXAM_RESULTS, docId, result) { codec.toJson(it) }
        }
        return Result.success(Unit)
    }

    suspend fun saveFee(fee: Fee): Result<Unit> {
        val docId = fee.id.ifBlank { "fee_${UUID.randomUUID().toString().take(8)}" }
        val uid = auth.currentUser?.uid.orEmpty()
        val updated = fee.copy(
            id = docId,
            ownerUid = uid.ifBlank { fee.ownerUid },
            schoolId = schoolId,
            createdAt = fee.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.FEES, docId, updated) { codec.toJson(it) }
    }

    suspend fun publishFeeToParents(
        fee: Fee,
        classStudents: List<Student>,
        notificationTitle: String,
        notificationMessageBuilder: (Student) -> String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid.orEmpty()
        saveFee(fee.copy(isPublished = true))
        val existingPayments = dao.getCollectionOnce(schoolId, CollectionNames.FEE_PAYMENTS)
            .mapNotNull { codec.fromJson<FeePayment>(it.jsonPayload)?.copy(id = it.docId) }
            .filter { it.feeId == fee.id }
            .associateBy { it.studentId }

        val today = todayIsoDate()
        for (student in classStudents) {
            val docId = "${fee.id}_${student.studentId}"
            val old = existingPayments[student.studentId]
            val paid = old?.amountPaid ?: 0.0
            val balance = (fee.amount - paid).coerceAtLeast(0.0)
            val status = when {
                paid >= fee.amount && fee.amount > 0.0 -> PaymentStatus.PAID.name
                paid > 0.0 -> PaymentStatus.PARTIALLY_PAID.name
                else -> PaymentStatus.UNPAID.name
            }
            val payment = FeePayment(
                id = docId,
                ownerUid = uid.ifBlank { old?.ownerUid.orEmpty() },
                schoolId = schoolId,
                feeId = fee.id,
                feeName = fee.feeName,
                studentId = student.studentId,
                studentName = student.fullName,
                classId = fee.classId,
                className = fee.className,
                parentUids = student.parentUids,
                amount = fee.amount,
                amountPaid = paid,
                balance = balance,
                status = status,
                isPublished = true,
                paymentDate = old?.paymentDate.orEmpty(),
                receiptNo = old?.receiptNo.orEmpty(),
                createdAt = old?.createdAt,
                updatedAt = Timestamp.now()
            )
            upsertLocal(CollectionNames.FEE_PAYMENTS, docId, payment) { codec.toJson(it) }

            val notifId = "ntf_${fee.id}_${student.studentId}"
            val notif = SchoolNotification(
                id = notifId,
                ownerUid = uid,
                schoolId = schoolId,
                targetRole = "PARENT",
                targetStudentId = student.studentId,
                parentUids = student.parentUids,
                title = notificationTitle,
                message = notificationMessageBuilder(student),
                receiptNo = old?.receiptNo.orEmpty(),
                date = today,
                isRead = false,
                createdAt = null,
                updatedAt = Timestamp.now()
            )
            upsertLocal(CollectionNames.NOTIFICATIONS, notifId, notif) { codec.toJson(it) }
        }
        return Result.success(Unit)
    }

    suspend fun recordFeePayment(
        fee: Fee,
        student: Student,
        newTotalPaid: Double,
        receiptTitle: String,
        receiptMessageBuilder: (String, Double) -> String
    ): Result<FeePayment> {
        val uid = auth.currentUser?.uid.orEmpty()
        val docId = "${fee.id}_${student.studentId}"
        val existingRow = dao.getRecordOnce(schoolId, CollectionNames.FEE_PAYMENTS, docId)
        val old = existingRow?.let { codec.fromJson<FeePayment>(it.jsonPayload)?.copy(id = it.docId) }
        val clampedPaid = newTotalPaid.coerceIn(0.0, fee.amount.coerceAtLeast(newTotalPaid))
        val balance = (fee.amount - clampedPaid).coerceAtLeast(0.0)
        val status = when {
            clampedPaid >= fee.amount && fee.amount > 0.0 -> PaymentStatus.PAID.name
            clampedPaid > 0.0 -> PaymentStatus.PARTIALLY_PAID.name
            else -> PaymentStatus.UNPAID.name
        }
        val receiptNo = old?.receiptNo?.ifBlank { generateReceiptNo() } ?: generateReceiptNo()
        val today = todayIsoDate()
        val payment = FeePayment(
            id = docId,
            ownerUid = uid.ifBlank { old?.ownerUid.orEmpty() },
            schoolId = schoolId,
            feeId = fee.id,
            feeName = fee.feeName,
            studentId = student.studentId,
            studentName = student.fullName,
            classId = fee.classId,
            className = fee.className,
            parentUids = student.parentUids,
            amount = fee.amount,
            amountPaid = clampedPaid,
            balance = balance,
            status = status,
            isPublished = true,
            paymentDate = today,
            receiptNo = receiptNo,
            createdAt = old?.createdAt,
            updatedAt = Timestamp.now()
        )
        upsertLocal(CollectionNames.FEE_PAYMENTS, docId, payment) { codec.toJson(it) }

        val notifId = "ntf_pay_${UUID.randomUUID().toString().take(8)}"
        val notif = SchoolNotification(
            id = notifId,
            ownerUid = uid,
            schoolId = schoolId,
            targetRole = "PARENT",
            targetStudentId = student.studentId,
            parentUids = student.parentUids,
            title = receiptTitle,
            message = receiptMessageBuilder(receiptNo, clampedPaid),
            receiptNo = receiptNo,
            date = today,
            isRead = false,
            createdAt = null,
            updatedAt = Timestamp.now()
        )
        upsertLocal(CollectionNames.NOTIFICATIONS, notifId, notif) { codec.toJson(it) }
        return Result.success(payment)
    }

    suspend fun saveRemark(remark: StudentRemark): Result<Unit> {
        val docId = remark.id.ifBlank { "rmk_${UUID.randomUUID().toString().take(8)}" }
        val uid = auth.currentUser?.uid.orEmpty()
        val updated = remark.copy(
            id = docId,
            ownerUid = uid.ifBlank { remark.ownerUid },
            schoolId = schoolId,
            date = remark.date.ifBlank { todayIsoDate() },
            createdAt = remark.createdAt,
            updatedAt = Timestamp.now()
        )
        return upsertLocal(CollectionNames.REMARKS, docId, updated) { codec.toJson(it) }
    }

    suspend fun markNotificationRead(notification: SchoolNotification): Result<Unit> {
        return upsertLocal(
            CollectionNames.NOTIFICATIONS,
            notification.id,
            notification.copy(isRead = true, updatedAt = Timestamp.now())
        ) { codec.toJson(it) }
    }

    fun generateReceiptNo(): String {
        val ym = SimpleDateFormat("yyyyMM", Locale.US).format(Date())
        val suffix = Random.nextInt(1000, 9999)
        return "RCP-$ym-$suffix"
    }

    companion object {
        fun todayIsoDate(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
