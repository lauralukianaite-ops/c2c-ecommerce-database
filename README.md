# Second-hand Marketplace Database

Database Management Systems (DBVS) — Lab 2

A PostgreSQL database and a Java (JDBC) console application for a
**second-hand marketplace**.

The **database** models users, items for sale, categories, favorites,
item reservations, orders with shipping methods, and reviews.

The **application** covers the main marketplace actions: browsing items
for sale, listing a new item, changing an item's price, buying an item
and cancelling an order.

## Project structure

```
├── sql/
│   ├── 01_tables.sql             # tables and integrity constraints
│   ├── 02_indexes.sql            # indexes
│   ├── 03_views.sql              # views and materialized view
│   ├── 04_triggers.sql           # triggers (business rules, derived values)
│   ├── 05_test_data.sql          # sample data + materialized view refresh
│   ├── 06_tests.sql              # integrity tests
│   └── 99_drop.sql               # drops all objects
├── app/
│   ├── Marketplace.java          # entry point, console menu
│   ├── Database.java             # driver loading and connection
│   ├── Lookups.java              # lists shown before entering an ID
│   ├── ItemService.java          # item actions
│   ├── OrderService.java         # order actions (transactions)
│   └── runMarketplace.sh         # compile and run
├── tests_output.txt
├── ERdiagram.drawio.svg      # ER model (Chen notation)
└── DBschema.drawio.svg       # relational schema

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

```sql
REFRESH MATERIALIZED VIEW mv_category_stats;
```

### Triggers
All triggers are on `order_items`, the table where a purchase happens.

| Trigger | When | Purpose |
|---|---|---|
| `trg_no_self_purchase` | BEFORE INSERT/UPDATE | a seller cannot buy their own item |
| `trg_cannot_buy_already_sold_item` | BEFORE INSERT | only available items, or items reserved for the buyer, can be bought; the item is then marked `sold` |
| `trg_no_item_change` | BEFORE UPDATE OF `item_id`, `order_id` | items already in an order cannot be moved or replaced |
| `trg_set_sold_price` | BEFORE INSERT | fills `sold_price` from the item price when not given |
| `trg_update_order_total` | AFTER INSERT / DELETE / UPDATE OF `sold_price` | recalculates the derived `orders.total_amount` |
| `trg_single_seller_per_order` | BEFORE INSERT | all items in one order must come from the same seller |

## Part 3 — Application

Console application in Java (JDBC). All user input goes through
`PreparedStatement` parameters, and every ID prompt is preceded by a list of
existing values.

| Menu action | Type | Notes |
|---|---|---|
| Browse items available to buy in a category | search | `items` + `users` join |
| List a new item for sale | insert | `RETURNING item_id` shows the generated ID |
| Change the price of an unsold item | update | only the item's seller can change it |
| Buy an item (create an order) | insert, **transaction** | triggers check the rules and compute price and total |
| Cancel an order and return its items to sale | update + delete, **transaction** | `ON DELETE CASCADE` removes order items and review |

The application logs in with the current OS user name, so on MIF servers it
works for any student account without code changes.

## How to run

Copy the files to a MIF server and connect:
```bash
scp sql/*.sql app/*.java app/runMarketplace.sh <user>@uosis.mif.vu.lt:~
ssh <user>@uosis.mif.vu.lt
```

Build the database (this order matters: the materialized view is created
before the data and refreshed at the end of `05_test_data.sql`; triggers are
created last, so test data represents sales made before the rules existed):
```bash
psql -h pgsql2.mif -d studentu -v ON_ERROR_STOP=1 \
  -f 99_drop.sql -f 01_tables.sql -f 02_indexes.sql \
  -f 03_views.sql -f 05_test_data.sql -f 04_triggers.sql
```

Run the integrity tests (errors are expected for negative tests):
```bash
psql -h pgsql2.mif -d studentu -a -f 06_tests.sql
```

Run the application:
```bash
chmod +x runMarketplace.sh
./runMarketplace.sh
```

Recorded results are in [`tests_output.txt`](tests_output.txt).

## Tech stack
PostgreSQL · PL/pgSQL · Java (JDBC) · draw.io
