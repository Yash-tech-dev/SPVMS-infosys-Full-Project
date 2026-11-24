package com.example.demo.dto;

public class VendorRecommendationResponse {
    private Long prId;
    private String recommendedVendorName;
    private String analysisSummary;
    private String riskAssessment;

    public VendorRecommendationResponse(Long prId, String recommendedVendorName, String analysisSummary, String riskAssessment) {
        this.prId = prId;
        this.recommendedVendorName = recommendedVendorName;
        this.analysisSummary = analysisSummary;
        this.riskAssessment = riskAssessment;
    }

    // Getters and Setters
    public Long getPrId() { return prId; }
    public void setPrId(Long prId) { this.prId = prId; }
    public String getRecommendedVendorName() { return recommendedVendorName; }
    public void setRecommendedVendorName(String recommendedVendorName) { this.recommendedVendorName = recommendedVendorName; }
    public String getAnalysisSummary() { return analysisSummary; }
    public void setAnalysisSummary(String analysisSummary) { this.analysisSummary = analysisSummary; }
    public String getRiskAssessment() { return riskAssessment; }
    public void setRiskAssessment(String riskAssessment) { this.riskAssessment = riskAssessment; }
}