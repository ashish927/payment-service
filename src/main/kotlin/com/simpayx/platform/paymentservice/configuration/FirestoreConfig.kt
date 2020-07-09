package com.simpayx.platform.paymentservice.configuration

import com.google.auth.oauth2.GoogleCredentials
import com.google.cloud.firestore.Firestore
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.cloud.FirestoreClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.io.FileInputStream
import java.io.InputStream

@Configuration
class FirestoreConfig {
    @Bean
    fun initialize(): Firestore {
        val key = javaClass.classLoader.getResource("key.json").path.toString()
        val serviceAccount: InputStream = FileInputStream(key)
        val credentials = GoogleCredentials.fromStream(serviceAccount)
        val options = FirebaseOptions.Builder()
                .setCredentials(credentials)
                .build()
        FirebaseApp.initializeApp(options)
        return FirestoreClient.getFirestore();
    }
}