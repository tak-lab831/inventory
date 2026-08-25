package com.example.inventory.repository;

import com.example.inventory.entity.InventoryTransaction;
import com.example.inventory.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository
        extends JpaRepository<InventoryTransaction, Long> {

    List<InventoryTransaction>
    findAllByOrderByCreatedAtDesc();

    List<InventoryTransaction>
    findByProduct(Product product);
}