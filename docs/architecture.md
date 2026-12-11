# Rendszerarchitektúra – CartFlow

## 1. Architektúra áttekintése
A **CartFlow** alkalmazás egy **rétegzett monolitikus (Layered Monolith)** architektúrára épül, amely egyetlen Spring Boot backend alkalmazásban fogja össze a REST API végpontokat, az üzleti logikát, az adatbázis-kezelést és a statikus webes felhasználói felületet (HTML/Bootstrap/JS).

A választás részletes indoklását az [ADR-001 dokumentum](adr/001-monolith-architecture.md) tartalmazza.

## 2. Rétegek felépítése

### Prezentációs réteg (Frontend & REST API)
* **Statikus kliens:** Böngészőben futó HTML5, Bootstrap 5 és Vanilla JavaScript felület (`src/main/resources/static`), amely aszinkron `fetch` hívásokkal kommunikál a szerverrel.
* **Controller réteg (`controller` csomag):** Fogadja a HTTP kéréseket, validálja a bemeneti DTO-kat (`@Valid`), és JSON formátumban adja vissza az eredményt vagy a megfelelő HTTP hibakódokat.

### Üzleti logika réteg (`service` csomag)
* Tartalmazza az alkalmazás teljes üzleti szabályrendszerét és jogosultságkezelését (pl. csak a lista tulajdonosa törölhet, archiválhat vagy hívhat meg új tagot; azonos nevű és mértékegységű tételek mennyiségének összevonása; archivált listák írásvédelme).
* Tranzakciós határokat biztosít (`@Transactional`).

### Perzisztencia réteg (`repository` & `entity` csomag)
* **Spring Data JPA / Hibernate** segítségével képezi le az objektumorientált entitásokat (`User`, `ShoppingList`, `ListItem`) relációs adatbázis-táblákra.
* **PostgreSQL 16** adatbázis-szerver biztosítja az adatok tartós és konzisztens tárolását.

### Biztonsági réteg (`security` csomag)
* **Spring Security** alapú hitelesítés és munkamenet-kezelés (`JSESSIONID`).
* A jelszavakat kizárólag **BCrypt** hash-elt formában tárolja.

## 3. Konténerizáció és futtatási környezet
A rendszer két Docker konténerből áll, amelyeket a `docker-compose.yml` hangol össze egy közös belső hálózaton:
1. **`app` konténer:** Java 21 futtatókörnyezetben futó Spring Boot alkalmazás (`8080`-as port).
2. **`db` konténer:** PostgreSQL 16 adatbázis-szerver (`5432`-es port), amelynek adatai a `postgres_data` Docker volume-ban tárolódnak.

## 4. Kapcsolódó tervezési dokumentumok
* [Architektúra döntési feljegyzés (ADR-001)](adr/001-monolith-architecture.md)
* [ERD és adatmodell](design.md)
* [REST API-szerződés](api.md)
* [Use Case diagram](use-case-diagram.md)
* [Class diagram](class-diagram.md)
* [User Flow és Wireframe](user-flow.md)