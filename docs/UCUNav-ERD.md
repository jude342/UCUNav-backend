# UCUNav Database ERD

This ERD documents the table definitions in the supplied `ucunav_db.sql`. It excludes row data. Solid crow's-foot relationships are declared foreign keys; dashed relationships are logical links inferred from polymorphic fields or the activity audit trail, not direct foreign keys enforced by SQL.

![Rendered UCUNav database ERD](./UCUNav-ERD.png)

Download: [PNG](./UCUNav-ERD.png) | [SVG](./UCUNav-ERD.svg)

```mermaid
%%{init: {"theme":"base", "themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#000000","primaryBorderColor":"#000000","lineColor":"#000000","secondaryColor":"#ffffff","tertiaryColor":"#ffffff","fontFamily":"Arial"}}}%%
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR identifier UK
        VARCHAR email UK
        VARCHAR password_hash
        ENUM role
        VARCHAR course
        TINYINT is_active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    ACCESSIBILITY_PREFERENCES {
        BIGINT id PK
        BIGINT user_id FK
        TINYINT prefer_accessible_pathways
        TINYINT avoid_stairs
        TINYINT prefer_ramps
        TINYINT accessible_entrances
        TIMESTAMP updated_at
    }

    ACTIVITY_LOGS {
        BIGINT id PK
        BIGINT user_id FK
        ENUM role_at_time
        VARCHAR action
        ENUM target_type
        BIGINT target_id
        TEXT details
        TIMESTAMP created_at
    }

    AI_QUERIES {
        BIGINT id PK
        BIGINT user_id FK
        TEXT question
        TEXT answer
        TIMESTAMP created_at
    }

    ANNOUNCEMENTS {
        BIGINT id PK
        VARCHAR title
        TEXT description
        DATE event_date
        TINYINT is_important
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    BUILDINGS {
        BIGINT id PK
        VARCHAR name
        VARCHAR category
        TEXT description
        DECIMAL latitude
        DECIMAL longitude
        DECIMAL map_x
        DECIMAL map_y
        TINYINT is_accessible
        TEXT accessibility_notes
        VARCHAR image_url
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    FACILITIES {
        BIGINT id PK
        BIGINT building_id FK
        VARCHAR name
        ENUM category
        TEXT description
        VARCHAR location_note
        TINYINT is_accessible
        TEXT accessibility_notes
        VARCHAR image_url
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    FAQ_ENTRIES {
        BIGINT id PK
        VARCHAR question
        TEXT answer
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    FAVORITES {
        BIGINT id PK
        BIGINT user_id FK
        ENUM target_type
        BIGINT target_id
        TIMESTAMP created_at
    }

    MAP_CALIBRATION {
        INT id PK
        DECIMAL ref1_lat
        DECIMAL ref1_lon
        DECIMAL ref1_map_x
        DECIMAL ref1_map_y
        DECIMAL ref2_lat
        DECIMAL ref2_lon
        DECIMAL ref2_map_x
        DECIMAL ref2_map_y
        DECIMAL ref3_lat
        DECIMAL ref3_lon
        DECIMAL ref3_map_x
        DECIMAL ref3_map_y
        TIMESTAMP updated_at
    }

    PASSWORD_RESET_TOKENS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR token_hash
        TIMESTAMP expires_at
        TINYINT used
        TIMESTAMP created_at
        INT attempts
    }

    PATHWAYS {
        BIGINT id PK
        ENUM from_type
        BIGINT from_id
        ENUM to_type
        BIGINT to_id
        TEXT description
        TINYINT is_accessible
        ENUM status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    RECENT_SEARCHES {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR query_text
        ENUM target_type
        BIGINT target_id
        TIMESTAMP created_at
    }

    SYSTEM_SETTINGS {
        VARCHAR setting_key PK
        VARCHAR setting_value
        TIMESTAMP updated_at
    }

    WAYPOINTS {
        BIGINT id PK
        VARCHAR name
        DECIMAL latitude
        DECIMAL longitude
        DECIMAL map_x
        DECIMAL map_y
        TIMESTAMP created_at
    }

    USERS ||--o| ACCESSIBILITY_PREFERENCES : has
    USERS o|--o{ ACTIVITY_LOGS : generates
    USERS o|--o{ AI_QUERIES : submits
    USERS ||--o{ FAVORITES : saves
    USERS ||--o{ PASSWORD_RESET_TOKENS : requests
    USERS ||--o{ RECENT_SEARCHES : records
    BUILDINGS o|--o{ FACILITIES : contains
    BUILDINGS }o..o| PATHWAYS : "from/to endpoint when type is building"
    FACILITIES }o..o| PATHWAYS : "from/to endpoint when type is facility"
    WAYPOINTS }o..o| PATHWAYS : "from/to endpoint when type is waypoint"
    ACTIVITY_LOGS }o..o| PATHWAYS : "target when target_type is pathway"
    USERS }o..o{ PATHWAYS : "admin manages, via activity_logs"
```

