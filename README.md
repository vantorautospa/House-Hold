# House Expenses (Android)

Offline household expense tracker. Kotlin, Jetpack Compose (Material 3), Room.

## Features
- Profile setup (name required), family member names, add more members
- Add Expense: auto date, editable time, Name, Purpose (Daily Kharcha / Grocery / Other), amount
- Add Received: money received from a member, with quick amounts
- Expense sheet: Serial No (001, 002 ...), Date, Time, Name, Purpose, Amount
- Home: remaining balance, received, spent, progress, recent entries
- Hisaab: where most money went, biggest entry, top spender, breakdown by purpose and member
- Day / Month / Year filter on Home, Sheet and Hisaab

## Build (Android Studio)
1. Install Android Studio (Ladybug or newer) with the Android SDK, API 35.
2. File > Open > select this folder `household-expense-app`.
3. Let Gradle sync. If Android Studio asks for the Gradle wrapper, accept it.
4. Run on a device (minSdk 26, Android 8.0+) or an emulator.

## App icon
- Adaptive icon: `app/src/main/res/drawable/ic_launcher_*.xml` and `app/src/main/res/mipmap-anydpi-v26/`
- Play Store icon (512 x 512): `store/ic_launcher_512.svg`. Export it as PNG.
