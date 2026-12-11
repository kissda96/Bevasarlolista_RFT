# User Flow – CartFlow

## 1. Cél és hatókör

Ez a dokumentum a CartFlow bevásárlólista-alkalmazás felhasználói folyamatát írja le. A folyamatok a projekt jelenlegi megvalósításához igazodnak.

## 2. Fő felhasználói folyamat

```mermaid
flowchart TD
    A([Alkalmazás megnyitása]) --> B{Van felhasználói fiók?}
    B -- Nincs --> C[Regisztráció]
    C --> D[Bejelentkezés]
    B -- Van --> D
    D --> E{Sikeres hitelesítés?}
    E -- Nem --> D
    E -- Igen --> F[Bevásárlólisták áttekintése]
    F --> G{Művelet kiválasztása}
    G -- Új lista --> H[Lista nevének megadása]
    H --> I[Lista létrehozása]
    I --> J[Lista megnyitása]
    G -- Meglévő lista --> J
    J --> K{Lista művelete}
    K -- Termék hozzáadása --> L[Termék adatainak megadása]
    L --> M[Termék mentése]
    M --> J
    K -- Termék megvétele --> N[Termék kipipálása]
    N --> J
    K -- Termék törlése --> O[Termék törlése]
    O --> J
    K -- Tag hozzáadása --> P[Felhasználónév megadása]
    P --> J
    K -- Archiválás --> Q[Lista archiválása]
    Q --> F
    K -- Kijelentkezés --> R([Kilépés])
```

## 3. Részletes folyamatok

### 3.1. Regisztráció

1. A felhasználó megnyitja az alkalmazást.
2. Megadja a felhasználónevét és jelszavát.
3. A **Regisztráció** gombra kattint.
4. A rendszer létrehozza a felhasználói fiókot.
5. Sikeres regisztráció után az alkalmazás automatikusan megpróbálja bejelentkeztetni a felhasználót.
6. Hiba esetén a rendszer hibaüzenetet jelenít meg (például már foglalt felhasználónév vagy érvénytelen adat).

### 3.2. Bejelentkezés

1. A felhasználó megadja a felhasználónevét és jelszavát.
2. A **Belépés** gombra kattint.
3. A rendszer ellenőrzi a hitelesítési adatokat.
4. Sikeres belépéskor megjelenik az alkalmazás fő nézete és a felhasználó bevásárlólistáinak felsorolása.
5. Sikertelen belépéskor hibaüzenet jelenik meg.

### 3.3. Bevásárlólista létrehozása és kiválasztása

1. A felhasználó megadja az új lista nevét.
2. A **+** gombbal létrehozza a listát.
3. A rendszer az új listát aktívként hozza létre, a létrehozó felhasználó pedig a tulajdonosa lesz.
4. Az új lista automatikusan kiválasztásra kerül.
5. A felhasználó a bal oldali listából később másik, számára elérhető listát is kiválaszthat.

### 3.4. Termék hozzáadása

1. A felhasználó kiválaszt egy aktív bevásárlólistát.
2. Megadja a termék nevét, mennyiségét, mértékegységét, kategóriáját és becsült egységárát.
3. A **+** gombbal menti a terméket.
4. A rendszer frissíti a lista tartalmát és a hátralévő becsült összeget.
5. Ha ugyanilyen nevű, azonos mértékegységű, még meg nem vásárolt termék már szerepel a listán, a rendszer a mennyiséget növeli, és a megadott árat frissítheti.

### 3.5. Termék megvásárlása vagy törlése

- A jelölőnégyzet bejelölésével a felhasználó megvásároltnak jelöli a terméket.
- A jelölés visszavonásával a termék ismét nem megvásárolt állapotba kerül.
- Az **X** gombbal a termék törölhető az aktív listáról.
- A kategóriaszűrővel a felhasználó szűkítheti a megjelenített termékeket.

### 3.6. Tag hozzáadása

1. A lista tulajdonosa megadja a hozzáadni kívánt felhasználónevet.
2. A **+ Tag** gombra kattint.
3. A rendszer ellenőrzi, hogy a felhasználó létezik-e, és hozzáadja a listához.
4. A tagok neve megjelenik a lista részleteinél.

A tag hozzáadása csak a lista tulajdonosának, aktív lista esetén érhető el.

### 3.7. Lista archiválása

1. A lista tulajdonosa az aktív lista nézetében az **Archiválás** gombra kattint.
2. A rendszer archiváltra állítja a lista állapotát.
3. Az archivált lista továbbra is megtekinthető, de nem módosítható.
4. Archivált listánál a termékfelvétel, a termékek jelölése és törlése, valamint a tag hozzáadása nem érhető el.

Az archiválás a jelenlegi alkalmazásban nem végleges törlés.

### 3.8. Kijelentkezés

A felhasználó a felső sávban található **Kijelentkezés** gombbal visszatér a bejelentkezési/regisztrációs nézethez.

## 4. Szerepkörök és jogosultságok

| Művelet | Tulajdonos | Tag |
|---|---:|---:|
| Lista megtekintése | Igen | Igen |
| Termék hozzáadása aktív listához | Igen | Igen |
| Termék megvásároltnak jelölése | Igen | Igen |
| Termék törlése aktív listáról | Igen | Igen |
| Tag hozzáadása | Igen | Nem |
| Lista archiválása | Igen | Nem |

A fenti műveletek aktív listára vonatkoznak. Archivált lista nem módosítható.

## 5. Folyamatvégi állapotok

- **Sikeres regisztráció és belépés:** a felhasználó eléri a fő nézetet.
- **Sikeres lista- vagy termékművelet:** a nézet a szerverről visszakapott adatok alapján frissül.
- **Sikertelen művelet:** az alkalmazás hibaüzenetet jelenít meg.
- **Archivált lista:** megtekinthető, de csak olvasható.
- **Kijelentkezés:** a felhasználó visszakerül a hitelesítési nézetbe.
