# Final integration verification (Step 10)

Engineering checks and demonstration preparation are implemented. Final manual
Windows desktop sign-off is still outstanding; no ready-to-submit or grade
certification is implied. The original CA document was not available for direct
comparison in this turn. Use the recorded marking map in DEMONSTRATION.md and
compare it to that original brief before submission.

## Source review

SOURCE_REVIEW.md records the complete baseline comment audit. No nonsensical or
off-topic Java comment instructions were found. Corrected stale status wording
and removed unnecessary/non-domain explanations. No application behavior was
changed by that comment cleanup.

## Cross-feature checks

| Check | Evidence/code |
| --- | --- |
| Search, shared totals, reassign, archive, reload, cancel/rebook | BookingLifecycleTest.bookingReassignmentArchiveReloadCancellationAndRebookingKeepOneGraph |
| Restored mandatory criteria block invalid removal without changing a snapshot | BookingLifecycleTest.failedRemovalAfterReloadKeepsSnapshotUntilRequiredFacilityIsAdded |
| Complete GUI from empty forms through reload and cancellation/history | BookingWindowTest.completeDesktopJourneySurvivesReassignmentResetAndReload |
| Unicode-empty optional facility segments | FormInputTest.optionalFacilitySegmentsUseDomainWhitespaceRules and GUI journey |
| Full Linux JavaFX regression suite | Build and test workflow, Linux test job |
| Windows snapshot/atomic replacement and lifecycle | Build and test workflow, Windows snapshot integration job |

The suite defines 152 test methods. The Windows job runs 17 of them again as a
platform-specific snapshot/lifecycle subset; do not count these as 17 extra unique
tests. Local Java 17 model/structure/report/parser compilation, whitespace checks
and executable Unicode-input regression passed. Maven/JavaFX dependencies are
unavailable locally. [GitHub Actions run 38756229317](https://github.com/Artem360/campsite-management-system/actions/runs/38756229317)
verified source candidate bced1e2: both jobs completed successfully.

| Platform/job | Executed tests | Result |
| --- | --- | --- |
| Linux Java 17, full Maven verify/Xvfb | 152, including 21 JavaFX and 2 lifecycle tests | Zero failures/errors/skips; BUILD SUCCESS |
| Windows Java 17, snapshot/lifecycle Maven verify | 17 (the same 15 snapshot + 2 lifecycle methods) | Zero failures/errors/skips; BUILD SUCCESS |

Desktop artifact: `11983163086`, SHA-256
`0b23a11f24ad36566adeadecf6227d25eacdb744cf007cfcb8874ef296f2709f`.
The downloaded ZIP hash matched the artifact digest. Inspected lifecycle-smoke.png:
restored booking #1 is on P2 in B, A is empty, and the unique report total is one
booking/EUR 37.05. The selected entry and hierarchy render correctly; scrolling
continues to the details/actions below. Other feature images and JUnit reports
are included. Windows artifact: `11983268019`, SHA-256
`a86bdfac24fae68f44bd368917932afe2c01ff8ca6c99eb8d6a94ced7f65fb75`.

Only documentation changed after this source run to record evidence, refresh
current progress/test counts and mark engineering verification complete.
Production/test/workflow code remains identical to the successful source run.

## Outstanding manual evidence

- Windows version, JDK/Maven versions and tested commit/date.
- Native chooser cancel/select and paths containing spaces on the user's machine.
- Confirmed overwrite on the user's actual filesystem, including its sync folder.
- Keyboard navigation, resizing, scroll reachability and readable long errors.
- Restart and explicit Load, archive history and original criteria/quotes.
- Rehearse DEMONSTRATION.md and compare the marking map with the original CA brief.

The user previously confirmed the Step 6 desktop on 2026-10-01. That confirmation
is preserved and is not extended to later tabs/features without a new report.
No further planned implementation stage remains after Step 10 engineering work;
manual sign-off and any defects it finds remain open.

## Known scope and limitations

No autosave/startup load, payment accounting, report export, record editing,
single-area unlink, cloud sync, encryption or backup history. Snapshot limits and
filesystem assumptions remain in PERSISTENCE.md. Search dates are fixed, prices
are exact EUR cents and cancellation/completion follow DOMAIN_MODEL.md. Reports
use current active layout; guest history includes archived plots. Application
state and failure atomicity assume the existing single-threaded desktop model.


## Prepared-data follow-up

The built-in demo addition defines 163 unique tests (including 24 JavaFX and
8 demo model methods); Windows runs a 25-method snapshot/lifecycle/demo subset.
See DEMO_DATA.md for load confirmation, fresh dates and expected EUR 365.05
pending totals. [Actions run 40336442395](https://github.com/Artem360/campsite-management-system/actions/runs/40336442395)
verified source candidate 42fd6d8: Linux full Maven verify/Xvfb passed 163 tests,
including 24 real JavaFX tests; Windows snapshot/lifecycle/demo verify passed
25 repeated methods. Both jobs completed with zero failures/errors/skips and
BUILD SUCCESS. Inspected demo-data-smoke.png after booking powered P2: four
pending bookings/EUR 419.05, shared P1 visible in A/B with unique parent totals.
Desktop artifact 12657351381 download matched SHA-256
1264dc4b8e18a465354368d1577188dd268922b5d917e362a7e74baee9eb27bb.
Windows artifact 12656044153 has SHA-256
dfbf9dd95ca1535cc89056c72559084c666f0ae1378f23e615063f45647b4b4b.
Only documentation changed afterward to record this evidence. The Step 10 results above remain historical evidence
for their stated source candidate. New demo UI manual checking is outstanding.
