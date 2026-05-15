# Kreeda-Ankana 🏟️
**Empowering Rural Sports Communities through Real-Time Interaction**

Kreeda-Ankana is a modern sports management platform designed to bring local teams together. From booking grounds to hosting tournaments and tracking live scores, it serves as a complete digital ecosystem for grassroots sports.

## 🚀 Key Features

### 1. ⚔️ Challenge Board & Community Feed
* **Public Challenges:** Post "Open" challenges visible to all teams in your village.
* **Smart Acceptance:** Any team can view and accept open challenges, instantly transitioning them to "Accepted" status.
* **Team Filtering:** Prevents teams from accepting their own challenges to maintain integrity.

### 2. 📈 Real-Time Live Scores
* **Instant Updates:** Watch live match progress (Upcoming, Live, Finished) with real-time score syncing via Firestore.
* **Dynamic Interaction:** Scores update across all devices without needing a manual refresh.

### 3. 🏆 Leaderboard & Rankings
* **Point System:** Automated ranking logic: **3 points** for a win, **1 point** for a draw.
* **Performance Tracking:** Global and village-level leaderboards based on points, wins, and match history.

### 4. 🤖 AI-Powered Recommendations
* **Opponent Matching:** Uses an intelligent algorithm to recommend opponents based on sport type and a **1-5 Skill Level** rating.
* **Match Suggestions:** Powered by Gemini AI to suggest optimal booking slots and match descriptions.

### 5. 🏟️ Ground Booking System
* **Slot Management:** Reserve local sports grounds for specific hours.
* **Availability Tracking:** Real-time visibility into occupied and free slots.

### 6. 🔔 Real-Time Notifications
* **FCM Integration:** Receive instant push notifications when a challenge is accepted or match reminders are sent.

---

## 🛠️ Tech Stack

* **Language:** [Kotlin](https://kotlinlang.org/)
* **UI Framework:** [Jetpack Compose](https://developer.android.com/compose) (Modern, declarative UI)
* **Architecture:** Clean Architecture with MVVM
* **Backend:** [Firebase](https://firebase.google.com/) (Firestore, Auth, Cloud Messaging)
* **Local Database:** [Room](https://developer.android.com/training/data-storage/room) (Offline-first support)
* **Dependency Injection:** [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
* **Image Loading:** [Coil](https://coil-kt.github.io/coil/)
* **AI Integration:** Google Generative AI (Gemini)

---

## 📦 Installation & Setup

1. **Clone the repository:**

2. **Firebase Configuration:**
   * Create a project in the [Firebase Console](https://console.firebase.google.com/).
   * Add an Android app and download the `google-services.json`.
   * Place it in the `app/` directory.
   * Enable **Email/Password Authentication** and **Cloud Firestore**.

3. **API Keys:**
   * Create a `local.properties` file in the root directory.
   * Add your Gemini API key

4. **Build & Run:**
   * Open the project in Android Studio (Ladybug or newer).
   * Sync Gradle and run on an emulator or physical device (API 26+).

----
📜 License
This project is licensed under the MIT License - see the LICENSE file for details.
Developed with ❤️ for the sports community. 
Next Steps:
1. Right-click your project root in Android Studio.
2. Select New > File and name it README.md.
3. Paste the content above and save.
4. Git will automatically detect it, and you can push it along with your code changes.
     
