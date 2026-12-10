# Use Case Diagram – CartFlow

```mermaid
flowchart LR
    Guest(["Nem bejelentkezett felhasználó"])
    Member(["Lista tag (MEMBER)"])
    Owner(["Lista tulajdonos (OWNER)"])

    %% Öröklődés jelzése: az Owner minden Member jogosultsággal bír
    Owner -.->|örökli| Member

    subgraph CartFlow ["CartFlow Rendszer"]
        UC1("Regisztráció")
        UC2("Bejelentkezés")
        UC3("Új bevásárlólista létrehozása")
        UC4("Saját és megosztott listák megtekintése")
        UC5("Tétel hozzáadása / mennyiség összevonása")
        UC6("Tétel megvásároltnak jelölése")
        UC7("Tétel törlése")
        UC8("Tag meghívása listához")
        UC9("Lista archiválása")
        UC10("Lista törlése")
    end

    Guest --> UC1
    Guest --> UC2

    Member --> UC3
    Member --> UC4
    Member --> UC5
    Member --> UC6
    Member --> UC7

    Owner --> UC8
    Owner --> UC9
    Owner --> UC10