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
unavailable locally. CI status and artifact evidence will be recorded from the
actual candidate run before promotion.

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
