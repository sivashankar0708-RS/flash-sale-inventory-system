package com.example.flashsale.service;

import com.example.flashsale.entity.Order;
import com.example.flashsale.entity.Product;
import com.example.flashsale.exception.OutOfStockException;
import com.example.flashsale.repository.OrderRepository;
import com.example.flashsale.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order placeOrder(Long userId, Long productId, int quantity) {
        // Acquire row-level Pessimistic Write Lock
        Product product = productRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        if (product.getStockQuantity() < quantity) {
            throw new OutOfStockException("Out of stock for product: " + product.getName());
        }

        // Deduct stock and save
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        // Save confirmed order
        Order order = new Order(userId, productId, quantity, "CONFIRMED");
        return orderRepository.save(order);
    }
}
