# Project Guidelines & Architecture Notes

## Application Context
**Angira Assurance** is an enterprise-grade Insurance Portfolio Management & AI Advisory Android application built with Jetpack Compose and Material 3.

## Design System & Theme
- **Theme Concept**: Clean Minimalism with a modern tech-corporate palette.
- **Color Tokens** (`com.example.ui.theme.Color.kt`):
  - Primary Blue: `#0061A4`
  - Deep Navy Header & Text: `#001D35`
  - Light Neutral Canvas: `#F7F9FC`
  - Amber Accents (Alerts): `#D97706` / `#FEF3C7`
  - Emerald Accents (Success / Active Status): `#059669` / `#DCFCE7`
- **Typography & Components**:
  - Material 3 components with explicit high-contrast colors and rounded shapes (14dp–24dp corner radii).
  - Clean top app bars with user initial badges ("RA").
  - Hero portfolio summary card with gradient blue background (`#0061A4` to `#00497D`).

## Architecture & Core Modules
- **Main Navigation** (`MainScreen.kt`): Single Scaffold containing 4 key tabs:
  1. **Dashboard** (`DashboardScreen.kt`): Portfolio metrics, upcoming renewals, Gemini AI policy consultant, and policy cards.
  2. **My Policies** (`PolicyListScreen.kt`): Filterable view of health, motor, life, and travel insurance policies with document attachments.
  3. **Analytics** (`AnalyticsScreen.kt`): Expense breakdown, coverage heatmaps, and claim probability widgets.
  4. **Admin CRM** (`AdminCrmScreen.kt`): Client management, lead tracking, and broker commission calculators.

## Key Guidelines for Future Iterations
- Maintain Clean Minimalism visual styling across all new composables.
- Use `compile_applet` to verify compilation after edits.
- Ensure all color references use explicit `Color` tokens or standard `MaterialTheme.colorScheme` overrides.
