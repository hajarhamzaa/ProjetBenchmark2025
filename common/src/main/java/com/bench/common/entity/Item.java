package com.bench.common.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String sku;
    private BigDecimal price; // <-- REQUIRED FIELD
    private Integer stock;    // <-- REQUIRED FIELD
    private String description; // <-- REQUIRED FIELD

    // CRITICAL: Relationship to Category
    @ManyToOne(fetch = FetchType.LAZY) // Assuming Many Items to One Category
    @JoinColumn(name = "category_id")
    private Category category; // <-- REQUIRED FIELD

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; } // <-- REQUIRED GETTER
    public void setPrice(BigDecimal price) { this.price = price; } // <-- REQUIRED SETTER

    public Integer getStock() { return stock; } // <-- REQUIRED GETTER
    public void setStock(Integer stock) { this.stock = stock; } // <-- REQUIRED SETTER

    public String getDescription() { return description; } // <-- REQUIRED GETTER
    public void setDescription(String description) { this.description = description; } // <-- REQUIRED SETTER

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }
    public Category getCategory() { return category; } // <-- REQUIRED GETTER
    public void setCategory(Category category) { this.category = category; } // <-- REQUIRED SETTER
}