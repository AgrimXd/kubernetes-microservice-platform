package com.platform.orderservice.service;

import com.platform.orderservice.config.ServiceUrlsConfig;
import com.platform.orderservice.dto.OrderRequest;
import com.platform.orderservice.exception.OrderProcessingException;
import com.platform.orderservice.exception.ResourceNotFoundException;
import com.platform.orderservice.model.Order;
import com.platform.orderservice.model.OrderStatus;
import com.platform.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final ServiceUrlsConfig serviceUrls;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate, ServiceUrlsConfig serviceUrls) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
        this.serviceUrls = serviceUrls;
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Transactional
    public Order createOrder(OrderRequest request) {
        // Step 1: validate user exists
        try {
            restTemplate.getForEntity(serviceUrls.getUserServiceUrl() + "/api/v1/users/" + request.getUserId(), Object.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("User not found with id: " + request.getUserId());
        } catch (RestClientException ex) {
            log.error("User service call failed", ex);
            throw new OrderProcessingException("Unable to verify user at this time", ex);
        }

        Order order = new Order(request.getUserId(), request.getProductId(), request.getQuantity());

        // Step 2: reserve stock on product-service
        try {
            restTemplate.postForEntity(
                    serviceUrls.getProductServiceUrl() + "/api/v1/products/" + request.getProductId() + "/reserve",
                    Map.of("quantity", request.getQuantity()),
                    Void.class
            );
            order.setStatus(OrderStatus.CONFIRMED);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Product not found with id: " + request.getProductId());
        } catch (HttpClientErrorException.Conflict ex) {
            order.setStatus(OrderStatus.FAILED);
        } catch (RestClientException ex) {
            log.error("Product service call failed", ex);
            order.setStatus(OrderStatus.FAILED);
        }

        Order saved = orderRepository.save(order);
        log.info("Order id={} created with status={}", saved.getId(), saved.getStatus());

        // Step 3: notify (fire-and-forget, failure does not block order creation)
        if (saved.getStatus() == OrderStatus.CONFIRMED) {
            try {
                restTemplate.postForEntity(
                        serviceUrls.getNotificationServiceUrl() + "/api/v1/notifications",
                        Map.of("userId", saved.getUserId(), "message", "Your order #" + saved.getId() + " has been confirmed"),
                        Void.class
                );
            } catch (RestClientException ex) {
                log.warn("Notification dispatch failed for order id={}: {}", saved.getId(), ex.getMessage());
            }
        }

        return saved;
    }

    @Transactional
    public void cancelOrder(Long id) {
        Order order = getOrderById(id);
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Cancelled order id={}", id);
    }
}
