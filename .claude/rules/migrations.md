---
paths:
  - "mmaw-be/**/db/migration/**"
---

# Migrations

- Make every schema change through a Flyway migration, so all environments can
  be rebuilt from history.
- Treat a versioned migration as immutable once it may have run outside your
  own disposable database: an edit breaks checksum validation and lets schemas
  diverge. If unsure, assume it has run and add a new one.
- Edit repeatable migrations (`R__`) in place: Flyway reapplies them on change.