## Relationship and constraint notes

- A user may have zero or one accessibility-preferences row. Each preferences row belongs to exactly one user.
- A building may contain zero or more facilities. A facility may have no building or belong to one building.
- A user may have many favorites, reset-token records, recent searches, activity logs, and AI query records. Activity logs and AI query rows may remain after a user is deleted because their `user_id` foreign keys use `ON DELETE SET NULL`; the other listed user-owned rows cascade on deletion.
- `map_calibration` is a singleton table constrained to `id = 1`; it has no foreign key to a building.
- `favorites.target_type/target_id`, `recent_searches.target_type/target_id`, and `pathways.from_type/from_id` and `to_type/to_id` are polymorphic references. They are not declared foreign keys in the SQL, so the database cannot ensure that those IDs point to existing records of the selected type. Their intended targets are buildings, facilities, waypoints, or pathways as allowed by each enum.
- `activity_logs.target_type/target_id` is also polymorphic and has no target foreign key.
- Pathways are logically connected to buildings, facilities, and waypoints through their `from_type/from_id` and `to_type/to_id` pairs. These associations are shown as dashed relationships in the ERD because the SQL declares no foreign keys for them.
- Administrator changes to pathways can be associated indirectly through `activity_logs.user_id` and the log's polymorphic target fields. The `pathways` table itself has no `created_by` or `updated_by` user foreign key, so the schema does not model pathway ownership or authorship directly.
- The dashed `USERS`–`PATHWAYS` line summarizes that admin-to-pathway audit trail; the actual stored relationship is `users` → `activity_logs` → `pathways` via `target_type`/`target_id`, not a direct foreign key.
- The unique constraints are on `users.identifier`, `users.email`, and the combination `favorites(user_id, target_type, target_id)`. `accessibility_preferences.user_id` is also unique.
- The SQL uses `DECIMAL(10,7)` for latitude/longitude and `DECIMAL(38,2)` for map coordinates. Map coordinates are percentages in this application.

## Schema review and recommended follow-up

These are recommendations only. No SQL or application code was changed.

1. **Align accessibility preferences with the current app.** The SQL still contains `avoid_stairs`, `prefer_ramps`, and `accessible_entrances`. If those controls have been removed from the final UI, treat these columns as legacy and align the database, entity, and API with the preferences the app actually supports before removing or repurposing them.
2. **Improve integrity for polymorphic references.** Validate target type and ID in the application when saving favorites, recent searches, and pathways. For stronger database enforcement, consider a shared campus-location table referenced by these records; separate ordinary foreign keys cannot safely enforce the current type-plus-ID pattern.
3. **Normalize calibration if it needs to grow.** The current table stores exactly three reference pairs and does not identify which buildings were used. If calibration expands to more control points or needs auditable building references, introduce a `map_calibration_points` table with a calibration foreign key, optional building foreign key, sequence number, GPS coordinates, and map coordinates. Keep the current singleton design if three points remain sufficient.
4. **Right-size map-coordinate columns.** If all map positions are percentages from 0 to 100, `DECIMAL(5,2)` is sufficient for `map_x` and `map_y`; the current `DECIMAL(38,2)` is much wider than needed. Confirm the allowed range and existing values before changing the column definitions.
5. **Add route/search indexes if query volume warrants them.** Composite indexes on `pathways(from_type, from_id)` and `pathways(to_type, to_id)`, and on `recent_searches(user_id, created_at)`, can support route lookup and per-user recent-search ordering.

The current bell opens the announcements screen, so a separate notifications table is not required for that behavior. Add notification and device-token tables only if the system later needs per-user read status or push delivery.
