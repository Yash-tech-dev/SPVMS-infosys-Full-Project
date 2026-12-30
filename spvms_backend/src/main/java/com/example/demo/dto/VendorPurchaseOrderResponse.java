package com.example.demo.dto;

import java.util.List;

public record VendorPurchaseOrderResponse(
        Long id,
        String status,
        Double totalAmount,
        VendorPurchaseRequestResponse purchaseRequest,
        List<VendorPoItemResponse> items
) {
    public record VendorPurchaseRequestResponse(
            Long id,
            String description,
            VendorSummaryResponse vendor,
            List<VendorPrItemResponse> items
    ) {}

    public record VendorPoItemResponse(
            Long id,
            String itemName,
            Integer orderedQuantity,
            Integer deliveredQuantity,
            Double unitPrice
    ) {}

    public record VendorPrItemResponse(
            Long id,
            String itemName,
            Integer quantity,
            Double unitPrice
    ) {}

    public record VendorSummaryResponse(
            Long id,
            String username,
            String companyName,
            String email,
            String mobileNo,
            String address
    ) {}
}
