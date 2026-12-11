# Wireframe – CartFlow

## 1. Cél

A wireframe az alkalmazás jelenlegi webes felületének egyszerű, alacsony részletességű (low-fidelity) vázlata. Nem végleges grafikai terv, hanem a képernyők szerkezetét, fő elemeit és azok elhelyezkedését mutatja be.

## 2. Bejelentkezés és regisztráció

**Fő elemek:**
- Felhasználónév mező.
- Jelszó mező.
- Belépés gomb.
- Regisztráció gomb.
- Hibaüzenet megjelenítésére szolgáló terület.

## 3. Fő alkalmazásnézet – lista kiválasztása

**Fő elemek:**
- Felső navigációs sáv a bejelentkezett felhasználó nevével.
- Kijelentkezés gomb.
- Bal oldali panel a felhasználó számára elérhető listákkal.
- Új lista neve mező és létrehozó gomb.
- Jobb oldali üres állapot, amíg nincs kiválasztott lista.

## 4. Bevásárlólista részletei

**Fő elemek:**
- Lista neve és állapota (aktív/archivált).
- Archiválás gomb (csak a tulajdonosnak, aktív listánál).
- Tulajdonos és tagok felsorolása.
- Tag hozzáadására szolgáló mező (csak a tulajdonosnak, aktív listánál).
- Termékfelvételi űrlap.
- Kategóriaszűrő.
- Terméklista jelölőnégyzetekkel és törlés gombokkal.
- Hátralévő becsült összeg.

## 5. Archivált lista állapota

Archivált listánál a tételek megtekinthetők, de a módosító műveletek le vannak tiltva vagy el vannak rejtve.

## 6. Képernyők közötti navigáció

```mermaid
flowchart LR
    A[Bejelentkezés / Regisztráció] --> B[Fő nézet]
    B --> C[Lista kiválasztása]
    C --> D[Lista részletei]
    D --> E[Termék hozzáadása]
    D --> F[Termék kipipálása]
    D --> G[Termék törlése]
    D --> H[Tag hozzáadása]
    D --> I[Lista archiválása]
    B --> J[Kijelentkezés]
    J --> A
```

## 7. Megjegyzések

- A vázlatok a jelenlegi `src/main/resources/static/index.html` felépítését követik.
- A drótvázak szemléltető jellegűek, nem tartalmaznak végleges színeket, tipográfiát vagy reszponzív töréspontokat.
- A képernyőn látható példanevek és termékek illusztrációk, nem előre rögzített alkalmazásadatok.
