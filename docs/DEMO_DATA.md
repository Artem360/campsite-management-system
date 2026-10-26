# Built-in demonstration records

Open **Data**, tick **I confirm replacing all current session data**, then press
**Load demo data**. This creates a fresh model with fictional records and rebuilds
all panes. It replaces the current session rather than appending/merging; save
current work first if needed. Without confirmation nothing changes. Loading demo
records again restores the original sample set with dates relative to that day.
Startup and Reset still produce an empty session.

The prepared data uses the existing custom linked model and `.cbs` snapshot
format. After loading it, use **Save current data** to keep it as a local demo
snapshot. Later Load preserves the saved dates; pressing Load demo data creates
fresh dates. Saved files are not modified/deleted by demo loading. All names,
addresses and dates of birth are fictional; contacts use `@example.invalid`.

## Ready entities

There are 3 campsites, 6 areas, 6 guests, 8 distinct active plots/dwellings,
1 retired plot and 6 bookings. P1 belongs to both A and B but remains one physical
plot with shared availability. Five active records are pitches and three are
static dwellings. There is no separate hotel-room category in the current model;
static dwellings provide the supplied two-person/family accommodation options.

| Campsite | Stars | Areas | Campsite facilities |
| --- | --- | --- | --- |
| Demo Lake View | 4 | A Riverside; B Family | Pool; Wi-Fi; Playground |
| Demo Forest Retreat | 3 | C Wooded; D Cabins | Wi-Fi; Hiking trails |
| Demo Budget Meadow | 2 | E Grass; F Open field | Parking |

| Plot | Site/area | Type | Power | Area m² | Capacity | Bedrooms / sleeping places | EUR/night | Plot facilities |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| P1 | Lake A and B | Pitch | No | 30 | 4 | 0 / 0 | 12.35 | Water |
| P2 | Lake A | Pitch | Yes | 40 | 6 | 0 / 0 | 18.00 | Water |
| S1 | Lake B | Static dwelling | Yes | 25 | 2 | 1 / 2 | 45.00 | Kitchenette |
| S2 | Lake B | Static dwelling | Yes | 50 | 4 | 2 / 4 | 70.00 | Kitchen; Private bathroom |
| P3 | Forest C | Pitch | Yes | 50 | 6 | 0 / 0 | 16.00 | Shade |
| S3 | Forest D | Static dwelling | Yes | 35 | 2 | 1 / 2 | 40.00 | Kitchenette |
| P4 | Meadow E | Pitch | No | 20 | 2 | 0 / 0 | 8.00 | Water |
| P5 | Meadow F | Pitch | No | 35 | 4 | 0 / 0 | 10.00 | Pet friendly |
| P0 (retired) | Lake archive | Pitch | No | 25 | 2 | 0 / 0 | 9.50 | Water |

## Guests and histories

D means the date when Load demo data was pressed. Departure is excluded.
Each guest has synthetic contact/notes and a fixed adult date of birth.

| Guest ID | Fictional guest | Booking | Plot | Dates | Status at D | Agreed EUR/night | Full stay EUR |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Alex Morgan | 1 | P1 | D+7 to D+10 | Pending | 12.35 | 37.05 |
| 2 | Jamie Taylor | 2 | S2 | D+7 to D+11 | Pending | 70.00 | 280.00 |
| 3 | Sam Rivera | 3 | P3 | D−1 to D+2 | Pending, already started | 16.00 | 48.00 |
| 4 | Casey Blake | 4 | P4 | D+5 to D+7 | Cancelled | 8.00 | 16.00 |
| 5 | Riley Jordan | 5 | S1 | D−10 to D−7 | Completed | 45.00 | 135.00 |
| 6 | Taylor Reed | 6 | retired P0 | D−20 to D−18 | Completed | 9.50 | 19.00 |

The pending system report initially contains **3 bookings, 3 registered guests,
8 party places across stays and EUR 365.05**. P1 appears in both Lake areas, but
parent totals count its booking once. Values are booked stay values, not payments.
Guest #6 demonstrates history surviving physical removal and a reserved retired ID.
Booking #1 retains a smart-search request requiring 4 stars, campsite Pool and plot
Water, with EUR 25 nightly budget and two guests.

## Five-minute demonstration

1. Load demo data and open Campsites. Inspect the three sites and their facilities;
   compare P1 in both A and B, powered P2 and two/four-person dwellings.
2. Open Guests and inspect IDs 1, 3, 4, 5 and 6 for pending/ongoing/cancelled/completed
   and archived history. Open Reports: confirm three unique bookings/EUR 365.05.
3. Open Smart search. Use arrival D+1, departure D+4, Pitch, two guests, minimum
   area 20, budget EUR 25, minimum 4 stars, required campsite Pool and plot Water.
   With power unchecked the result is P1/EUR 37.05. Require power and search
   again: P2/EUR 54.00. Book the reviewed result for a selected guest; pending
   totals become four bookings/EUR 419.05. Reset the examples by loading demo again.
4. For family accommodation use Static dwelling, four guests, two bedrooms,
   minimum 45 m², budget EUR 80, minimum 4 stars, required campsite Pool and no
   required plot facilities, on D+1 through D+4. The result is S2/EUR 210.00.
   For budget pitches use Pitch, two guests, area 20, budget EUR 10, stars 0,
   no facility/power requirements. P4 wins at EUR 8/night; cancelled #4 does not
   block its dates.
5. On a fresh demo set, select Lake P1 and Review removal plan. Booking #1 moves
   to powered P2 in A; confirmation removes P1 from both zones but preserves
   its EUR 12.35 quote. P0 remains archived. Save, confirm Reset, then Load the
   saved snapshot and verify history/quotes. To see the original set again,
   confirm Load demo data.

## Implementation and verification

`DemoData.create()` builds the complete isolated dataset using normal creation,
registration, smart-search allocation, cancellation and removal APIs. Numeric
IDs come from the existing allocation rules. `create(referenceDate)` supports
repeatable tests. `BookingSession.loadDemo(false)` keeps the old model;
`loadDemo(true)` assigns only after the new dataset is completely built.

Eight model tests cover unique/shared entities, statuses/totals, varied search,
occupied-date rejection, ready replacement and archived history, snapshot round
trip, confirmation/reload isolation and date shifting. Three real JavaFX tests
cover confirmation/rebinding, demo save/reset/load and searching/booking the
powered option. CI produces demo-data-smoke.png after the extra powered booking.
The suite defines 163 unique tests; Windows reruns the 25 snapshot/lifecycle/demo
methods as a platform-specific subset. Manual desktop verification of the new
button remains outstanding until the user reports it.


Executed verification: [Actions run 40336442395](https://github.com/Artem360/campsite-management-system/actions/runs/40336442395)
passed 163 Linux tests and the 25-method Windows subset, with zero failures,
errors or skips. The generated demo image was inspected. New button manual
Windows checking remains outstanding.
