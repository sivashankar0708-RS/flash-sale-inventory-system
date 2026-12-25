package com.example.flashsale;

import com.example.flashsale.entity.Product;
import com.example.flashsale.repository.OrderRepository;
import com.example.flashsale.repository.ProductRepository;
import com.example.flashsale.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class FlashSaleConcurrencyTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Long testProductId;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();

        Product product = new Product();
        product.setName("Limited Edition Sneakers");
        product.setPrice(new BigDecimal("4999.00"));
        product.setStockQuantity(10);

        testProductId = productRepository.save(product).getId();
    }

    @Test
    void test100ConcurrentUsersOrdering10Stock() throws InterruptedException {
        int totalUsers = 100;
        int initialStock = 10;

        ExecutorService executorService = Executors.newFixedThreadPool(totalUsers);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(totalUsers);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < totalUsers; i++) {
            final Long userId = (long) (i + 1);

            executorService.submit(() -> {
                try {
                    startLatch.await();
                    orderService.placeOrder(userId, testProductId, 1);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
        executorService.shutdown();

        Product updatedProduct = productRepository.findById(testProductId).orElseThrow();
        long totalOrdersInDb = orderRepository.count();

        System.out.println("Successful Orders: " + successCount.get());
        System.out.println("Failed Orders: " + failCount.get());
        System.out.println("Remaining Stock: " + updatedProduct.getStockQuantity());

        assertEquals(initialStock, successCount.get(), "Exactly 10 orders should succeed");
        assertEquals(totalUsers - initialStock, failCount.get(), "Exactly 90 orders should fail");
        assertEquals(0, updatedProduct.getStockQuantity(), "Remaining stock must be 0");
        assertEquals(initialStock, totalOrdersInDb, "DB should have exactly 10 orders");
    }
}
