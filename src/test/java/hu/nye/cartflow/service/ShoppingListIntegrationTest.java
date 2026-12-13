package hu.nye.cartflow.service;

import hu.nye.cartflow.model.ListItem;
import hu.nye.cartflow.model.ListStatus;
import hu.nye.cartflow.model.ShoppingList;
import hu.nye.cartflow.model.User;
import hu.nye.cartflow.repository.ListItemRepository;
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
    private UserRepository userRepository;

    @Autowired
    private ShoppingListRepository shoppingListRepository;

    @Autowired
    private ListItemRepository listItemRepository;

    @BeforeEach
    void setUp() {
        listItemRepository.deleteAll();
        shoppingListRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldPersistAndDeleteShoppingListWithItemsInRealPostgres() {
        // 1. Felhasználó mentése valódi PostgreSQL adatbázisba
        User owner = new User();
        owner.setUsername("test_owner");
        owner.setPasswordHash("$2a$10$dummyHashedPasswordForIntegrationTest");
        owner = userRepository.save(owner);

        // 2. Bevásárlólista létrehozása és mentése
        ShoppingList list = new ShoppingList();
        list.setName("Hétvégi nagybevásárlás");
        list.setStatus(ListStatus.ACTIVE);
        list.setOwner(owner);
        list = shoppingListRepository.save(list);

        // 3. Tétel hozzáadása a listához
        ListItem item = new ListItem(
                list,
                "Tej",
                new BigDecimal("2"),
                "l",
                "Tejtermék",
                new BigDecimal("450")
        );
        list.getItems().add(item);
        list = shoppingListRepository.save(list);

        // Ellenőrzés: adatok ténylegesen bekerültek a PostgreSQL-be
        assertThat(postgres.isRunning()).isTrue();
        Optional<ShoppingList> savedList = shoppingListRepository.findById(list.getId());
        assertThat(savedList).isPresent();
        assertThat(savedList.get().getName()).isEqualTo("Hétvégi nagybevásárlás");
        assertThat(savedList.get().getItems()).hasSize(1);

        // 4. Lista törlése és kaszkádolt törlés ellenőrzése
        Long listId = list.getId();
        shoppingListRepository.delete(savedList.get());
        shoppingListRepository.flush();

        assertThat(shoppingListRepository.findById(listId)).isEmpty();
        assertThat(listItemRepository.findAll()).isEmpty();
    }
}