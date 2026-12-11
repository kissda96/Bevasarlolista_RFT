# Sequence diagram – CartFlow

Az alábbi szekvenciadiagramok a **CartFlow** alkalmazás két legfontosabb üzleti folyamatát mutatják be a rétegek (Kliens → Controller → Service → Repository → PostgreSQL) közötti hívások sorrendjében.

## 1. Tétel hozzáadása és mennyiség összevonása (`POST /api/lists/{listId}/items`)

    sequenceDiagram
        actor User as Felhasználó (Böngésző)
        participant Ctrl as ShoppingListController
        participant Svc as ShoppingListService
        participant ListRepo as ShoppingListRepository
        participant ItemRepo as ListItemRepository
        database DB as PostgreSQL

        User->>Ctrl: POST /api/lists/{listId}/items (AddItemRequest JSON)
        Ctrl->>Svc: addItem(listId, request, username)
        Svc->>ListRepo: findById(listId)
        ListRepo->>DB: SELECT * FROM shopping_lists WHERE id = ?
        DB-->>ListRepo: ShoppingList entitás
        ListRepo-->>Svc: Optional<ShoppingList>

        alt Nincs jogosultsága vagy a lista ARCHIVED
            Svc-->>Ctrl: AccessDeniedException / IllegalStateException
            Ctrl-->>User: 403 Forbidden / 400 Bad Request
        else Jogosult (OWNER vagy MEMBER) és ACTIVE a lista
            Svc->>ItemRepo: findByShoppingListIdAndNameIgnoreCaseAndUnitIgnoreCaseAndPurchasedFalse(...)
            ItemRepo->>DB: SELECT * FROM list_items WHERE ...
            DB-->>ItemRepo: Meglévő tétel (ha van)

            alt Már létezik ilyen nem megvásárolt tétel
                Svc->>Svc: meglévő.quantity += request.quantity
                Svc->>ItemRepo: save(meglévőTétel)
            else Új tétel felvétele
                Svc->>ItemRepo: save(újTétel)
            end

            ItemRepo->>DB: INSERT / UPDATE list_items
            DB-->>ItemRepo: Mentett ListItem
            Svc-->>Ctrl: Frissített ShoppingListDto
            Ctrl-->>User: 201 Created / 200 OK (JSON)
        end

## 2. Bevásárlólista végleges törlése (`DELETE /api/lists/{listId}`)

    sequenceDiagram
        actor Owner as Lista tulajdonos (OWNER)
        participant Ctrl as ShoppingListController
        participant Svc as ShoppingListService
        participant ListRepo as ShoppingListRepository
        database DB as PostgreSQL

        Owner->>Ctrl: DELETE /api/lists/{listId}
        Ctrl->>Svc: deleteList(listId, username)
        Svc->>ListRepo: findById(listId)
        ListRepo->>DB: SELECT * FROM shopping_lists WHERE id = ?
        DB-->>ListRepo: ShoppingList entitás

        alt Nem a lista tulajdonosa (isOwner == false)
            Svc-->>Ctrl: AccessDeniedException
            Ctrl-->>Owner: 403 Forbidden
        else Tulajdonos (isOwner == true)
            Svc->>ListRepo: delete(shoppingList)
            ListRepo->>DB: DELETE FROM list_items / shopping_lists (Cascade)
            DB-->>ListRepo: Törlés végrehajtva
            Svc-->>Ctrl: void
            Ctrl-->>Owner: 204 No Content
        end