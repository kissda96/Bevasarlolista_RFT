# Követelményspecifikáció – CartFlow

## 1. Projekt célja
A **CartFlow** egy böngészőből elérhető, többfelhasználós közös bevásárlólista-kezelő webalkalmazás. Célja, hogy háztartások, baráti társaságok vagy kisebb csapatok valós időhöz közeli szinkronban tudják vezetni a beszerzendő tételeket, elkerülve a duplikált vásárlásokat és a papíralapú listák hiányosságait.

## 2. Funkcionális követelmények

### F1 – Felhasználókezelés és hitelesítés
* **F1.1 Regisztráció:** Új felhasználó létrehozása egyedi felhasználónévvel és jelszóval.
* **F1.2 Bejelentkezés / Kijelentkezés:** Munkamenet-alapú (`JSESSIONID`) hitelesítés. Védett végpontok csak bejelentkezett felhasználók számára érhetők el.

### F2 – Bevásárlólisták kezelése
* **F2.1 Lista létrehozása:** Bejelentkezett felhasználó új bevásárlólistát hozhat létre név megadásával; a létrehozó automatikusan tulajdonos (`OWNER`) jogosultságot kap.
* **F2.2 Saját és megosztott listák megtekintése:** A felhasználó listázhatja az összes olyan bevásárlólistát, amelynek tulajdonosa vagy meghívott tagja (`MEMBER`).
* **F2.3 Tagok meghívása:** A lista tulajdonosa (`OWNER`) meglévő felhasználókat adhat hozzá a listához tagként (`MEMBER`).
* **F2.4 Lista archiválása:** A lista tulajdonosa (`OWNER`) lezárhatja/archiválhatja a listát (`ARCHIVED` státusz), amely után a tételek már nem módosíthatók.
* **F2.5 Lista törlése:** A lista tulajdonosa (`OWNER`) véglegesen törölheti a listát a hozzá tartozó tételekkel együtt.

### F3 – Listatételek kezelése
* **F3.1 Tétel hozzáadása és összevonása:** A lista tulajdonosa vagy tagja új tételt adhat az `ACTIVE` státuszú listához (név, mennyiség, mértékegység, kategória, becsült egységár). Azonos nevű és mértékegységű, még nem megvásárolt tétel esetén a rendszer összeadja a mennyiségeket.
* **F3.2 Megvásárolt állapot váltása:** A tételek állapota egy kattintással átállítható (`purchased: true/false`), amely dinamikusan frissíti a hátralévő becsült végösszeget.
* **F3.3 Tétel törlése:** A lista tagjai eltávolíthatják a tévesen felvitt tételeket.

## 3. Nem-funkcionális követelmények
* **Biztonság:** Jelszavak tárolása kizárólag BCrypt hash-elt formában; jogosultság-ellenőrzés minden API hívásnál (`OWNER` vs. `MEMBER` szerepkörök).
* **Hordozhatóság:** A teljes alkalmazás és a PostgreSQL adatbázis Docker és Docker Compose segítségével egyetlen paranccsal indítható.
* **Adatintegritás:** Tranzakciós adatbázis-kezelés, relációs kényszerek és bemeneti adatok szerveroldali validációja (`Bean Validation`).
* **Felhasználói élmény:** Reszponzív, mobilbarát webes felület (Bootstrap 5), amely a boltban telefonról is kényelmesen használható.