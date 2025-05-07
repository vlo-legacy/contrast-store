package vn.f19.contrast.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cart extends Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();
    
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartOptionItem> optionItems = new ArrayList<>();

    @Column(nullable = false)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    // Helper method to add an item to the cart
    public void addItem(CartItem item) {
        items.add(item);
        item.setCart(this);
        updateTotalAmount();
    }

    // Helper method to remove an item from the cart
    public void removeItem(CartItem item) {
        items.remove(item);
        item.setCart(null);
        updateTotalAmount();
    }
    
    // Helper method to add an option item to the cart
    public void addOptionItem(CartOptionItem optionItem) {
        optionItems.add(optionItem);
        optionItem.setCart(this);
        updateTotalAmount();
    }

    // Helper method to remove an option item from the cart
    public void removeOptionItem(CartOptionItem optionItem) {
        optionItems.remove(optionItem);
        optionItem.setCart(null);
        updateTotalAmount();
    }

    // Helper method to update the total amount
    public void updateTotalAmount() {
        BigDecimal itemsTotal = items.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        BigDecimal optionItemsTotal = optionItems.stream()
                .map(CartOptionItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        this.totalAmount = itemsTotal.add(optionItemsTotal);
    }
} 