package com.simpayx.platform.paymentservice.configuration

import com.google.auth.oauth2.GoogleCredentials
import com.google.cloud.firestore.Firestore
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.cloud.FirestoreClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class FirestoreConfig(
        @Value("\${firestore.project.id}") private val projectId: String
) {
    @Bean
    fun initialize(): Firestore {
        val credentials = GoogleCredentials.getApplicationDefault()
        val options = FirebaseOptions.Builder()
                .setCredentials(credentials)
                .setProjectId(projectId)
                .build()
        FirebaseApp.initializeApp(options)
        return FirestoreClient.getFirestore();
    }
}