package com.example.di

import android.content.Context
import com.example.BuildConfig
import com.example.R
import com.example.data.local.SchoolLocalDatabase
import com.example.data.remote.SaasCloudClient
import com.example.data.repository.SchoolRepository
import com.example.data.serialization.SchoolJsonCodec
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class SchoolContainer(context: Context) {
    private val appContext = context.applicationContext
    val schoolId: String = BuildConfig.SCHOOL_ID

    val databaseId: String = appContext.getString(R.string.firestore_database_id)
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)
    val auth = Firebase.auth

    val localDb: SchoolLocalDatabase = SchoolLocalDatabase.getInstance(appContext, schoolId)
    val codec: SchoolJsonCodec = SchoolJsonCodec()

    val repository: SchoolRepository = SchoolRepository(
        context = appContext,
        dao = localDb.localRecordDao(),
        codec = codec,
        db = firestore,
        auth = auth,
        schoolId = schoolId
    )

    val cloudClient: SaasCloudClient = SaasCloudClient(
        db = firestore,
        auth = auth
    )
}
