# ERD és Adatmodell – CartFlow

## 1. Entitás-kapcsolat diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ SHOPPING_LISTS : "owns (owner_id)"
    USERS }o--o{ SHOPPING_LISTS : "participates via LIST_MEMBERS"
    SHOPPING_LISTS ||--o{ LIST_ITEMS : "contains"

    USERS {
        BIGINT id PK "Auto-increment azonosító"
        VARCHAR username UK "Egyedi felhasználónév (NOT NULL)"
        VARCHAR password_hash "BCrypt hash-elt jelszó (NOT NULL)"
    }

    SHOPPING_LISTS {
        BIGINT id PK "Auto-increment azonosító"
        VARCHAR name "Lista megnevezése (NOT NULL)"
        VARCHAR status "ACTIVE | ARCHIVED (NOT NULL)"
        TIMESTAMP created_at "Létrehozás időpontja (UTC)"
        BIGINT owner_id FK "Tulajdonos (USERS.id, NOT NULL)"
    }

    SHOPPING_LIST_MEMBERS {
        BIGINT list_id PK, FK "Lista azonosító (SHOPPING_LISTS.id)"
        BIGINT user_id PK, FK "Tag azonosító (USERS.id)"
    }

    LIST_ITEMS {
        BIGINT id PK "Auto-increment azonosító"
        VARCHAR name "Termék neve (NOT NULL)"
        NUMERIC quantity "Mennyiség, pl. 2.50 (NOT NULL)"
        VARCHAR unit "Mértékegység: db, kg, l, csomag"
        VARCHAR category "Kategória, pl. Tejtermék, Pékáru"
        BOOLEAN purchased "Megvásárolva státusz (default: false)"
        NUMERIC estimated_price "Becsült egységár / ár (Ft)"
        BIGINT shopping_list_id FK "Szülő lista (SHOPPING_LISTS.id, NOT NULL)"
    }