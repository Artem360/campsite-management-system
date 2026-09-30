# System design

## Purpose and current scope

The intended application manages multiple campsites. Guests request stays in a
camping area; the system automatically assigns an available matching plot.
A guest may have bookings in several campsites.

Implemented in Step 1: custom linked storage, its cursor, test definitions,
Maven build configuration and a JavaFX list demonstration.

Implemented in Step 2: the domain classes listed below, custom lists for their
relationships, constructor validation, immutable preferences, and exact booking
price calculation. The demo strings are not campsite records. Registration,
availability checks, booking operations and persistence are still planned.

## Implemented domain model

| Entity | Information |
| --- | --- |
| CampsiteSystem | List of campsites and list of guests; ID generation is planned for Step 3 |
| Campsite | Identifier, name, address, stars, contacts, facilities and camping areas |
| CampingArea | Identifier unique within its campsite, description and plots |
| Plot | Identifier, type, power, bedrooms, beds, area in square metres, capacity, facilities, nightly price, photo URL and bookings |
| Guest | Positive numeric identifier, name, date of birth, contacts, notes and booking history |
| Booking | Positive numeric identifier, guest, assigned plot, arrival, departure, preferences, status and agreed nightly price |
| BookingPreferences | Requested type, guest count, power requirement, minimum area, minimum bedrooms and budget |
| Facility | One named campsite or plot facility |

The campsite contains areas; an area contains plots; a plot contains active
booking references. The guest history refers to the same booking objects.
The model stores shared booking references. Reassignment is planned and has no
mutation API yet. Containment is one-way: campsite to area to plot. There are no
parent references to synchronize. See [Domain model](DOMAIN_MODEL.md) for current
validation rules and the boundary between records and services.

Prices use `BigDecimal` to avoid rounding errors in money calculations.
Dates use `LocalDate`. These are value types, not collection classes.

## Planned layers

1. `structures`: custom nodes, lists and cursors (implemented).
2. `model`: domain entities, field validation and value calculations (implemented).
3. `service`: validation, booking, searching, cancellation and reassignment (planned).
4. `persistence`: saving and restoring the complete system (planned).
5. `ui`: JavaFX screens that call services and display their results (planned).

The initial `App` only demonstrates the list. Business operations must not be
added to JavaFX event handlers as the system grows. No dependency-injection
framework or database is needed.

## Storage restrictions

Application records and groups of facilities must use custom linked structures.
Do not use `ArrayList`, `LinkedList`, `HashMap`, other standard collection classes
or regular arrays for system storage. Do not use JavaFX controls as the source
of truth. JavaFX child lists are used only to display controls. The launcher
argument signature is not used as a data store.

## Planned booking rules

- The guest and selected area must exist.
- Departure must be later than arrival.
- A static dwelling always has electricity.
- The requested plot type and all mandatory requirements must match.
- Static dwelling capacity must support the number of guests.
- Plot availability must be checked across all active reservations on that plot.
- Search the selected area with one cursor and choose the first matching plot
  for the initial implementation.
- Report failure without creating a booking when there is no suitable plot.
- Keep preferences and the agreed price in the booking for later reassignment
  and historical reporting.

Proposed date convention: arrival is included and departure is excluded.
Two bookings overlap when `newStart < existingEnd` and
`existingStart < newEnd`. Adjacent stays therefore do not conflict.
This convention is a design proposal rather than explicit wording in the brief.

Proposed statuses are `PENDING`, `COMPLETED` and `CANCELLED`. Define exactly when
a stay becomes completed before implementing reports. Avoid deleting completed
history when a plot is removed. Cancelled records may remain in guest history
while being removed from the plot's active reservations.

## Planned reports and navigation

- Pending bookings in one campsite, grouped by area and plot.
- Pending bookings across the system, grouped by campsite, area and plot.
- Guest lookup by identifier with pending and past bookings.
- Counts of bookings and guests, and clearly labelled monetary totals.
- GUI navigation through campsite, area, plot and booking details.

## Planned smart search

Search every campsite for a matching holiday. Filter by minimum stars and
required campsite facilities, then inspect plots for matching capacity, dates,
price and required plot facilities. A pool is a campsite facility; air
conditioning is normally a dwelling facility.

Preferred facilities can earn a simple score. Choose the highest score, then
the lowest total price, then the first encountered result for a stable tie.
Fixed requested dates are the initial proposal. The brief permits a suitable
design for this feature; flexible dates can be considered later.

## Planned plot removal

Pending bookings must be considered for reassignment to suitable plots in any
area of the same campsite. Preserve dates, guests and original preferences.
Plan the entire reassignment before changing the stored system. Tentative
assignments must be checked against each other as well as existing bookings.

Proposed failure policy: do not remove the plot if any booking cannot be moved;
show the affected bookings. This policy needs lecturer confirmation because
the brief does not define the failure case. A simple greedy plan may miss a
valid combination; document that limitation or improve the search when this
feature is implemented.

## Planned persistence and reset

Save all entities, histories, preferences, prices, relationships and identifier
counters. Restore a complete temporary system and validate it before replacing
the current system. An invalid file must not destroy currently loaded data.
The file format will be chosen when this feature is implemented; no database
is required. Reset should ask for confirmation and clear all application data.

## Decisions still needed

| Question | Proposed approach, subject to confirmation |
| --- | --- |
| Is budget per night or for the whole stay? | Use total stay budget and label it explicitly |
| How is an empty pitch's guest capacity defined? | Add a maximum guest count to each plot |
| How is a past/completed booking determined? | Define the date or explicit completion rule before reports |
| What if some bookings cannot be reassigned? | Block removal and preserve all current assignments |
| How should a moved booking's price change? | Preserve the agreed price; confirm with the lecturer |

## Brief inconsistencies

The brief contains an unrelated vaccination sentence and repeated instructions
about obfuscation. They conflict with the campsite scope and understandable
coursework code. They are not treated as system features. Ask the lecturer for
clarification if needed; keep implementation readable and relevant.
