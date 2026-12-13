package hu.nye.cartflow.service;

import hu.nye.cartflow.dto.ItemRequest;
import hu.nye.cartflow.model.ListItem;
import hu.nye.cartflow.model.ListStatus;
import hu.nye.cartflow.model.ShoppingList;
import hu.nye.cartflow.model.User;
import hu.nye.cartflow.repository.ShoppingListRepository;
import hu.nye.cartflow.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ShoppingListService {

    private final ShoppingListRepository listRepository;
    private final UserRepository userRepository;

    public ShoppingListService(ShoppingListRepository listRepository, UserRepository userRepository) {
        this.listRepository = listRepository;
        this.userRepository = userRepository;
    }

    public List<ShoppingList> getListsForUser(String username) {
        User user = getUser(username);
        return listRepository.findAllAccessibleByUser(user);
    }

    @Transactional
    public ShoppingList createList(String name, String username) {
        User owner = getUser(username);
        return listRepository.save(new ShoppingList(name.trim(), owner));
    }

    @Transactional
    public ShoppingList addMember(Long listId, String targetUsername, String requesterUsername) {
        ShoppingList list = getList(listId);
        verifyOwner(list, requesterUsername);
        verifyActive(list);

        User member = getUser(targetUsername);
        if (!list.getOwner().getId().equals(member.getId())) {
            list.getMembers().add(member);
        }
        return listRepository.save(list);
    }

    @Transactional
    public ShoppingList archiveList(Long listId, String requesterUsername) {
        ShoppingList list = getList(listId);
        verifyOwner(list, requesterUsername);
        verifyActive(list);

        list.setStatus(ListStatus.ARCHIVED);
        return listRepository.save(list);
    }

    @Transactional
    public void deleteList(Long listId, String requesterUsername) {
        ShoppingList list = getList(listId);
        verifyOwner(list, requesterUsername);
        listRepository.delete(list);
    }

    @Transactional
    public ShoppingList addItem(Long listId, ItemRequest req, String requesterUsername) {
        ShoppingList list = getList(listId);
        verifyMemberOrOwner(list, requesterUsername);
        verifyActive(list);

        Optional<ListItem> existing = list.getItems().stream()
                .filter(i -> !i.isPurchased())
                .filter(i -> i.getName().equalsIgnoreCase(req.name().trim()))
                .filter(i -> i.getUnit().equalsIgnoreCase(req.unit().trim()))
                .findFirst();

        if (existing.isPresent()) {
            ListItem item = existing.get();
            item.setQuantity(item.getQuantity().add(req.quantity()));
            if (req.estimatedPrice() != null) {
                item.setEstimatedPrice(req.estimatedPrice());
            }
        } else {
            ListItem newItem = new ListItem(
                    list,
                    req.name().trim(),
                    req.quantity(),
                    req.unit().trim(),
                    req.category().trim(),
                    req.estimatedPrice()
            );
            list.getItems().add(newItem);
        }

        return listRepository.save(list);
    }

    @Transactional
    public ShoppingList toggleItem(Long listId, Long itemId, String requesterUsername) {
        ShoppingList list = getList(listId);
        verifyMemberOrOwner(list, requesterUsername);
        verifyActive(list);

        ListItem item = list.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tétel nem található"));

        item.setPurchased(!item.isPurchased());
        return listRepository.save(list);
    }

    @Transactional
    public ShoppingList deleteItem(Long listId, Long itemId, String requesterUsername) {
        ShoppingList list = getList(listId);
        verifyMemberOrOwner(list, requesterUsername);
        verifyActive(list);

        boolean removed = list.getItems().removeIf(i -> i.getId().equals(itemId));
        if (!removed) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tétel nem található");
        }
        return listRepository.save(list);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Felhasználó nem található"));
    }

    private ShoppingList getList(Long listId) {
        return listRepository.findById(listId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lista nem található"));
    }

    private void verifyOwner(ShoppingList list, String username) {
        if (!list.getOwner().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Csak a lista tulajdonosa jogosult erre");
        }
    }

    private void verifyMemberOrOwner(ShoppingList list, String username) {
        boolean isOwner = list.getOwner().getUsername().equals(username);
        boolean isMember = list.getMembers().stream().anyMatch(m -> m.getUsername().equals(username));
        if (!isOwner && !isMember) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Nincs jogosultságod ehhez a listához");
        }
    }

    private void verifyActive(ShoppingList list) {
        if (list.getStatus() == ListStatus.ARCHIVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Archivált lista nem módosítható");
        }
    }
}