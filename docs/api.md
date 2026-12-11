# API-szerződés (REST API) – CartFlow

* **Alap URL:** `http://localhost:8080`
* **Adatformátum:** `application/json` (UTF-8)
* **Hitelesítés:** Session-alapú (`JSESSIONID` süti) vagy HTTP Basic Auth. A `/api/auth/**` végpontok publikusak, minden más `/api/**` végpont hitelesített felhasználót igényel (`401 Unauthorized`).

---

## 1. Hitelesítés (`/api/auth`)

### Új felhasználó regisztrációja
* **Végpont:** `POST /api/auth/register`
* **Jogosultság:** Publikus
* **Kérés törzs (JSON):**

      {
        "username": "david",
        "password": "TitkosJelszo123"
      }

* **Válaszok:**
    * `201 Created` – Sikeres regisztráció (`{"id": 1, "username": "david"}`)
    * `400 Bad Request` – Hiányzó vagy túl rövid felhasználónév/jelszó
    * `409 Conflict` – A felhasználónév már foglalt

### Bejelentkezés
* **Végpont:** `POST /api/auth/login`
* **Jogosultság:** Publikus
* **Kérés törzs (JSON):**

      {
        "username": "david",
        "password": "TitkosJelszo123"
      }

* **Válaszok:**
    * `200 OK` – Sikeres belépés, session süti beállítva
    * `401 Unauthorized` – Hibás felhasználónév vagy jelszó

---

## 2. Bevásárlólisták kezelése (`/api/lists`)

### Saját és megosztott listák lekérdezése
* **Végpont:** `GET /api/lists`
* **Jogosultság:** Bejelentkezett felhasználó (`OWNER` vagy `MEMBER`)
* **Válasz (`200 OK`):**

      [
        {
          "id": 10,
          "name": "Hétvégi nagybevásárlás",
          "status": "ACTIVE",
          "ownerUsername": "david",
          "memberCount": 2,
          "remainingEstimatedTotal": 4850.00,
          "items": []
        }
      ]

### Új bevásárlólista létrehozása
* **Végpont:** `POST /api/lists`
* **Jogosultság:** Bejelentkezett felhasználó (automatikusan `OWNER` lesz)
* **Kérés törzs (JSON):**

      {
        "name": "Hétvégi nagybevásárlás"
      }

* **Válaszok:**
    * `201 Created` – Létrehozott lista adatai
    * `400 Bad Request` – Üres listanév

### Tag meghívása a listához
* **Végpont:** `POST /api/lists/{listId}/members`
* **Jogosultság:** Kizárólag a lista tulajdonosa (`OWNER`)
* **Kérés törzs (JSON):**

      {
        "username": "csapattars1"
      }

* **Válaszok:**
    * `200 OK` – Tag sikeresen hozzáadva
    * `403 Forbidden` – Nem a lista tulajdonosa próbál tagot hozzáadni
    * `404 Not Found` – A lista vagy a meghívott felhasználó nem létezik

### Lista archiválása
* **Végpont:** `PATCH /api/lists/{listId}/archive`
* **Jogosultság:** Kizárólag a lista tulajdonosa (`OWNER`)
* **Válaszok:**
    * `200 OK` – A lista státusza `ARCHIVED`-ra vált (tovább nem módosítható)
    * `403 Forbidden` – Jogosulatlan művelet

### Lista végleges törlése
* **Végpont:** `DELETE /api/lists/{listId}`
* **Jogosultság:** Kizárólag a lista tulajdonosa (`OWNER`)
* **Válaszok:**
    * `204 No Content` – Lista és a hozzá tartozó tételek törölve
    * `403 Forbidden` – Nem tulajdonos próbálja törölni
    * `404 Not Found` – A lista nem létezik

---

## 3. Listatételek kezelése (`/api/lists/{listId}/items`)

### Tétel hozzáadása (vagy mennyiség összevonása)
* **Végpont:** `POST /api/lists/{listId}/items`
* **Jogosultság:** `OWNER` vagy `MEMBER` (csak `ACTIVE` státuszú listán)
* **Kérés törzs (JSON):**

      {
        "name": "Tej 2,8%",
        "quantity": 2,
        "unit": "l",
        "category": "Tejtermék",
        "estimatedPrice": 450
      }

* **Üzleti szabály:** Ha a listán már szerepel azonos nevű és mértékegységű, még nem megvásárolt tétel, a rendszer nem hoz létre duplikátumot, hanem összeadja a mennyiségeket.
* **Válaszok:**
    * `200 OK` / `201 Created` – Frissített lista tételekkel
    * `400 Bad Request` – Archivált lista módosítása vagy érvénytelen mennyiség (`<= 0`)
    * `403 Forbidden` – A felhasználó nem tagja a listának

### Tétel megvásároltnak jelölése / visszavonása
* **Végpont:** `PATCH /api/lists/{listId}/items/{itemId}/toggle`
* **Jogosultság:** `OWNER` vagy `MEMBER` (csak `ACTIVE` státuszú listán)
* **Válaszok:**
    * `200 OK` – A tétel `purchased` állapota megfordul (`true` ↔ `false`), a hátralévő becsült végösszeg újraszámolódik
    * `403 Forbidden` – Jogosulatlan hozzáférés
    * `404 Not Found` – Tétel vagy lista nem található

### Tétel törlése a listáról
* **Végpont:** `DELETE /api/lists/{listId}/items/{itemId}`
* **Jogosultság:** `OWNER` vagy `MEMBER` (csak `ACTIVE` státuszú listán)
* **Válaszok:**
    * `200 OK` / `204 No Content` – Tétel eltávolítva
    * `403 Forbidden` – Jogosulatlan hozzáférés