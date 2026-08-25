package com.example.inventory.controller;

import com.example.inventory.entity.InventoryTransaction;
import com.example.inventory.entity.Product;
import com.example.inventory.service.ProductService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService) {

        this.productService = productService;
    }

    // 商品一覧
    @GetMapping("/products")
    public List<Product> getProducts() {

        return productService.getAllProducts();
    }

    // 商品登録
    @PostMapping("/products")
    public Product createProduct(
            @RequestBody Map<String, Object> request) {

        String productCode =
                (String) request.get("productCode");

        String productName =
                (String) request.get("productName");

        int quantity =
                ((Number) request.get("quantity"))
                        .intValue();

        return productService.createProduct(
                productCode,
                productName,
                quantity);
    }

    // 入庫
    @PostMapping("/products/{productCode}/in")
    public Product stockIn(
            @PathVariable String productCode,
            @RequestBody Map<String, Object> request) {

        int quantity =
                ((Number) request.get("quantity"))
                        .intValue();

        return productService.stockIn(
                productCode,
                quantity);
    }

    // 出庫
    @PostMapping("/products/{productCode}/out")
    public Product stockOut(
            @PathVariable String productCode,
            @RequestBody Map<String, Object> request) {

        int quantity =
                ((Number) request.get("quantity"))
                        .intValue();

        return productService.stockOut(
                productCode,
                quantity);
    }

    // 商品削除
    @DeleteMapping("/products/{productCode}")
    public void deleteProduct(
            @PathVariable String productCode) {

        productService.deleteProduct(productCode);
    }

    // 入出庫履歴
    @GetMapping("/transactions")
    public List<InventoryTransaction>
    getTransactions() {

        return productService.getTransactions();
    }
}