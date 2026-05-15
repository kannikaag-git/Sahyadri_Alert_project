# 🌿 SahyadriAlert

## 📌 Project Overview
SahyadriAlert is an Android application designed to help users report environmental and emergency issues such as forest fires, landslides, illegal tree cutting, and wildlife sightings. The app captures location, image, and user report details and stores them locally as well as in Firebase.

---

## 🚨 Problem Statement
In remote and forest areas, reporting incidents quickly is difficult. This app solves that by allowing users to instantly capture images, auto-fetch location, and submit reports in real-time.

---

## ✨ Features
- 📸 Capture image using camera
- 📍 Auto GPS location detection
- 📝 Report different alert types
- ☁️ Firebase cloud storage
- 🗃️ Local storage using Room database
- 🔔 Instant report submission
- 🧭 Simple and user-friendly UI

---

## 🛠️ Tech Stack
- Kotlin (Android)
- XML UI Design
- Google Fused Location API
- Camera Intent
- Firebase Firestore
- Room Database
- Coroutines

---

## 📂 Project Structure
SahyadriAlert/
│
├── app/
│   ├── src/main/java/com/example/sahyadrialert
│   │   ├── MainActivity.kt
│   │   ├── ReportActivity.kt
│   │   ├── Alert.kt
│   │   ├── AppDatabase.kt
│   │   ├── AlertDao.kt
│   │
│   ├── res/
│   │   ├── layout/
│   │   ├── drawable/
│   │
│   ├── AndroidManifest.xml
│
├── build.gradle.kts
├── settings.gradle.kts
├── README.md