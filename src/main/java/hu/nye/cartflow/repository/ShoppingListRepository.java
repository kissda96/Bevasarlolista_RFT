package hu.nye.cartflow.repository;

import hu.nye.cartflow.model.ShoppingList;
import hu.nye.cartflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {
    @Query("SELECT DISTINCT sl FROM ShoppingList sl LEFT JOIN FETCH sl.members m WHERE sl.owner = :user OR m = :user ORDER BY sl.createdAt DESC")
    List<ShoppingList> findAllAccessibleByUser(@Param("user") User user);
}