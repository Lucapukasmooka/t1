# KidsKeeper – Samsung Kids Lock App

This app keeps **Samsung Kids** active until a timer you set expires.  
It only re-opens Samsung Kids when it has been **fully closed**.  
The child can freely open and use any apps that are already allowed inside Samsung Kids.

---

## Features

- Timer-based lock (hours + minutes)
- Only re-opens Samsung Kids when it is fully exited (not when switching apps inside it)
- PIN protection (default PIN: **1234**)
- Device Admin support (makes the app harder to uninstall)
- Accessibility Service for reliable detection
- Works on Samsung Galaxy A22 (Android 13 / One UI Core 5.1 and similar)

---

## How to build the APK

1. Install **Android Studio** (latest stable version recommended).
2. Open Android Studio → **Open** → select the `KidsKeeper` folder.
3. Wait for Gradle sync to finish.
4. (Optional but recommended) Go to `File → New → Image Asset` and create a proper launcher icon.
5. Connect your Galaxy A22 with USB debugging enabled, **or** just build the APK:
   - Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**
6. When finished, click the link in the notification to locate the APK  
   (`app/build/outputs/apk/debug/app-debug.apk`).

Transfer the APK to your phone and install it (you may need to allow “Install unknown apps”).

---

## First-time setup on the phone (important)

1. Open **KidsKeeper**.
2. Tap **Enable Accessibility Service** → find **KidsKeeper** in the list → turn it **ON**.
3. Tap **Enable Device Admin** → activate it.
4. (Recommended) Go to phone Settings → Battery → put KidsKeeper in **Unrestricted** / never sleeping.
5. Change the default PIN in **Settings** (current default is `1234`).

---

## How to use

1. Set the desired duration (hours + minutes).
2. Tap **Start Lock**.
3. Samsung Kids should open.
4. The child can use any apps inside Samsung Kids normally.
5. If they fully close Samsung Kids, the app will force it open again until the timer ends.
6. To stop the lock early → tap **Stop Lock** and enter the PIN.

---

## Important limitations

- This is **not** unbreakable. A determined user can still:
  - Revoke Accessibility permission
  - Boot into Safe Mode and uninstall
  - Force-stop the app in some cases
- On Android 13 the system can still kill background services under heavy memory pressure.
- Repeatedly launching Samsung Kids uses a bit more battery.
- Play Protect may show a warning because the app uses Accessibility + Device Admin (this is normal for this type of parental control app).

---

## Default PIN

**1234**

Change it immediately in Settings after installing.

---

## Package targeted

Samsung Kids: `com.sec.android.app.kidshome`
