package com.example.retailorder.service;

import com.example.retailorder.dto.*;
import com.example.retailorder.model.*;
import com.example.retailorder.repository.*;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;

    public ReportService(OrderRepository orderRepository,
                         OrderItemRepository orderItemRepository,
                         CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
    }

    // 🔹 1. Sales Report
    public SalesReportDto getSalesReport(LocalDate from, LocalDate to) {

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByOrderDateBetween(start, end);

        int totalOrders = orders.size();
        int totalItemsSold = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Order order : orders) {
            totalRevenue = totalRevenue.add(order.getTotalAmount());

            for (OrderItem item : order.getOrderItems()) {
                totalItemsSold += item.getQuantity();
            }
        }

        SalesReportDto dto = new SalesReportDto();
        dto.setFromDate(from.toString());
        dto.setToDate(to.toString());
        dto.setTotalOrders(totalOrders);
        dto.setTotalItemsSold(totalItemsSold);
        dto.setTotalRevenue(totalRevenue.doubleValue());
        dto.setAverageOrderValue(
                totalOrders == 0 ? 0 :
                        totalRevenue.doubleValue() / totalOrders
        );

        return dto;
    }

    // 🔹 2. Top Products
    public List<TopProductDto> getTopProducts(int limit) {

        List<OrderItem> items = orderItemRepository.findAll();

        Map<Product, Integer> quantityMap = new HashMap<>();
        Map<Product, BigDecimal> revenueMap = new HashMap<>();

        for (OrderItem item : items) {

            Product product = item.getProduct();

            quantityMap.put(product,
                    quantityMap.getOrDefault(product, 0) + item.getQuantity());

            revenueMap.put(product,
                    revenueMap.getOrDefault(product, BigDecimal.ZERO)
                            .add(item.getLineTotal()));
        }

        return quantityMap.entrySet()
                .stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(entry -> {

                    Product product = entry.getKey();

                    TopProductDto dto = new TopProductDto();
                    dto.setProductId(product.getId());
                    dto.setProductCode(product.getProductCode());
                    dto.setProductName(product.getName());
                    dto.setCategoryName(
                            product.getCategory() != null ?
                                    product.getCategory().getName() : null
                    );
                    dto.setTotalQuantitySold(entry.getValue());
                    dto.setTotalRevenue(
                            revenueMap.get(product).doubleValue());

                    return dto;
                })
                .collect(Collectors.toList());
    }

    // 🔹 3. Customer Purchase
    public CustomerPurchaseDto getCustomerPurchase(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        List<Order> orders =
                orderRepository.findByCustomerId(customerId);

        double totalSpent = orders.stream()
                .map(Order::getTotalAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();

        CustomerPurchaseDto dto = new CustomerPurchaseDto();
        dto.setCustomerId(customer.getId());
        dto.setCustomerName(
                customer.getFirstName() + " " + customer.getLastName());
        dto.setTotalOrders(orders.size());
        dto.setTotalSpent(totalSpent);
        dto.setLastOrderDate(
                orders.isEmpty() ? null :
                        orders.get(orders.size() - 1)
                                .getOrderDate().toString());
        dto.setOrderNumbers(
                orders.stream()
                        .map(Order::getOrderNumber)
                        .collect(Collectors.toList())
        );

        return dto;
    }

    // 🔹 4. Daily Sales
    public double getDailySales(LocalDate date) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);

        return orderRepository.findByOrderDateBetween(start, end)
                .stream()
                .map(Order::getTotalAmount)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
    }
}
