# Development plan

Build each stage on the preceding stages. Write useful tests alongside each
business rule, update documentation and use a detailed English commit body.

| Step | Tasks | Acceptance criteria | Status |
| --- | --- | --- | --- |
| 1 | Maven, JavaFX startup, Node, linked list, cursor, tests, documentation, Git | Build and tests pass; desktop demo opens; repository published | Complete; CI passed; user confirmed desktop GUI test |
| 2 | Campsite, area, plot, guest, booking and preferences model | Fields and relationships documented and validated | Complete; CI build and 34 total tests passed |
| 3 | Register entities and enforce identifiers | Area IDs unique per campsite; physical plot IDs unique across zones; protected relationships | Complete in the model: validated registration and automatic numeric IDs for campsites, guests and bookings |
| 4 | Preference filtering, overlap checks and automatic assignment | Valid stays assigned; overlapping or unmatched requests rejected | Complete in the model: first-match allocation, shared rules, generated booking IDs; GUI forms implemented in Step 6 |
| 5 | Cancellation, grouped reports and guest history | Cancellation frees availability; reports show correct groups and totals | Complete in model/reporting: cancellation, unique grouped totals and guest history; report screens implemented in Step 6 |
| 6 | Real JavaFX forms, navigation and validation messages | Main user flows work through the interface | Complete; CI checks passed; user reported manual GUI test passed on 2026-10-01 |
| 7 | Smart search across campsites | Required constraints respected; best matching result explained | Implemented; CI passed 111 tests; new search UI manual check outstanding |
| 8 | Safe plot removal and reassignment | Assignments remain valid; failure cannot lose bookings | Implemented; CI passed 129 tests; manual removal check outstanding |
| 9 | Save/load and confirmed reset | Restart preserves all relationships; invalid files leave current data intact | Implemented; CI passed 148 tests; new Windows save/load/reset checks outstanding |
| 10 | Integration checks, documentation review and demonstration preparation | Explain all code and demonstrate every marking criterion | Engineering checks/demo guide complete; Linux CI passed 152 tests and Windows passed the 17-test subset; final Windows manual sign-off outstanding |

## Marking checklist

| Criterion | Weight |
| --- | --- |
| Custom ADTs | 10% |
| Create/add facilities | 15% |
| Cancel booking | 5% |
| Structured pending booking view | 8% |
| Guest record | 6% |
| Interactive drill-down | 8% |
| Smart find | 8% |
| Remove plot | 6% |
| Reset | 5% |
| Save/load | 8% |
| JavaFX interface | 6% |
| JUnit testing, minimum six useful tests | 5% |
| General quality and tooling | 10% |

Passing linked-list tests alone does not test the complete application. The
final suite includes booking, reporting, reassignment, persistence and combined
lifecycle checks; see FINAL_VERIFICATION.md for executed evidence.


## Final verification record

See SOURCE_REVIEW.md for the source-comment audit, FINAL_VERIFICATION.md for
executed checks and open manual checks, and DEMONSTRATION.md for synthetic setup,
expected totals, marking map and implementation explanations. Engineering work
and automated evidence do not substitute for the user's final desktop rehearsal.


## Demonstration dataset follow-up

The owner requested ready guests/accommodation for presenting the completed app.
Data now offers confirmed Load demo data, rebuilding an isolated fictional model
with date-relative histories. DEMO_DATA.md documents its eight active options,
six guests, expected totals and sample requests. Automated model/UI and Windows
snapshot checks cover the addition; manual verification of the new button is
recorded separately when supplied. No extra planned implementation stage is added.
