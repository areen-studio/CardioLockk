# CardioLock

Instagram stays locked until you log 60 minutes of cardio today. After that it is unlocked until midnight, then it locks again.

## Get the APK (pick one)

**A. Android Studio (easiest if you have a PC)**
1. Open this folder in Android Studio and let it sync.
2. Build > Build Bundle(s) / APK(s) > Build APK(s).
3. The file is at `app/build/outputs/apk/debug/app-debug.apk`.

**B. No PC setup: GitHub builds it for you**
1. Create a free GitHub repository and upload this whole folder (keep the `.github` folder).
2. Open the Actions tab, run "Build APK" (it also runs on every push).
3. Download the `CardioLock-apk` artifact when it finishes, unzip it, and you have `app-debug.apk`.

**C. Command line** (needs JDK 17 and the Android SDK): `./gradlew assembleDebug`

## Install and set up

1. Copy the APK to your phone and install it (allow "install unknown apps" for your file manager or browser when asked).
2. Open CardioLock and tap "Open Accessibility settings". Find CardioLock and switch it on.
   - If the switch is greyed out (Android 13+): Settings > Apps > CardioLock > three-dot menu > Allow restricted settings, then try again.
3. Pick an activity, tap Start cardio, and tap Pause when you stop. Time adds up across sessions during the day.

## How it works

- An Accessibility Service listens only to window changes from `com.instagram.android` and `com.instagram.lite`. It cannot read screen content (`canRetrieveWindowContent=false`).
- If today's cardio total is under 60 minutes, it sends you to the home screen and shows the lock screen.
- Cardio time is tracked by the timer in the app. Nothing is sent anywhere; all data stays on the phone.

## Limits to know about

- It is an honor-system timer. The app cannot verify that you are really exercising.
- It locks the Instagram app only, not instagram.com in a browser.
- You can turn the Accessibility Service off in Android settings at any time. That is by design, since it is your own phone.
- This project was written without a device or Android SDK available, so it has not been compiled or tested yet. If the build reports an error, send it to me and I will fix it.
