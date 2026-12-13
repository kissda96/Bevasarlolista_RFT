package hu.nye.cartflow.service;

import hu.nye.cartflow.dto.ItemRequest;
import hu.nye.cartflow.model.ShoppingList;
import hu.nye.cartflow.model.User;
import hu.nye.cartflow.repository.ShoppingListRepository;
import hu.nye.cartflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Transactional
class ShoppingListIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private ShoppingListService shoppingListService;

    @Autowired
    private ShoppingListRepository shoppingListRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        shoppingListRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldPersistAndDeleteShoppingListWithItemsInRealPostgres() {
        // 1. Felhasználó mentése valódi PostgreSQL adatbázisba
        User owner = userRepository.save(new User("test_owner", "$2a$10$dummyHashedPasswordForIntegrationTest"));

        // 2. Bevásárlólista létrehozása a Service rétegen keresztül
        ShoppingList list = shoppingListService.createList("Hétvégi nagybevásárlás", owner.getUsername());

        // 3. Tétel hozzáadása a listához
        ItemRequest itemReq = new ItemRequest(
                "Tej",
                new BigDecimal("2"),
                "l",
                "Tejtermék",
                new BigDecimal("450")
        );
        ShoppingList updated = shoppingListService.addItem(list.getId(), itemReq, owner.getUsername());

        // Ellenőrzés: adatok ténylegesen bekerültek a PostgreSQL-be
        assertThat(postgres.isRunning()).isTrue();
        Optional<ShoppingList> savedList = shoppingListRepository.findById(updated.getId());
        assertThat(savedList).isPresent();
        assertThat(savedList.get().getName()).isEqualTo("Hétvégi nagybevásárlás");
        assertThat(savedList.get().getItems()).hasSize(1);
        assertThat(savedList.get().getItems().get(0).getName()).isEqualTo("Tej");

        // 4. Lista törlése a Service-en keresztül és törlés ellenőrzése
        Long listId = updated.getId();
        shoppingListService.deleteList(listId, owner.getUsername());
        shoppingListRepository.flush();

        assertThat(shoppingListRepository.findById(listId)).isEmpty();
    }
}