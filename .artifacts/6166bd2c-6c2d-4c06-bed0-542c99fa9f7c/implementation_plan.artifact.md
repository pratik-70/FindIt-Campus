# Implementation Plan - "My Listed Items / My Reports" Screen

This plan outlines adding a dedicated **"My Reports"** screen where users can view, track, and manage only their own reported lost and found items.

## User Review Required

> [!IMPORTANT]
> **My Reports Feature**:
> 1. **My Reports Screen (`MyReportsScreen.kt`)**: Query Cloud Firestore for items where `userId == currentUser.uid`. Display them in a clean SaaS list with status badges (Active, Claimed, Returned).
> 2. **Profile Integration**: Add a prominent **"My Listed Items & Reports"** button in `ProfileScreen.kt` so users can easily access their own reports.
> 3. **Item Management**: Allow users to view details or delete/mark their own active reports as returned.

## Proposed Changes

### 1. My Reports Screen (`MyReportsScreen.kt`)
- Query Firestore `items` collection filtering by `userId`.
- Display items with image, title, report type (LOST/FOUND), and status.
- Add back navigation and empty state.

### 2. Profile Screen Integration (`ProfileScreen.kt`)
- Add **"My Listed Items & Reports"** card button in `ProfileScreen.kt` that navigates to `MyReportsScreen`.

### 3. Navigation Graph (`NavGraph.kt`, `Screen.kt`)
- Add `Screen.MyReports` route to allow navigation.

## Verification Plan

### Automated Tests
- Build verification: `./gradlew assembleDebug`

### Manual Verification
- Navigate to Profile -> My Listed Items & Reports.
- Verify that only items reported by the currently logged-in user are shown.
