# みんなの日本語 Dictionary — Android App

## What's inside
- 666 vocabulary entries across all 25 lessons (Book I)
- Hiragana, Kanji, Romaji, English translation, word type, usage notes
- 65 grammar pattern explanations (Lessons 1–10 detailed)
- Fully offline SQLite database — no internet needed
- Search in Japanese (hiragana/kanji), Romaji, or English
- Results ranked: exact match → starts-with → contains

---

## How to Build the APK (one-time setup, ~10 minutes)

### Step 1 — Install Android Studio
Download free from: https://developer.android.com/studio
Install with default settings. Accept all SDK licenses when prompted.

### Step 2 — Open the project
1. Launch Android Studio
2. Click **"Open"**
3. Navigate to and select the **MnnDictionary** folder (this folder)
4. Click **OK**
5. Wait for Gradle sync to finish (first time takes 3–5 minutes, downloads dependencies)

### Step 3 — Build the APK
1. In the top menu: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. Wait ~1–2 minutes
3. A notification appears: **"Build successful"** with a link **"locate"**
4. Click **"locate"** — it opens the folder containing your APK

APK location: `app/build/outputs/apk/debug/app-debug.apk`

### Step 4 — Install on your Android phone
**Option A — USB cable:**
1. On your phone: Settings → Developer Options → Enable USB Debugging
2. Connect phone to PC via USB
3. In Android Studio: click the **▶ Run** button (green play icon)
4. Select your device → app installs and opens automatically

**Option B — Transfer APK file:**
1. Copy `app-debug.apk` to your phone (via USB, WhatsApp, Google Drive, etc.)
2. On phone: open the APK file
3. If prompted "Install unknown apps" → Allow
4. Tap Install → Done

---

## How to use the app
- Type any word in the search bar
- Supports: Japanese (たべます), Kanji (食べます), Romaji (tabemasu), English (eat)
- Tap any result to see full details: translation, reading, romaji, word type, notes, grammar
- Works 100% offline — no internet, no ads, no accounts

---

## To add Book II vocabulary later
The database file is at:
`app/src/main/assets/mnn_dictionary.db`
Open it with any SQLite browser (DB Browser for SQLite — free).
Insert rows into the `vocabulary` table and rebuild the APK.
