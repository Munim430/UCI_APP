# ![UCI](app/src/main/res/mipmap-xxhdpi/ic_launcher.webp) Universal Collegiate Index (UCI) — Android App

Welcome to Phase One of the **Universal Collegiate Index (UCI)** mobile application. This is a fully native Android app written in **Kotlin** and **Jetpack Compose** using **Material 3**. 

It is tailored for Bangladeshi students applying abroad to pre-verified partner universities. It guides them through educational program matches, academic document preservation (Academic Vault), progress tracking (Pathao-style 9-stage tracker), and real-time guidance via the **Admissions AI Assistant** powered by Gemini.

---

## 🚀 Key Features Built

### 1. 🌐 Connection Integrity Monitor
* **Internet Required Behavior**: Since student applications require cloud matching, the app checks active Wi-Fi/Mobile network state.
* **Fallback State**: If offline, it blocks the main app and displays an elegant full-screen `"No Internet Connection"` layout with a prominent `"Try Again"` button.

### 2. 🔐 Onboarding & Unified Auth Portal
* **Interlocking UCI Logo**: Visually inspired by the white text / interlinking U-C-I emblem on black tile. Rendered dynamically via custom Compose vector Canvas for sharp resolution.
* **Google Sign-In**: Fully simulated Google auth matching the production design.
* **Admin Visual Bypass**: Supports instant bypass for visual testers:
  * **Email**: `munimm247@gmail.com`
  * **Password**: `0`

### 3. @ Discover Partner Programs
* **Country-Subject-Budget Search**: Filter pre-verified partner colleges by country (Malaysia, South Korea, Germany, UK), study level (Bachelor, Master), no-IELTS option, and subject.
* **Modal Bottom Sheet**: Tapping a program loads tuition fees, minimum score constraints, and merit scholarship data with an **"Apply Free"** CTA.
* **Compliance Checks**: Shows only verified partner directories to guarantee commissions are safely collected and matching service is kept ৳0.

### 4. 🗄️ Academic Vault (Documents Vault)
* **Dossier Uploads**: Manage files (Passport, HSC/SSC transcripts, Certificate, SOP, Language cert).
* **Simulated Background verifications**: Uploading a document triggers a simulated compliance check that moves the status from `Missing` ➔ `Uploaded` ➔ `Checking` ➔ `Verified` with notification banners.

### 5. 🗺️ Pathao-Style Vertical 9-Stage Tracker
* Complete chronological application workflow representing:
  1. *Application started* ➔ 2. *Documents checked* ➔ 3. *Assessment prepared* ➔ 4. *University application prepared* ➔ 5. *Submitted* ➔ 6. *Waiting for result* ➔ 7. *Offer received* ➔ 8. *Visa file started* ➔ 9. *Final decision*.
* Keeps track of last update milestones, next counseling actions, remarks, and visual indicators.

### 6. ✨ Ask UCI Admissions AI (Gemini REST)
* Custom chat companion built above the Bottom Navigation.
* **Safety Guardrails**: Trained to strictly refuse unrelated educational questions.
* **Disclaimer**: Prominently highlights *"Guidance only. Final eligibility is reviewed safely by UCI compliance staff."* at the footer of each interaction.

### 7. ⚖️ Clear Transparency & Disclaimers
* Displays the UCI Pricing model:
  * **Free Partner Matching**: ৳0
  * **Full Assessment**: ৳2,000
  * **Application Only**: ৳8,000
  * **Full Service**: ৳50,000
* Clear legal warnings that university tuition fees are excluded, visa slot entries are audited by embassies, and university admissions/visa grants are non-guaranteed.

---

## 🛠️ Secure Credentials Configuration

We use the **Secrets Gradle Plugin** to load API keys securely without exposure in sources.

### Step 1: Create local secrets file
In the root directory of your project, create (or edit) a file named `.env`:
```properties
GEMINI_API_KEY=YOUR_ACTUAL_GEMINI_API_KEY
SUPABASE_URL=https://svymyknvftxthtuieimy.supabase.co
SUPABASE_ANON_KEY=YOUR_PUBLIC_ANON_KEY
```

> **Note**: If `.env` keys are empty or set to placeholder/default strings, the app automatically falls back to an interactive local mock database sandbox. This allows visual inspectors to test all CRUD behaviors, document upload verifications, and AI counselors flawlessly without any setup!

---

## 📦 How to Build the APK

You can generate the debug or release APK directly from your terminal using Gradle:

### Generate Debug APK
To compile and build an installable Debug APK, run:
```bash
gradle assembleDebug
```
* **Output Path**: `app/build/outputs/apk/debug/app-debug.apk`

### Generate Release APK
To compile and build an optimized Release APK, run:
```bash
gradle assembleRelease
```
* **Output Path**: `app/build/outputs/apk/release/app-release.apk`

---

## 📲 How to Install on Android

1. Transfer the compiled APK (e.g. `app-debug.apk`) to your Android device via USB, email, Google Drive, or Slack.
2. Open your device **File Manager** and tap on the APK.
3. If prompted with *"Blocked by Play Protect"* or *"Install from Unknown Sources"*:
   * Tap **Settings**.
   * Toggle **Allow from this source / Install Unknown Apps** to ON.
   * Tap **Install Anyway** (Since this is Phase One and we are distributing via the UCI website before Google Play Store registration).
4. Launch **UCI** from your launcher app drawer!

---

## ⚠️ Phase One Known Limitations

* **FCM Notifications**: Firebase Cloud Messaging is skipped for Phase 1. Notifications are generated dynamically in response to vault uploads & local database updates.
* **Storage Provider**: Official upload pipelines use API endpoints, but for prototyping visual reliability, files are safely cached locally in `SharedPreferences`.
* **Google Sign-In**: Direct AppAuth configurations require configuring SHA-1 cert credentials in Google Console. Simulated Google login is fully interactive for immediate UX inspects.
