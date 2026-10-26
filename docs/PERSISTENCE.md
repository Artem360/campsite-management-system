# Save, load and confirmed reset (Step 9)

The Data tab saves a complete local `.cbs` snapshot. Saving/loading are explicit:
there is no automatic save, automatic startup load, cloud sync or merge. The
application starts empty; Load restores a selected saved file. Save before closing
if you want to keep changes. Files contain unencrypted guest/contact information.
The default path is `data/campsite.cbs`; snapshots and temporary saves are ignored
by Git. File format version 1 is separate from the application's Maven version.

## Model/session API

- `SystemSnapshot.save(system, path, allowOverwrite)` writes a full snapshot.
- `SystemSnapshot.load(path)` returns a new validated CampsiteSystem or throws
  IOException for bad data, unsupported format, missing files or I/O failure.
- `BookingSession.getSystem()` gives the current live model.
- `session.save(path, allowOverwrite)` saves that model without replacing it.
- `session.load(path)` assigns the new model only after successful full validation.
- `session.reset(false)` leaves the model untouched; `reset(true)` replaces it
  with a new empty CampsiteSystem. Neither operation deletes saved files.

UI handlers convert expected I/O errors into inline messages. Confirm replacing
current session data before Load or Reset; existing drafts/records are discarded
only on success. Confirm overwrite separately before replacing an existing save.
Overwrite/load confirmation clears after the attempt. A native file chooser or
an editable path supports Windows paths containing spaces. Choosing a path alone
never reads, saves or replaces business data.

## Snapshot identity and contents

Save sites, areas, facility names/order, unique physical plots and their ordered
area memberships, retired plots and retained campsite identity, guest fields,
central bookings, cancellation flags, original preferences, optional smart-search
criteria and agreed prices. Money uses decimal strings, dates use ISO strings.
Do not store derived PENDING/COMPLETED status: it is computed on load/view from
arrival/departure and the current date; the cancellation flag remains explicit.

Each physical plot is written once to a custom linked pool. Area membership
indices resolve to that same object. Booking records resolve guest IDs and plot
indices; central, guest and plot lists share the same Booking instance. Preserve
campsite/area/plot encounter order, central and guest history order, archive order
and plot booking order (including append order after reassignment). Numeric IDs
continue above the highest restored ID, as before; no counter is needed. Reset
starts separate new sequences at 1 and clears retired-ID reservations.

Snapshot reconstruction uses package-private historical-registration helpers.
Public registration still rejects cancelled/ended bookings or booking a retired
plot. Restoration validates IDs, ownership, counts, fields, memberships, required
search facilities, agreed budget and noncancelled date conflicts, while accepting
completed/cancelled history. Retired plots cannot have active area memberships or
unfinished noncancelled stays. Active plots must have a membership. Unknown,
duplicate, cross-campsite or incomplete graph links reject the whole load.

## File format and limits

Binary value records use DataInputStream/DataOutputStream, not Java object
serialization or reflection. Application records/pools use CustomLinkedList and
ListView only; byte buffers inside standard file/checksum I/O are not business
record stores. Sections in version 1 are:

1. Magic int `0x43425331` (CBS1) and version int `1`.
2. Campsites (with facilities and areas).
3. Unique plots (site ID, retired flag, fields and facilities).
4. Ordered memberships for each campsite/area in the preceding section order.
5. Guests, then central bookings with original criteria and cancellation flags.
6. Ordered booking references for each plot in pool order.
7. SHA-256 of all preceding bytes, stored as a 64-character modified-UTF string.

Counts are 0–100,000 per section/list; files are limited to 16 MiB including the
checksum. Individual strings use writeUTF's 65,535-byte modified-UTF limit. A
field too long causes a save error, not silent truncation. SHA-256 detects
accidental corruption; it is not encryption or proof of who created a file.
Unsupported versions, negative/excessive counts, truncation, invalid checksum
and trailing bytes are rejected. Files are not intended for manual text editing.

## Failure-safe file writing

Create a temporary sibling of the target, write and flush the whole snapshot,
force its data through FileChannel and read it back with the same full validator.
Only after validation publish the target. A new save uses a move that refuses an
existing target, including one created by another process during writing.
Confirmed overwrite uses ATOMIC_MOVE with REPLACE_EXISTING; if the filesystem
does not support this, fail and retain the old file rather than use a risky copy.
Temporary files are cleaned on success or expected failure. No automatic backup
history is provided. File and parent-directory crash durability depend on the
operating system/filesystem; there is no multi-process file-locking contract.

Load builds an isolated model. Even if late validation/checksum fails, the old
live model remains intact. Successful load/reset rebuilds every desktop pane
against the new session model, clearing stale selections, draft forms, search
previews and removal plans. Existing saved files survive Reset.

## Manual Windows checklist

1. Create two areas sharing P1, a guest, facilities and a booking; save to a path
   with spaces. Save again without overwrite permission: expect a clear error.
2. Confirm overwrite and save; restart the application, confirm Load and select
   the file. Check the shared plot, guest history, reports and exact EUR quote.
3. Retire a plot with completed/cancelled history and save/load again. Check the
   archive through guest history and reject reuse of that plot ID.
4. Save a search-created booking and verify required facilities still apply to
   later removal/reassignment. Check preserved quote after a move.
5. Try Load/Reset without confirmation. Confirm Load of a truncated COPY of a
   save; expect rejection with the current records intact.
6. Confirm Reset, inspect empty forms/reports, then load the saved file again.
   Check that old previews are disabled and numeric creation continues correctly.

## Validation and limits

Fifteen snapshot/session tests cover empty/Unicode records, shared graph identity,
all booking links, cancelled overlaps/completed history, archives/retired IDs,
search criteria and quotes, relationship order, ID continuation, overwrite,
failed-write cleanup, reset/load isolation, version/count/size/integrity errors,
unknown references, invalid memberships, orphan plots, overlap and date errors.
Four additional real JavaFX tests cover save/reset/load/rebinding, confirmations,
invalid-file preservation, overwrite and clearing previews. Step 9 suite: 148; current Step 10 suite: 152.
Local Java 17 compilation and an executable persistence smoke test passed; full
Maven verification and the Data-tab screenshot run in GitHub Actions. New Windows
manual checks for Steps 7–9 remain outstanding. Step 10 integration/documentation
and demonstration preparation is documented in FINAL_VERIFICATION.md.

Executed evidence: [CI run 37457418682](https://github.com/Artem360/campsite-management-system/actions/runs/37457418682) passed 148 tests with zero failures/errors/skips. The generated Data-tab image was inspected.
This validates Linux CI; native Windows file chooser/atomic overwrite manual checks remain outstanding.


Step 10 adds cross-feature lifecycle coverage and a Windows CI snapshot job.
See FINAL_VERIFICATION.md for executed platform results and DEMONSTRATION.md for
the save/reset/restart/load rehearsal. Native Windows chooser/keyboard checks
remain manual; the platform job exercises model/file operations only.


## Saving prepared demo data

Load demo data in Data creates a fresh fictional dataset after session replacement
confirmation. Save it with the ordinary snapshot operation; the format and
validation are unchanged. Loading a saved demo keeps its dates, while Load demo
data regenerates date-relative examples. Reset and demo loading leave files
intact. BookingSession.loadDemo(false) does nothing; true builds before replacing.
See DEMO_DATA.md. The current suite defines 163 tests; Windows runs the 25-test
snapshot/lifecycle/demo subset.
