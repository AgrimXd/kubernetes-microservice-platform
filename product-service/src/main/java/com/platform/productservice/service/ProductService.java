package com.platform.productservice.service;

import com.platform.productservice.dto.ProductRequest;
import com.platform.productservice.exception.InsufficientStockException;
import com.platform.productservice.exception.ResourceNotFoundException;
import com.platform.productservice.model.Product;
import com.platform.productservice.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        Product product = new Product(request.getName(), request.getPrice(), request.getStock());
        Product saved = productRepository.save(product);
        log.info("Created product with id={}", saved.getId());
        return saved;
    }

    @Transactional
    public Product updateProduct(Long id, ProductRequest request) {
        Product product = getProductById(id);
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        log.info("Updated product with id={}", id);
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
        log.info("Deleted product with id={}", id);
    }

    @Transactional
    public void reserveStock(Long id, int quantity) {
        Product product = getProductById(id);
        if (product.getStock() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product id: " + id);
        }
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
        log.info("Reserved {} units of product id={}", quantity, id);
    }
}
