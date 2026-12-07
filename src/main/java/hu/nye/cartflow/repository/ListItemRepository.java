package hu.nye.cartflow.repository;

import hu.nye.cartflow.model.ListItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListItemRepository extends JpaRepository<ListItem, Long> {
}