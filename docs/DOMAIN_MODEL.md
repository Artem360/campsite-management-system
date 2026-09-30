# Domain model: Step 2

The model describes records. Services will decide how records are registered,
searched and changed. None of these classes imports JavaFX.

## Classes and relationships

| Class | Role | Custom lists |
| --- | --- | --- |
| CampsiteSystem | Top-level storage | Campsites, guests |
| Campsite | ID, name, address, stars, contact details | Areas, facilities |
| CampingArea | Local string ID and optional description | Plots |
| Plot | Type, electricity, dimensions, capacity, nightly price, optional photo URL | Facilities, bookings |
| Guest | ID, name, date of birth, contact details, optional notes | Booking history |
| Booking | ID, guest, plot, dates, original preferences, agreed nightly price, initial status | None |
| BookingPreferences | Type, guest count, power, minimum area/bedrooms, maximum total price | None |
| Facility | One required facility name | None |

Containment runs from campsite to area to plot. There are no parent fields.
A booking refers directly to a guest and a plot. Store that same booking object
in both lists when registration is implemented; copying it could produce
conflicting histories. Constructors never insert objects into other lists.

Numeric IDs for campsites, guests and bookings must be positive. Area and plot
IDs are nonblank strings, allowing labels such as `A1` and `P12`. Automatic
numeric ID generation and local ID uniqueness checks come in Step 3.

## Field rules

- Required text must contain a non-whitespace character and is trimmed.
- Optional descriptions, notes and photo URLs default to empty strings.
- Stars range from zero to five; zero permits an unrated campsite.
- Bedrooms and beds are non-negative. Plot area is finite and positive.
- Maximum guests and requested guest count are positive.
- Guest date of birth is required and cannot be in the future.
- Prices and budgets use non-null, non-negative `BigDecimal` values.
- Requested minimum area and bedrooms can be zero, meaning no minimum.
- Static dwellings require electricity; invalid input is rejected, not changed.
- Booking references and dates are required; departure must follow arrival.

`ModelValidation` holds the few shared checks, avoiding duplicated validation
in every constructor. Each model uses private final scalar fields and getters.
The custom lists returned by getters remain mutable; future services must
control registration to prevent duplicates and inconsistent links.

## Booking values

Arrival is included and departure is excluded. A stay from June 1 to June 4
has three nights. `getTotalPrice()` multiplies the agreed nightly price by
the number of nights. For example, three nights at 12.35 cost exactly 37.05.
It uses the agreed price, not a later quote for a different plot.

Preferences are immutable so later reassignment can use the original request.
New records start with `PENDING`. `COMPLETED` and `CANCELLED` are reserved for
later services; the current model has no status transition or reassignment API.

Constructing a Booking validates its fields but does not verify availability,
membership in the system, capacity matching or budget matching. It does not
reserve the plot. Those checks must happen in the booking service in Step 4.

## Example: assembling records before services exist

```java
CampsiteSystem system = new CampsiteSystem();
Campsite campsite = new Campsite(1, "Lake View", "Sample address", 3, "Sample contact");
CampingArea area = new CampingArea("A1", "Quiet camping area");
system.getCampsites().add(campsite);
campsite.getAreas().add(area);
```

Direct list modification is useful for model tests. It is not the final
application workflow; Step 3 will introduce validated registration methods.

## Assumptions and unfinished decisions

Budget currently means maximum total stay price. Maximum guest capacity is
stored explicitly for all plots. PlotType currently distinguishes only `PITCH`
and `STATIC_DWELLING`; more specific accommodation categories can be introduced
when the assignment requires them. These are modelling choices, not confirmed
lecturer answers. Bed count does not yet derive or limit guest capacity.
Photo URLs and contact details are stored as text, without format verification.
Future booking completion, failed reassignment and price-change policies remain
open in SYSTEM_DESIGN.md. No registration, search, cancellation, persistence or
domain forms have been implemented in this step.

## Tests

DomainModelTest contains 18 tests covering shared relationships, separate system
storage, required and optional fields, star boundaries, identifiers, static
electricity, invalid dimensions/capacity, future birth dates, preferences,
invalid booking dates/references, preservation of request/price, exact totals
and the absence of registration side effects.

All 18 domain tests and the 16 original linked-list tests passed in
GitHub Actions run `36709334839` for implementation commit `e64b963`.
There were zero failures, errors or skipped tests.
