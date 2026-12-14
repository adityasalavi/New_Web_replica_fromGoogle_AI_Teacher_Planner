# Smart Monthly Planner AI – 2026-27 (Android)

Native Kotlin & Jetpack Compose Android rewrite of **Smart Monthly Planner AI – 2026-27** for Maharashtra State School Education (Grades 1 to 8, all Marathi-medium subjects).

## Ported Features

- **10-Column Monthly Plan Builder (`PlannerFormScreen`)**: School/Kendra/Taluka/District metadata (36 Maharashtra districts + DataStore persistence), Grades 1–8 curriculum mapping, Single Subject vs Combined Multi-Subject modes, June 2026 – April 2027 months, annual plan & textbook references, and zero-permission Storage Access Framework (`OpenDocument`) document attachments.
- **10-Column Register Workspace (`PlanWorkspaceScreen`)**: Horizontally scrollable 10-column Marathi register table with inline cell editing, add/delete rows, multi-subject filter bar, Unit-by-Unit pedagogical detail guide with AI unit refinement, and 12-point Quality & Source Honesty Report.
- **Saved Plans Library (`SavedPlansLibraryScreen`)**: Room-backed persistent plan library with Grade/Subject/Month filters and CSV/Word exports.
- **Annual References Vault (`AnnualReferencesVaultScreen`)**: Room-backed annual plan repository per grade and subject with one-tap loading into the planner form.
- **Native Exports & Printing (`PlanExporter`)**: Clipboard copy, UTF-8 BOM Excel (`.csv`) & Word (`.doc`) sharing via `FileProvider`, and A4 Landscape PDF/Print via Android `PrintManager`.

## AI Backend Status

- AI plan generation and unit refinement are routed through `PlannerAiRepository` (`PlaceholderPlannerAiRepository`), returning clearly labeled Marathi sample responses because Firebase setup was declined. Connect Firebase AI Logic (`Firebase.ai`) to enable live Gemini generation.

## Build

```sh
./gradlew assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.
