# Second-hand Marketplace Database
 
Database Management Systems (DBVS) — Lab 2, Vilnius University MIF.
 
A PostgreSQL database for a **second-hand marketplace**: users list items for
sale, browse and favorite other users' items, reserve items, place orders with
a shipping method, and leave a review after an order.
 
## Project structure
 
```
├── docs/
│   ├── ERdiagram.drawio.svg      # ER model (Chen notation)
│   └── DBschema.drawio.svg       # relational schema
├── sql/
│   ├── 01_tables.sql             # tables and integrity constraints
│   ├── 02_indexes.sql            # indexes
│   ├── 03_views.sql              # views and materialized view
│   ├── 04_triggers.sql           # business-rule triggers
│   ├── 05_test_data.sql          # sample data
│   ├── 06_tests.sql              # integrity tests
│   └── 99_drop.sql               # drops all objects
└── app/                          # Part 3: Java (JDBC) application
```
 
## Part 1 — ER model & relational schema
 
![ER diagram](ERdiagram.drawio.svg)
 
**Entities:** User, Item, Category, Order, Shipping method, Review
 
| Relationship | Cardinality | Notes |
|---|---|---|
| Item – Category (Belongs to) | N:1 | mandatory for Item |
| User – Item (Sells) | 1:N | mandatory for Item |
| User – Item (Reserves) | 1:N | optional for both |
| User – Item (Favorites) | N:M | attribute `added_at` |
| User – Order (Buys) | 1:N | mandatory for Order |
| Order – Item (Contains) | 1:N | attribute `sold_price`, optional for Item |
| Shipping method – Order (Delivered via) | 1:N | mandatory for Order |
| Order – Review (Receives) | 1:1 | optional for Order |
 
Special attributes: composite `address`, multivalued `images`, derived `total_amount`.
 
![Relational schema](DBschema.drawio.svg)
 
The ER model maps to **9 tables in 4NF**: 1:N relationships become foreign keys,
the N:M relationship becomes the junction table `favorites`, the multivalued
attribute becomes `item_images`, and the 1:1 review is enforced with
`reviews.order_id UNIQUE`.
 
## Part 2 — Database implementation
 
### Integrity constraints
- **Primary keys** generated automatically (`GENERATED ALWAYS AS IDENTITY`)
- **CHECK** constraints using `LIKE`, `>`, `>=`, `IN`, `BETWEEN` and multi-column conditions
- **DEFAULT** values for dates, timestamps, item status and order total
- **UNIQUE**: username, email (unique index), an item can be sold only once, one review per order
- **ON DELETE**: `CASCADE` for dependent data, `RESTRICT` to protect order history
### Indexes
| Index | Type | Purpose |
|---|---|---|
| `idx_users_email` | unique | one account per email, login lookup |
| `idx_items_category` | non-unique | browsing items by category |
 
### Views
| View | Type | Shows |
|---|---|---|
| `v_active_listings` | view | items for sale with category and seller |
| `v_seller_ratings` | view | review count and average rating per seller |
| `mv_category_stats` | materialized | available items and average price per category |
 
Refresh the materialized view with:
```sql
REFRESH MATERIALIZED VIEW mv_category_stats;
```
 
### Business rules (triggers)
1. A seller cannot buy their own item.
2. Only available items, or items reserved for the buyer, can be bought.
   A purchased item is marked `sold` and its reservation is cleared.
## Part 3 — Application
 
Console application in Java (JDBC) for marketplace actions:
 
- [ ] **Search** items (e.g. by category)
- [ ] **Insert** — list a new item for sale
- [ ] **Update** — change an item's price
- [ ] **Delete** — cancel an order (transaction)
- [ ] SQL injection protection with `PreparedStatement`
## How to run
 
Connect to the database:
```
psql -h pgsql2.mif -d studentu
```
 
Build the database (from the repository root):
```
\i sql/99_drop.sql
\i sql/01_tables.sql
\i sql/02_indexes.sql
\i sql/05_test_data.sql
\i sql/03_views.sql
\i sql/04_triggers.sql
```
 
Run the integrity tests:
```
\i sql/06_tests.sql
```
 
Test data is loaded before the triggers, because it represents sales made
before the business rules were introduced. Negative tests are expected to
return `ERROR`; positive tests run inside `BEGIN … ROLLBACK`.
 
## Tech stack
PostgreSQL · PL/pgSQL · Java (JDBC) · draw.io
 
