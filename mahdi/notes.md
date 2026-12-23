# Project Notes & Deferred Fixes

## Termux:X11 (`ai.mahdi12.x11`): `BadParcelableException` — missing `CREATOR` on `ViewPager$SavedState`

- **Status:** Patched in the separate local `termux-x11/` checkout. The signed companion APK release is pending.
- **Reported symptom:** Crash reported via MAHDI's `CrashHandler` under `ai.mahdi12` during `ActivityThread.handleStartActivity` → `Activity.performRestoreInstanceState` → `Activity.onRestoreInstanceState` → `PhoneWindow.restoreHierarchyState`:
  ```text
  android.os.BadParcelableException: Parcelable protocol requires a Parcelable.Creator object called CREATOR on class androidx.viewpager.widget.ViewPager$SavedState
  Caused by: java.lang.NoSuchFieldException: CREATOR
  ```
  There is no MAHDI activity frame in the stack trace, and nothing new appears in `Last screens`.
- **Root cause:**
  - `antigem-termux-x11-sharedUid.apk` (`ai.mahdi12.x11`) declares both `android:sharedUserId="ai.mahdi12"` and `android:process="ai.mahdi12"` (see `app/src/main/java/ai/mahdi12/data/x11/X11DesktopManager.kt`), so its activities run inside MAHDI's process and uncaught exceptions hit MAHDI's `CrashHandler`. Because `CrashBreadcrumbs` is registered on `MAHDIApplication` (not Termux:X11's `com.termux.x11.LorieApp`), Termux:X11 screens never appear in `Last screens`.
  - The affected build's `com.termux.x11.MainActivity` uses `androidx.viewpager.widget.ViewPager` (`getTerminalToolbarViewPager()`) for its extra-keys toolbar and inherits `AppCompatActivity`'s state restoration.
  - R8 in `antigem-termux-x11-sharedUid.apk` stripped the static `CREATOR` field from `androidx.viewpager.widget.ViewPager$SavedState` — and from all 15 other `*SavedState` classes in that APK (`AbsSavedState`, `Toolbar$SavedState`, `SearchView$SavedState`, `AppCompatSpinner$SavedState`, `NestedScrollView$SavedState`, `RecyclerView$SavedState`, `LinearLayoutManager$SavedState`, `StaggeredGridLayoutManager$SavedState`, and all `androidx.preference.*SavedState` classes).
  - MAHDI's own `app/proguard-rules.pro` and `SafeActivity` / `SafeComponentActivity` guards only affect MAHDI's APK (which does not package `androidx.viewpager`).
- **Fix:** `lorie-app/proguard-rules.pro` keeps `Parcelable.CREATOR` fields in the companion APK. `MainActivity` and `LoriePreferences` catch `BadParcelableException` during view-state restoration and log the skipped state.
- **Release:** Ship the fix in a new signed `antigem-termux-x11-sharedUid.apk` from `antigem/termux-x11`.
