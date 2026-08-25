package com.example.inventory.service;

import com.example.inventory.entity.InventoryTransaction;
import com.example.inventory.entity.Product;
import com.example.inventory.repository.InventoryTransactionRepository;
import com.example.inventory.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    private final InventoryTransactionRepository
            transactionRepository;

    public ProductService(
            ProductRepository productRepository,
            InventoryTransactionRepository transactionRepository) {

        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
    }

    // 商品一覧
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }

    // 商品登録
    @Transactional
    public Product createProduct(
            String productCode,
            String productName,
            int quantity) {

        if (productRepository
                .findByProductCode(productCode)
                .isPresent()) {

            throw new RuntimeException(
                    "商品コードが既に存在します");
        }

        Product product = new Product();

        product.setProductCode(productCode);
        product.setProductName(productName);
        product.setQuantity(quantity);

        Product savedProduct =
                productRepository.save(product);

        // 初期在庫を履歴に記録
        if (quantity > 0) {

            InventoryTransaction transaction =
                    new InventoryTransaction();

            transaction.setProduct(savedProduct);
            transaction.setTransactionType("IN");
            transaction.setQuantity(quantity);
            transaction.setCreatedAt(
                    LocalDateTime.now());

            transactionRepository.save(transaction);
        }

        return savedProduct;
    }

    // 入庫
    @Transactional
    public Product stockIn(
            String productCode,
            int quantity) {

        Product product =
                productRepository
                        .findByProductCode(productCode)
                        .orElseThrow(() ->
                                new RuntimeException(
                                    "商品がありません"));

        if (quantity <= 0) {
            throw new RuntimeException(
                    "入庫数量は1以上にしてください");
        }

        product.setQuantity(
                product.getQuantity() + quantity);

        productRepository.save(product);

        InventoryTransaction transaction =
                new InventoryTransaction();

        transaction.setProduct(product);
        transaction.setTransactionType("IN");
        transaction.setQuantity(quantity);
        transaction.setCreatedAt(
                LocalDateTime.now());

        transactionRepository.save(transaction);

        return product;
    }

    // 出庫
    @Transactional
    public Product stockOut(
            String productCode,
            int quantity) {

        Product product =
                productRepository
                        .findByProductCode(productCode)
                        .orElseThrow(() ->
                                new RuntimeException(
                                    "商品がありません"));

        if (quantity <= 0) {
            throw new RuntimeException(
                    "出庫数量は1以上にしてください");
        }

        if (product.getQuantity() < quantity) {
            throw new RuntimeException(
                    "在庫が不足しています");
        }

        product.setQuantity(
                product.getQuantity() - quantity);

        productRepository.save(product);

        InventoryTransaction transaction =
                new InventoryTransaction();

        transaction.setProduct(product);
        transaction.setTransactionType("OUT");
        transaction.setQuantity(quantity);
        transaction.setCreatedAt(
                LocalDateTime.now());

        transactionRepository.save(transaction);

        return product;
    }

    // 入出庫履歴
    public List<InventoryTransaction>
    getTransactions() {

        return transactionRepository
                .findAllByOrderByCreatedAtDesc();
    }

    // 商品削除
    @Transactional
    public void deleteProduct(String productCode) {

        // 商品を検索
        Product product =
                productRepository
                        .findByProductCode(productCode)
                        .orElseThrow(() ->
                                new RuntimeException(
                                    "商品がありません"));

        // この商品の入出庫履歴を削除
        List<InventoryTransaction> transactions =
                transactionRepository
                        .findByProduct(product);

        transactionRepository.deleteAll(transactions);

        // 商品を削除
        productRepository.delete(product);
    }
}