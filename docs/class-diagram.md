# Class Diagram (Domain & Service réteg) – CartFlow

```mermaid
classDiagram
    class User {
        -Long id
        -String username
        -String passwordHash
    }

    class ListStatus {
        <<enumeration>>
        ACTIVE
        ARCHIVED
    }

    class ShoppingList {
        -Long id
        -String name
        -ListStatus status
        -Instant createdAt
        +getRemainingEstimatedTotal() BigDecimal
    }

    class ListItem {
        -Long id
        -String name
        -BigDecimal quantity
        -String unit
        -String category
        -boolean purchased
        -BigDecimal estimatedPrice
    }

    class ShoppingListService {
        +getListsForUser(String username) List~ShoppingList~
        +createList(String name, String username) ShoppingList
        +addMember(Long listId, String targetUsername, String requesterUsername) ShoppingList
        +archiveList(Long listId, String requesterUsername) ShoppingList
        +deleteList(Long listId, String requesterUsername) void
        +addItem(Long listId, ItemRequest req, String requesterUsername) ShoppingList
        +toggleItem(Long listId, Long itemId, String requesterUsername) ShoppingList
        +deleteItem(Long listId, Long itemId, String requesterUsername) ShoppingList
    }

    User "1" <-- "0..*" ShoppingList : owner
    User "0..*" -- "0..*" ShoppingList : members
    ShoppingList "1" *-- "0..*" ListItem : items
    ShoppingList --> ListStatus : status
    ShoppingListService ..> ShoppingList : manages
    ShoppingListService ..> User : validates