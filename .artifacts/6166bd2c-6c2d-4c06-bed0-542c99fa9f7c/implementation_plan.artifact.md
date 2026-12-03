# Implementation Plan - ReclaimAI Modern SaaS UI/UX Overhaul

This plan outlines the UI/UX redesign of **ReclaimAI** into a professional, modern SaaS design system with a deep-navy and white visual identity, centralized Material 3 theme, persistent bottom navigation bar, and polished screens.

## User Review Required

> [!IMPORTANT]
> **Design Specifications**:
> - Primary: `#142B4A` (Deep Navy)
> - Secondary: `#3478F6` (SaaS Blue)
> - Accent: `#36C6D9` (Cyan)
> - Background: `#F5F8FC` (Light SaaS Background)
> - Persistent Bottom Navigation Bar with 5 tabs: **Home**, **Explore**, **Report** (prominent), **AI Matches**, and **Profile**.

## Proposed Changes

### 1. Centralized Theme & Colors (`Color.kt`, `Theme.kt`, `Type.kt`)
- Update `Color.kt` with exact SaaS palette (`#142B4A`, `#3478F6`, `#36C6D9`, `#F5F8FC`, Surface White, Text primary/secondary).
- Define reusable card shapes (`RoundedCornerShape(16.dp)`), elevation styles, and typography in `Theme.kt`.

### 2. Scaffold & Persistent Bottom Navigation Bar (`MainScaffold.kt`, `NavGraph.kt`)
- Create a main scaffold container wrapping screens in bottom navigation with 5 distinct tabs (**Home**, **Explore**, **Report**, **AI Matches**, **Profile**).
- Style the **Report** tab as visually prominent (accented or floating button style).

### 3. Screen Redesign (Material 3 & Modern SaaS Style)
- **Auth Screen (`LoginScreen.kt`, `RegisterScreen.kt`)**: Clean white card container on light background with branded deep navy header.
- **Home Dashboard (`HomeScreen.kt`)**:
  - Greeting header with profile shortcut & notification bell.
  - Search bar card with quick filter chips.
  - Lost vs. Found quick action banner cards.
  - Category shortcuts row (Electronics, Documents, Books, Accessories, etc.).
  - Recently reported items list with image placeholder/Coil.
  - AI Suggested Matches preview card with score badge.
- **Report Screen (`ReportScreen.kt`)**: Tabbed Lost vs. Found selector, clean form fields, image picker preview card.
- **AI Matches Screen (`MatchesScreen.kt`)**: Side-by-side comparison cards, percentage similarity badge, AI explanation container with matching vs differing characteristics.
- **Search & Explore Screen (`SearchScreen.kt`)**: Filter chips, rich list items with status indicators.
- **Profile Screen (`ProfileScreen.kt`)**: User stats card (reports submitted, claims, successful recoveries), settings options, and logout.

## Verification Plan

### Automated Tests
- Build verification: `./gradlew assembleDebug`

### Manual Verification
- Verify bottom navigation switches seamlessly between Home, Explore, Report, AI Matches, and Profile.
- Verify modern SaaS styling, card elevation, and color consistency across all screens.
