package hu.nye.cartflow.service;

import hu.nye.cartflow.dto.ItemRequest;
import hu.nye.cartflow.model.ShoppingList;
import hu.nye.cartflow.model.User;
import hu.nye.cartflow.repository.ShoppingListRepository;
import hu.nye.cartflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingListServiceTest {

    @Mock
    private ShoppingListRepository listRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ShoppingListService service;

    @Test
    void addItem_mergesQuantitiesWhenSameNameAndUnitExist() {
        User owner = new User("david", "hash");
        ShoppingList list = new ShoppingList("Hétvégi", owner);

        when(listRepository.findById(1L)).thenReturn(Optional.of(list));
        when(listRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.addItem(1L, new ItemRequest("Tej", new BigDecimal("2"), "liter", "Tejtermék", new BigDecimal("400")), "david");
        ShoppingList updated = service.addItem(1L, new ItemRequest("tej", new BigDecimal("1.5"), "liter", "Tejtermék", new BigDecimal("400")), "david");

        assertEquals(1, updated.getItems().size());
        assertEquals(new BigDecimal("3.5"), updated.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("1400.0"), updated.getRemainingEstimatedTotal());
    }

    @Test
    void archiveList_throwsForbiddenForNonOwner() {
        User owner = new User("david", "hash");
        ShoppingList list = new ShoppingList("Hétvégi", owner);

        when(listRepository.findById(1L)).thenReturn(Optional.of(list));

        assertThrows(ResponseStatusException.class, () -> service.archiveList(1L, "masik_user"));
    }
    @Test
    void deleteList_throwsForbiddenForNonOwner() {
        User owner = new User("david", "hash");
        ShoppingList list = new ShoppingList("Hétvégi", owner);

        when(listRepository.findById(1L)).thenReturn(Optional.of(list));

        assertThrows(ResponseStatusException.class, () -> service.deleteList(1L, "masik_user"));
    }

}