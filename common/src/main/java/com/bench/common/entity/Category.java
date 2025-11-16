package com.bench.common.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Assuming auto-increment
    private Long id;

    private String code; // <-- REQUIRED FIELD
    private String name;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; } // <-- REQUIRED GETTER
    public void setCode(String code) { this.code = code; } // <-- REQUIRED SETTER

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}