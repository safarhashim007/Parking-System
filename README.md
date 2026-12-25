# EZPark

A parking management application for a small mall lot, written in core Java. It has a Swing desktop interface and a menu-driven console mode, and keeps its records in a local SQLite database so nothing is lost when the program closes.

## The problem

Paper registers at a busy lot lead to double-allocated slots, billing disputes and no audit trail. EZPark allocates slots automatically, issues a ticket at entry, calculates the bill at exit, and records every completed transaction.

## Screenshots

| Dashboard | Monthly passes | Admin reports |
|---|---|---|
| ![Dashboard](assets/screenshots/dashboard.png) | ![Monthly passes](assets/screenshots/monthly-passes.png) | ![Admin reports](assets/screenshots/admin-reports.png) |

## Features

- Park two-wheelers and four-wheelers with automatic slot allocation (10 two-wheeler slots, 5 four-wheeler slots)
- Ticket generation with ticket ID, slot number and entry time
- Checkout with automatic billing based on time parked
- Live slot availability on the dashboard
- Search active vehicles by owner name (case-insensitive, partial match)
- Monthly passes: a vehicle with an unexpired pass is billed Rs. 0
- Admin report with total, today's and this month's revenue, plus the number of completed transactions
- Active tickets survive a restart: they are reloaded from the database and their slots are marked occupied again
- Console mode with the same parking and checkout logic

## Parking rates

| Vehicle | First hour | Each additional hour |
|---|---|---|
| Two-wheeler | Rs. 10 | Rs. 5 |
| Four-wheeler | Rs. 20 | Rs. 10 |

Billing uses elapsed whole minutes, rounds up to hours, and charges at least one hour. Monthly-pass vehicles are charged nothing.

## Requirements

- JDK 17 or newer
- Maven 3.9+ (downloads SQLite JDBC and test dependencies automatically)

## Build and run

From the project root:

```bash
mvn test
```

Desktop app:

```bash
mvn compile exec:java -Dexec.mainClass=ParkingApp
```

Console version:

```bash
mvn compile exec:java -Dexec.mainClass=Main
```

The same Maven commands work on Windows, macOS and Linux.

The database file `parking.db` is created in the directory you run the program from. Back up this file before resetting or replacing it.

## Using the desktop app

The window has six tabs:

| Tab | Purpose |
|---|---|
| Dashboard | Slot availability and summary figures |
| Park Vehicle | Enter vehicle number, owner and type, then allocate a slot and create a ticket |
| Checkout | Enter a vehicle number to close the ticket and see the bill |
| Active Vehicles | List all parked vehicles, or search by owner name |
| Monthly Passes | Register or renew a pass with an expiry date |
| Admin Reports | Revenue totals and transaction count, with a refresh button |

A vehicle number is stored in upper case, and a vehicle that is already parked cannot be parked again.

## Project structure

```
src/
  Main.java             Console menu
  ParkingApp.java       Swing desktop interface
  ParkingLot.java       Slot allocation, ticketing and checkout rules
  ParkingDatabase.java  SQLite persistence through JDBC
  Ticket.java           Ticket data and charge calculation
  Vehicle.java          Abstract base class
  TwoWheeler.java       Rates for two-wheelers
  FourWheeler.java      Rates for four-wheelers
  RevenueReport.java    Record holding the admin report figures
tests/                  JUnit billing and slot allocation tests
pom.xml                 Maven build and dependencies
assets/screenshots/     Images used in this README
```

## Design notes

- **Object-oriented model.** `Vehicle` is abstract. `TwoWheeler` and `FourWheeler` extend it and supply their own rates, so `Ticket` calculates a bill without checking the vehicle type.
- **Persistence.** `ParkingDatabase` holds three tables: `active_tickets`, `transactions` and `monthly_passes`. Queries with user-supplied values use `PreparedStatement`. Checkout moves a ticket from `active_tickets` to `transactions` in one transaction, with rollback on failure.
- **Separation.** `ParkingLot` owns the rules and in-memory slot state. Both `Main` and `ParkingApp` use it, so the console and the desktop app behave the same way.

## Known limitations

- Single user on a single machine. There is no locking, so two instances sharing one `parking.db` can conflict.
- Slot counts and rates are constants in the source, not configuration.
- Automated tests cover billing and basic slot allocation with isolated temporary databases; GUI and concurrent access are not tested.
- No login or roles for the admin report.
- Reports cannot be exported.

## Possible next steps

- Configurable capacity and rates
- Admin login
- CSV or PDF export of reports

## Author

Safar Hashim
