package com.example.quickbite;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Firebase and enable Firestore debug logging
        FirebaseApp.initializeApp(this);
        FirebaseFirestore.setLoggingEnabled(true);
        Log.d("FB", "MyApplication onCreate: Firebase initialized, Firestore logging enabled");
    }
}