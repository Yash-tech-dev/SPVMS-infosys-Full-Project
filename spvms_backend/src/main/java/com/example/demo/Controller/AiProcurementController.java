//package com.example.demo.Controller;
//
//import com.example.demo.dto.VendorRecommendationResponse;
//import com.example.demo.Service.AiVendorService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.security.Principal;
//
//@RestController
//@RequestMapping("/api/ai")
//@CrossOrigin(origins = "http://localhost:3000")
//public class AiProcurementController {
//
//    @Autowired
//    private com.example.demo.Service.AiVendorService aiVendorService;
//
//    @GetMapping("/recommend-vendor")
//    public ResponseEntity<VendorRecommendationResponse> getVendorRecommendation(
//            Principal principal) {
//        VendorRecommendationResponse response = aiVendorService.recommendBestVendor(principal);
//        return ResponseEntity.ok(response);
//    }
//}

package com.example.demo.Controller;

import com.example.demo.Service.AiVendorService;
import com.example.demo.dto.TopVendorsRecommendationResponse;
import com.example.demo.dto.VendorRecommendationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(originPatterns = {"http://localhost:3000", "https://*.vercel.app"})

public class AiProcurementController {

    private final AiVendorService aiVendorService;

    public AiProcurementController(AiVendorService aiVendorService) {
        this.aiVendorService = aiVendorService;
    }

    @GetMapping("/recommend-vendor")
    public ResponseEntity<TopVendorsRecommendationResponse> getVendorRecommendation(Principal principal) {
        TopVendorsRecommendationResponse response = aiVendorService.recommendTop10VendorsForProcurement(principal);
        return ResponseEntity.ok(response);
    }
}