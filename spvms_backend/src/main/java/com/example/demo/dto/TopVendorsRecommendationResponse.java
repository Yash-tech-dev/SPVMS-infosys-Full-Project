package com.example.demo.dto;

import java.util.List;

public class TopVendorsRecommendationResponse {
    private Long prId;
    private String requestedBy;
    private List<TopVendorItem> topVendors;

    public TopVendorsRecommendationResponse() {}

    public TopVendorsRecommendationResponse(Long prId, String requestedBy, List<TopVendorItem> topVendors) {
        this.prId = prId;
        this.requestedBy = requestedBy;
        this.topVendors = topVendors;
    }

    public Long getPrId() { return prId; }
    public void setPrId(Long prId) { this.prId = prId; }

    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }

    public List<TopVendorItem> getTopVendors() { return topVendors; }
    public void setTopVendors(List<TopVendorItem> topVendors) { this.topVendors = topVendors; }
}