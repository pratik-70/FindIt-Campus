# ReclaimAI — AI-Powered Campus Lost & Found Android Application

**Tagline:** Lost something? Let AI help you find it.  
**Course Project:** CSE226 Android Development (Problem Statement P04 — FindIt Campus)

---

## 📱 Project Overview
ReclaimAI is a production-grade, AI-powered Android application designed to centralize and simplify the campus lost and found process. Students can report lost or found items with photos, leverage an advanced AI semantic matching engine (powered by Google Gemini via a Node.js backend), track status, submit and review ownership claims, and receive Firebase Cloud Messaging (FCM) push notifications.

---

## 🛠️ Technology Stack
- **Android Client:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM Architecture, Kotlin Coroutines & Flow, Hilt Dependency Injection, Coil.
- **Backend & Cloud:** Firebase Authentication, Cloud Firestore, Firebase Storage, Firebase Cloud Messaging, Node.js, Express.js REST API.
- **AI Integration:** Google Gemini API (`gemini-2.5-flash`) for semantic similarity matching, confidence scoring, and match explanations.

---

## 🚀 Setup & Installation Instructions

### 1. Firebase Configuration
1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Authentication** (Email/Password), **Cloud Firestore**, and **Firebase Storage**.
3. Download `google-services.json` and place it in the `app/` directory of the Android project.

### 2. Node.js Backend Setup
1. Navigate to the `backend/` directory:
   ```bash
   cd backend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Copy `.env.example` to `.env` and add your Gemini API key:
   ```env
   PORT=5000
   GEMINI_API_KEY=your_gemini_api_key_here
   ```
4. Start the backend server:
   ```bash
   npm run dev
   ```

### 3. Running the Android Application
1. Open the project in Android Studio (Giraffe / Koala or newer).
2. Sync project with Gradle files.
3. Run the app on an Android Emulator or physical device (Min SDK 24, Target SDK 36).

---

## 📂 Project Architecture
```
ReclaimAI/
├── app/src/main/java/com/example/reclaimai/
│   ├── data/model/          # Data models (User, Item, Match, Claim, Notification)
│   ├── data/repository/     # Repositories (Auth, Item, Match, Claim)
│   ├── di/                  # Hilt DI modules (FirebaseModule)
│   ├── presentation/        # Jetpack Compose UI screens, ViewModels & Navigation
│   └── MainActivity.kt
├── backend/                 # Node.js Express REST API & Gemini AI Service
└── README.md
```

---

## 🛡️ Security & Privacy
- Firebase Security Rules protect Firestore collections against unauthorized item creation and modification.
- API keys (Gemini API) are securely secured on the Node.js backend and never exposed in the Android client.
- Private contact details and ownership characteristics are hidden in public listings until claims are verified and approved by the finder.
