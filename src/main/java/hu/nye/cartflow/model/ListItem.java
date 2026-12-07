package hu.nye.cartflow.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "list_items")
public class ListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "list_id")
    private ShoppingList shoppingList;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantity;

    @Column(nullable = false, length = 20)
    private String unit;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false)
    private boolean purchased = false;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedPrice = BigDecimal.ZERO;

    public ListItem() {}

    public ListItem(ShoppingList shoppingList, String name, BigDecimal quantity, String unit, String category, BigDecimal estimatedPrice) {
        this.shoppingList = shoppingList;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.category = category;
        this.estimatedPrice = estimatedPrice != null ? estimatedPrice : BigDecimal.ZERO;
    }

    public Long getId() { return id; }
    public ShoppingList getShoppingList() { return shoppingList; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isPurchased() { return purchased; }
    public void setPurchased(boolean purchased) { this.purchased = purchased; }
    public BigDecimal getEstimatedPrice() { return estimatedPrice; }
    public void setEstimatedPrice(BigDecimal estimatedPrice) { this.estimatedPrice = estimatedPrice; }
}