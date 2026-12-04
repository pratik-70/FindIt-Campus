# Implementation Plan - Dynamic User-Item AI Matching

This plan outlines the architecture for dynamic, user-driven AI matching in ReclaimAI. Instead of relying on static sample data, whenever a user reports a new lost or found item, the system will dynamically scan existing user listings of the opposite type and compute real AI matches.

## User Review Required

> [!IMPORTANT]
> **Dynamic Matching Logic**:
> - When User A reports a **Lost** item (or User B reports a **Found** item), `ItemRepository.reportItem` will query Firestore for active items of the opposite report type (`FOUND` vs `LOST`).
> - For potential candidate items, the app will call the Node.js backend AI match endpoint (or run semantic comparison) to calculate match scores and explanations.
> - If a strong match is found (score >= 60%), a new `Match` record is saved to Firestore (`matches` collection), which instantly appears on the **AI Matches** screen for both users!

## Proposed Changes

### 1. Dynamic Matching Trigger (`ItemRepository.kt`)
- Inside `reportItem()`, after saving the new item to Firestore, query active items of the opposite `reportType`.
- Compare item categories and descriptions.
- Create and save real `Match` documents in Firestore.

### 2. Match Repository (`MatchRepository.kt`)
- Remove fallback to static sample matches when user items exist, or allow real user-generated matches to populate the AI Matches screen.

## Verification Plan

### Automated Tests
- Build verification: `./gradlew assembleDebug`

### Manual Verification
- Report a Lost item (e.g. "Red Nike Backpack" at "Campus Gym"), then report a Found item ("Red sports backpack" at "Gym lockers").
- Navigate to the **AI Matches** screen and verify that the real dynamic match appears with its calculated score and explanation.
