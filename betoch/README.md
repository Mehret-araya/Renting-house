# Betoch Phase 3: search, distance, price badges (Aron Gebremeskel)

## Run
1. Run `sql/phase3_demo.sql` in MySQL (it makes a separate demo database).
2. Set the environment variables `BETOCH_DB_USER` and `BETOCH_DB_PASSWORD`.
3. `mvn javafx:run`
Tests: run `src/test/java/Phase3Test.java` (plain main method).

## Merging with the team
| Stand-in here | Replace with |
|---|---|
| model/Property and the 4 subclasses, HouseType | Phase 2 (Mihiret) |
| util/DBConnection, demo SQL | Phase 1 (Girmaw) |
| ui/SearchApp | Phase 1 login, which opens SearchView.fxml for tenants |

Still to add at merge: the tenant role check in SearchService (needs Phase 1's User),
and a "Request visit" button using the selected row's property id (Phase 4, Kidst).
Phase 5 (Hela) can reuse findGroupStats() for average rent per area.

## Questions your instructor may ask
- Polymorphism: PriceAnalysisService only knows the PriceEvaluator interface, so the rule can be swapped.
  getDisplayDetails() runs the subclass version for each Property.
- Encapsulation: setMonthlyRent() rejects values of 0 or less.
- Abstraction: SearchDAO hides JDBC, so the tests use a fake DAO with no database.
- Why BigDecimal: money and the exact 0.90 / 1.10 limits must not suffer floating-point error.
- Why at least 3 listings: an average of one or two homes is not a meaningful comparison.
- Which listings are averaged: all non-removed ones (rented too), but only available ones are shown.
- Distance is straight-line (Haversine), not road distance.
