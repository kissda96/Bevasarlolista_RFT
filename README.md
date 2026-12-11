# CartFlow – Közös bevásárlólista-kezelő webalkalmazás

A **CartFlow** egy háromfős csapat által fejlesztett, többfelhasználós közös bevásárlólista-kezelő webalkalmazás Spring Boot és PostgreSQL alapokon.

## Technológiai stack
* **Backend:** Java 21, Spring Boot 3 (Web, Data JPA, Security, Validation)
* **Adatbázis:** PostgreSQL 16
* **Frontend:** HTML5, Bootstrap 5, Vanilla JavaScript
* **Konténerizáció:** Docker & Docker Compose
* **Tesztelés & CI:** JUnit 5, Testcontainers, Playwright, GitHub Actions

## Telepítés és indítás Dockerrel (ajánlott)

### Előfeltételek
* Telepített **Docker Desktop** (vagy Docker Engine + Docker Compose v2)
* Szabad `8080`-as (alkalmazás) és `5432`-es (adatbázis) portok

### Lépések
1. Klónozd a repozitóriumot és lépj be a projekt mappájába:

       git clone https://github.com/kissda96/Bevasarlolista_RFT.git
       cd Bevasarlolista_RFT

2. Indítsd el az alkalmazást és a PostgreSQL adatbázist egyetlen paranccsal:

       docker compose up --build -d

3. Nyisd meg a böngészőben az alkalmazást:
    * **Webes felület:** `http://localhost:8080`

4. A konténerek leállítása:

       docker compose down

*(Megjegyzés: Az adatbázis adatai a `postgres_data` nevű Docker volume-ban tárolódnak, így újraindítás után is megmaradnak. A teljes adatbázis törléséhez használd a `docker compose down -v` parancsot.)*

## Helyi fejlesztői indítás (Docker nélkül)
Ha csak az adatbázist futtatod konténerben, a backendet pedig IntelliJ IDEA-ból indítod:
1. Indítsd el csak az adatbázis konténert: `docker compose up -d db`
2. Indítsd el a `CartflowApplication` osztályt az IDE-ből (`http://localhost:8080`).

## Tesztek futtatása

    ./mvnw test

## Dokumentáció
* [Követelményspecifikáció](docs/requirements.md)
* [Architektúra döntési feljegyzés (ADR-001)](docs/adr/001-monolith-architecture.md)
* [Use Case diagram](docs/use-case-diagram.md)
* [Class diagram](docs/class-diagram.md)
* [ERD és adatmodell](docs/design.md)
* [REST API-szerződés](docs/api.md)