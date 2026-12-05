package com.example.demo.dto;

public class TopVendorItem {
    private int rank;
    private Long userId;
    private String vendorName;
    private String performanceSummary;
    private String riskAssessment;

    public TopVendorItem() {}

    public TopVendorItem(int rank, Long userId, String vendorName, String performanceSummary, String riskAssessment) {
        this.rank = rank;
        this.userId = userId;
        this.vendorName = vendorName;
        this.performanceSummary = performanceSummary;
        this.riskAssessment = riskAssessment;
    }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public String getPerformanceSummary() { return performanceSummary; }
    public void setPerformanceSummary(String performanceSummary) { this.performanceSummary = performanceSummary; }

    public String getRiskAssessment() { return riskAssessment; }
    public void setRiskAssessment(String riskAssessment) { this.riskAssessment = riskAssessment; }
}