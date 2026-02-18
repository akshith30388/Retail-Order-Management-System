package com.example.retailorder.controller;

import com.example.retailorder.dto.SalesReportDto;
import com.example.retailorder.dto.TopProductDto;
import com.example.retailorder.dto.CustomerPurchaseDto;
import com.example.retailorder.service.ReportService;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public SalesReportDto getSalesReport(
            @RequestParam String from,
            @RequestParam String to) {

        return reportService.getSalesReport(
                LocalDate.parse(from),
                LocalDate.parse(to));
    }

    @GetMapping("/top-products")
    public List<TopProductDto> getTopProducts(
            @RequestParam(defaultValue = "5") int limit) {
        return reportService.getTopProducts(limit);
    }

    @GetMapping("/customer/{customerId}/purchases")
    public CustomerPurchaseDto getCustomerPurchase(
            @PathVariable Long customerId) {
        return reportService.getCustomerPurchase(customerId);
    }

    @GetMapping("/daily-sales")
    public double getDailySales(@RequestParam String date) {
        return reportService.getDailySales(LocalDate.parse(date));
    }
}
