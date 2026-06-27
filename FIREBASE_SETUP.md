# Firebase Setup Instructions for CinePass App

This application is built with out-of-the-box **Firebase Authentication** and **Firebase Firestore** capabilities. To connect your personal Firebase project, follow these instructions:

---

## Step 1: Create a Firebase Project
1. Open the [Firebase Console](https://console.firebase.google.com/).
2. Click **Add Project** and name it (e.g., `CinePass Movie Booking App`).
3. (Optional) Disable or enable Google Analytics and click **Create Project**.

---

## Step 2: Register the Android Application
1. On the Firebase Project Overview page, click the **Android Icon** to add an app.
2. Enter the application package name:
   - **Android Package Name**: `com.moviebooking.app`
3. Enter an optional nickname (e.g., `CinePass App`) and SHA-1 signing key.
4. Click **Register App**.

---

## Step 3: Download & Place the Google Services Configuration File
1. Download the generated `google-services.json` file.
2. Copy this file and paste it into the `app/` folder of your project, overwriting the placeholder:
   - File Path: `MovieBookingApp/app/google-services.json`
3. Firebase Gradle plugins will automatically parse this on the next compilation.

---

## Step 4: Enable Authentication Methods
1. In the Firebase console left menu, navigate to **Build** > **Authentication**.
2. Click **Get Started**.
3. Select the **Sign-in method** tab.
4. Click on **Email/Password**, enable it, and click **Save**.

---

## Step 5: Enable Cloud Firestore Database
1. Navigate to **Build** > **Firestore Database**.
2. Click **Create Database**.
3. Choose your database location, select **Start in test mode** (for initial development and testing), and click **Create**.
4. The application will automatically seed the initial movies collection (`movies`) on the first database call.

---

### Graceful Fallback Mode
*Note: If you run the project without replacing `google-services.json`, the app will automatically detect it and run in **Mock Mode**, storing users and booking logs in local volatile memory. This allows testing of every screen immediately without Firebase dependencies.*
