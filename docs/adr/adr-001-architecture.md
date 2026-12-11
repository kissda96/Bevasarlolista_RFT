# ADR-001: Moduláris monolit architektúra, PostgreSQL és szerepkör-alapú jogosultságkezelés választása

* **Státusz:** Elfogadva
* **Dátum:** 2026-12-07
* **Készítette:** 1. csapattag (Backend Core, Security, Adatbázis & Docker)

## 1. Kontextus és probléma
A **CartFlow** egy közös bevásárlólista-kezelő webalkalmazás, amelyet egy 3 fős fejlesztőcsapat készít egyetemi szoftverfejlesztési projekt keretében. A rendszernek támogatnia kell a felhasználói regisztrációt és bejelentkezést, a bevásárlólisták létrehozását és megosztását több felhasználó között, a tételek mennyiségi összevonását, valamint az eltérő jogosultsági szintek (tulajdonos vs. meghívott tag) szigorú érvényesítését.

A technológiai döntések meghozatalakor figyelembe kellett venni a csapat létszámát, a rendelkezésre álló fejlesztési időt, valamint a CI/CD, tesztelhetőség és konténerizáció (Docker) iránti elvárásokat.

## 2. Meghozott döntések

### A) Moduláris monolit architektúra (Spring Boot 3 / Java 21)
* **Döntés:** Egyetlen, rétegzett Spring Boot alkalmazásként (*Controller → Service → Repository → Domain*) valósítjuk meg a rendszert, amely egyszerre szolgálja ki a REST API végpontokat és a statikus HTML/JS frontend felületet.
* **Indoklás:** A 3 fős csapat számára a mikroszolgáltatás-alapú (microservice) felépítés aránytalanul nagy üzemeltetési, hálózati és szinkronizációs többletterhet jelentene. A moduláris monolit gyors helyi fejlesztést, egyszerű Docker Compose csomagolást és determinisztikus integrációs tesztelést tesz lehetővé.

### B) Relációs adatbázis (PostgreSQL 16)
* **Döntés:** Perzisztens adattárolásra PostgreSQL adatbázist használunk Spring Data JPA / Hibernate réteggel, konténerizált környezetben.
* **Indoklás:** A felhasználók, a bevásárlólisták (tulajdonosi és N:M tagsági kapcsolatok) és a listatételek erősen relációs szerkezetűek. A PostgreSQL garantálja az ACID tranzakciókat (például azonos nevű tételek párhuzamos összevonásakor) és a külső kulcsos integritást, emellett Testcontainers segítségével valódi adatbázis-környezetben tesztelhető.

### C) Állapotmentes/Session-alapú hitelesítés és szerepkör-alapú jogosultságkezelés (Spring Security)
* **Döntés:** A jelszavakat BCrypt algoritmussal hashelve tároljuk. A jogosultságokat üzleti rétegben (`ShoppingListService`) érvényesítjük:
    * **OWNER (Tulajdonos):** Új tagok meghívása, lista archiválása, lista végleges törlése, valamint minden tagi művelet.
    * **MEMBER (Tag):** Tételek hozzáadása, mennyiség módosítása, megvásároltnak jelölése és tétel törlése.

## 3. Alternatívák és elvetésük oka
* **Mikroszolgáltatás-architektúra:** Elvetve a túlzott komplexitás, az elosztott tranzakciókezelés és a 3 fős csapatkapacitás miatt.
* **NoSQL adatbázis (pl. MongoDB):** Elvetve, mivel a lista-tagságok és a jogosultsági ellenőrzések relációs lekérdezésekkel tisztábban és biztonságosabban kezelhetők.
* **Különálló SPA keretrendszer (React/Angular) külön konténerben:** Elvetve, hogy ne kelljen külön CORS konfigurációt és két külön build pipeline-t fenntartani; a Vanilla JS + Bootstrap megoldás könnyűsúlyú és Playwrighttal kiválóan tesztelhető.

## 4. Következmények
* **Pozitív:** Gyors onboarding az új csapattagoknak (`docker compose up --build`), egységes Maven build és CI pipeline, magas tesztlefedettség.
* **Kockázatok / Kötöttségek:** Nagyobb terhelés esetén az alkalmazás csak egyben skálázható horizontálisan, ami jelen projekt léptékében nem jelent korlátot.