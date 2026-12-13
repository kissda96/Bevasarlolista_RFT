package hu.nye.cartflow.controller;

import hu.nye.cartflow.dto.ItemRequest;
import hu.nye.cartflow.dto.ListRequest;
import hu.nye.cartflow.model.ShoppingList;
import hu.nye.cartflow.service.ShoppingListService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lists")
public class ShoppingListController {

    private final ShoppingListService service;

    public ShoppingListController(ShoppingListService service) {
        this.service = service;
    }

    @GetMapping
    public List<ShoppingList> getMyLists(Principal principal) {
        return service.getListsForUser(principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingList createList(@Valid @RequestBody ListRequest req, Principal principal) {
        return service.createList(req.name(), principal.getName());
    }

    @PostMapping("/{listId}/members")
    public ShoppingList addMember(@PathVariable Long listId, @RequestBody Map<String, String> body, Principal principal) {
        return service.addMember(listId, body.get("username"), principal.getName());
    }

    @PatchMapping("/{listId}/archive")
    public ShoppingList archiveList(@PathVariable Long listId, Principal principal) {
        return service.archiveList(listId, principal.getName());
    }

    @DeleteMapping("/{listId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteList(@PathVariable Long listId, Principal principal) {
        service.deleteList(listId, principal.getName());
    }

    @PostMapping("/{listId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingList addItem(@PathVariable Long listId, @Valid @RequestBody ItemRequest req, Principal principal) {
        return service.addItem(listId, req, principal.getName());
    }

    @PatchMapping("/{listId}/items/{itemId}/toggle")
    public ShoppingList toggleItem(@PathVariable Long listId, @PathVariable Long itemId, Principal principal) {
        return service.toggleItem(listId, itemId, principal.getName());
    }

    @DeleteMapping("/{listId}/items/{itemId}")
    public ShoppingList deleteItem(@PathVariable Long listId, @PathVariable Long itemId, Principal principal) {
        return service.deleteItem(listId, itemId, principal.getName());
    }
}