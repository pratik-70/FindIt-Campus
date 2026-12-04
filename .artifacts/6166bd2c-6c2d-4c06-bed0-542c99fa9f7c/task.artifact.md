# Task List - Dynamic User-Item AI Matching

- [x] Phase 1: Implement Dynamic Matching Logic (`ItemRepository.kt`)
    - [x] Add automatic candidate scanning of opposite report type items (`LOST` vs `FOUND`) upon reporting a new item
    - [x] Calculate semantic similarity score based on category, name keywords, and location overlap
    - [x] Automatically generate and save real `Match` documents in Firestore `matches` collection
- [x] Phase 2: Update Match Repository (`MatchRepository.kt`)
    - [x] Fetch real user-generated matches from Firestore `matches` collection
- [x] Phase 3: Verification & Walkthrough
    - [x] Test build compilation (`assembleDebug`)
    - [x] Create `walkthrough.artifact.md`
