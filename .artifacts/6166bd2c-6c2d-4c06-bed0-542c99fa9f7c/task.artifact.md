# Task List - "My Listed Items / My Reports" Screen

- [x] Phase 1: Add Screen Route (`Screen.kt`)
    - [x] Add `object MyReports : Screen("my_reports")` in `Screen.kt`
- [x] Phase 2: Create My Reports Screen (`MyReportsScreen.kt`)
    - [x] Create `MyReportsScreen.kt` querying Firestore for items where `userId == currentUser.uid`
    - [x] Display list of user's listed items with status badges and deletion/details actions
- [x] Phase 3: Integrate with Profile & Navigation (`ProfileScreen.kt`, `MainScaffold.kt`)
    - [x] Add "My Listed Items & Reports" button card in `ProfileScreen.kt`
    - [x] Add route handler in `MainScaffold.kt`
- [x] Phase 4: Verification & Walkthrough
    - [x] Test build compilation (`assembleDebug`)
    - [x] Create `walkthrough.artifact.md`
