//
//
//package com.example.demo.Service;
//
//import com.example.demo.Repository.PORepository;
//import com.example.demo.Repository.UserRepository;
//import com.example.demo.dto.TopVendorItem;
//import com.example.demo.dto.TopVendorsRecommendationResponse;
//import com.example.demo.models.DeliveryRecord;
//import com.example.demo.models.PurchaseOrder;
//import com.example.demo.models.User;
//import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.lang.reflect.Method;
//import java.security.Principal;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Locale;
//import java.util.Map;
//import java.util.Set;
//
//@Service
//public class AiVendorService {
//
//    private static final int TOP_LIMIT = 10;
//
//    private final ChatClient chatClient;
//    private final UserRepository userRepository;
//    private final PORepository poRepository;
//
//    public AiVendorService(
//            ChatClient.Builder chatClientBuilder,
//            UserRepository userRepository,
//            PORepository poRepository
//    ) {
//        this.chatClient = chatClientBuilder.build();
//        this.userRepository = userRepository;
//        this.poRepository = poRepository;
//    }
//
//    @Transactional(readOnly = true)
//    public TopVendorsRecommendationResponse recommendTop10VendorsForProcurement(Principal principal) {
//        String requestedBy = (principal != null && principal.getName() != null)
//                ? principal.getName()
//                : "PROCUREMENT_USER";
//
//        List<User> vendorUsers = fetchVendorUsersFromUsersTable();
//        String vendorMetricsContext = buildVendorMetricsContext(requestedBy, vendorUsers);
//        String prompt = buildPrompt(requestedBy, vendorMetricsContext);
//        String aiRawResponse = callOllamaModel(prompt);
//        List<TopVendorItem> topVendors = parseTopVendorsResponse(vendorUsers, aiRawResponse);
//
//        return new TopVendorsRecommendationResponse(0L, requestedBy, topVendors);
//    }
//
//    @Transactional(readOnly = true)
//    public TopVendorsRecommendationResponse recommendTop10Vendors(Long prId, Principal principal) {
//        String requestedBy = (principal != null && principal.getName() != null)
//                ? principal.getName()
//                : "PROCUREMENT_USER";
//
//        Long responsePrId = (prId != null) ? prId : 0L;
//        List<User> vendorUsers = fetchVendorUsersFromUsersTable();
//        String vendorMetricsContext = buildVendorMetricsContext(requestedBy, vendorUsers);
//        String prompt = buildPrompt(requestedBy, vendorMetricsContext);
//        String aiRawResponse = callOllamaModel(prompt);
//        List<TopVendorItem> topVendors = parseTopVendorsResponse(vendorUsers, aiRawResponse);
//
//        return new TopVendorsRecommendationResponse(responsePrId, requestedBy, topVendors);
//    }
//
//    private List<User> fetchVendorUsersFromUsersTable() {
//        List<User> allUsers = userRepository.findAll();
//        if (allUsers == null || allUsers.isEmpty()) {
//            return Collections.emptyList();
//        }
//
//        List<User> vendors = new ArrayList<>();
//        Set<Long> seenUserIds = new HashSet<>();
//
//        for (User user : allUsers) {
//            if (!isVendorUser(user)) {
//                continue;
//            }
//            if (user.getId() != null) {
//                if (seenUserIds.add(user.getId())) {
//                    vendors.add(user);
//                }
//            } else {
//                vendors.add(user);
//            }
//        }
//        return vendors;
//    }
//
//    private boolean isVendorUser(User user) {
//        if (user == null || user.getRole() == null) {
//            return false;
//        }
//        String roleName = extractRoleName(user.getRole());
//        return roleName.toUpperCase(Locale.ROOT).contains("VENDOR");
//    }
//
//    private String extractRoleName(Object roleObj) {
//        if (roleObj == null) {
//            return "";
//        }
//        if (roleObj instanceof Enum<?> enumRole) {
//            return enumRole.name();
//        }
//        try {
//            Method getNameMethod = roleObj.getClass().getMethod("getName");
//            Object nameVal = getNameMethod.invoke(roleObj);
//            if (nameVal != null) {
//                return nameVal.toString();
//            }
//        } catch (Exception ignored) {
//            // Fallback to toString()
//        }
//        return roleObj.toString();
//    }
//
//    private String resolveVendorDisplayName(User vendorUser) {
//        if (vendorUser == null) {
//            return "Unknown Vendor";
//        }
//        try {
//            Method getCompanyName = vendorUser.getClass().getMethod("getCompanyName");
//            Object company = getCompanyName.invoke(vendorUser);
//            if (company != null && !company.toString().isBlank()) {
//                return company.toString().trim();
//            }
//        } catch (Exception ignored) {
//            // Fallback to username
//        }
//
//        if (vendorUser.getUsername() != null && !vendorUser.getUsername().isBlank()) {
//            return vendorUser.getUsername().trim();
//        }
//        return "Vendor #" + vendorUser.getId();
//    }
//
//    private boolean isPartialDelivered(PurchaseOrder po) {
//        if (po == null || po.getStatus() == null) {
//            return false;
//        }
//        String normalized = normalizeStatus(po.getStatus().name());
//        return normalized.contains("PARTIAL");
//    }
//
//    private boolean isFullyDelivered(PurchaseOrder po) {
//        if (po == null || po.getStatus() == null) {
//            return false;
//        }
//        String normalized = normalizeStatus(po.getStatus().name());
//        if (normalized.contains("COMPLETED") || normalized.contains("CANCELLED") || normalized.contains("PARTIAL")) {
//            return false;
//        }
//        return normalized.contains("FULLY_DELIVERED")
//                || normalized.contains("FULL_DELIVERED")
//                || normalized.equals("DELIVERED");
//    }
//
//    private boolean isEligibleDeliveryPo(PurchaseOrder po) {
//        return isPartialDelivered(po) || isFullyDelivered(po);
//    }
//
//    private String normalizeStatus(String rawStatus) {
//        return rawStatus.trim()
//                .toUpperCase(Locale.ROOT)
//                .replace('-', '_')
//                .replace(' ', '_');
//    }
//
//    private List<PurchaseOrder> fetchEligibleOrdersForVendorUser(User vendorUser) {
//        if (vendorUser == null || vendorUser.getId() == null) {
//            return Collections.emptyList();
//        }
//
//        List<PurchaseOrder> orders = poRepository.findByVendorId(vendorUser.getId());
//        if (orders == null || orders.isEmpty()) {
//            return Collections.emptyList();
//        }
//
//        List<PurchaseOrder> eligibleOrders = new ArrayList<>();
//        Set<Long> seenPoIds = new HashSet<>();
//
//        for (PurchaseOrder po : orders) {
//            if (!isEligibleDeliveryPo(po)) {
//                continue;
//            }
//            if (po.getId() != null) {
//                if (seenPoIds.add(po.getId())) {
//                    eligibleOrders.add(po);
//                }
//            } else {
//                eligibleOrders.add(po);
//            }
//        }
//        return eligibleOrders;
//    }
//
//    private String buildVendorMetricsContext(String requestedBy, List<User> vendorUsers) {
//        if (vendorUsers == null || vendorUsers.isEmpty()) {
//            return "No VENDOR role users found in users table for procurement user: " + requestedBy;
//        }
//
//        StringBuilder context = new StringBuilder();
//        context.append("Requested By Procurement User: ").append(requestedBy)
//                .append(" | Vendor Pool Source: users table (role = VENDOR)\n")
//                .append("Filter: ONLY Purchase Orders with Partial Delivered or Fully Delivered status (Completed & Cancelled POs excluded)\n")
//                .append("Includes all DeliveryRecord attributes (deliveryDate, quantityReceived, deliveryStatus, isDamaged, remarks, unitPrice, priceAtDelivery)\n");
//
//        for (User vendorUser : vendorUsers) {
//            List<PurchaseOrder> eligibleOrders = fetchEligibleOrdersForVendorUser(vendorUser);
//            context.append(summarizeVendorDeliveries(vendorUser, eligibleOrders));
//        }
//
//        return context.toString();
//    }
//
//    private String summarizeVendorDeliveries(User vendorUser, List<PurchaseOrder> eligibleOrders) {
//        String vendorLabel = resolveVendorDisplayName(vendorUser);
//
//        long totalEligiblePos = eligibleOrders.size();
//        System.out.println(eligibleOrders.size());
//        long fullyDeliveredPos = 0;
//        long partiallyDeliveredPos = 0;
//
//        long totalDeliveryRecords = 0;
//        long totalQuantityReceived = 0;
//        long damagedDeliveryCount = 0;
//        double totalDeliveryValue = 0.0;
//        double totalUnitPriceSum = 0.0;
//        long unitPriceSamples = 0;
//
//        List<String> deliveryStatuses = new ArrayList<>();
//        List<String> deliveryDates = new ArrayList<>();
//        List<String> remarksList = new ArrayList<>();
//
//        for (PurchaseOrder po : eligibleOrders) {
//            if (isFullyDelivered(po)) {
//                fullyDeliveredPos++;
//            } else if (isPartialDelivered(po)) {
//                partiallyDeliveredPos++;
//            }
//
//            List<DeliveryRecord> deliveries = po.getDeliveries();
//            if (deliveries != null) {
//                for (DeliveryRecord dr : deliveries) {
//                    totalDeliveryRecords++;
//
//                    if (dr.getQuantityReceived() != null) {
//                        totalQuantityReceived += dr.getQuantityReceived();
//                    }
//                    if (Boolean.TRUE.equals(dr.getIsDamaged())) {
//                        damagedDeliveryCount++;
//                    }
//                    if (dr.getPriceAtDelivery() != null) {
//                        totalDeliveryValue += dr.getPriceAtDelivery();
//                    } else if (dr.getQuantityReceived() != null && dr.getUnitPrice() != null) {
//                        totalDeliveryValue += dr.getQuantityReceived() * dr.getUnitPrice();
//                    }
//                    if (dr.getUnitPrice() != null) {
//                        totalUnitPriceSum += dr.getUnitPrice();
//                        unitPriceSamples++;
//                    }
//                    if (dr.getDeliveryStatus() != null && !dr.getDeliveryStatus().isBlank()) {
//                        deliveryStatuses.add(dr.getDeliveryStatus().trim());
//                    }
//                    if (dr.getDeliveryDate() != null) {
//                        deliveryDates.add(dr.getDeliveryDate().toString());
//                    }
//                    if (dr.getRemarks() != null && !dr.getRemarks().isBlank()) {
//                        remarksList.add(dr.getRemarks().trim());
//                    }
//                }
//            }
//        }
//
//        double fullDeliveryShare = (totalEligiblePos > 0)
//                ? (fullyDeliveredPos * 100.0) / totalEligiblePos
//                : 0.0;
//        double avgUnitPrice = (unitPriceSamples > 0)
//                ? totalUnitPriceSum / unitPriceSamples
//                : 0.0;
//
//        String statusSummary = deliveryStatuses.isEmpty() ? "None" : String.join(", ", deliveryStatuses);
//        String dateSummary = deliveryDates.isEmpty() ? "None" : String.join(", ", deliveryDates);
//        String remarksSummary = remarksList.isEmpty() ? "None" : String.join(" | ", remarksList);
//
//        return String.format(
//                "- Vendor: %s (User ID: %s) | Eligible POs (Partial+Full): %d | Fully Delivered POs: %d (%.1f%%) | Partially Delivered POs: %d | Delivery Records: %d | Total Qty Received: %d | Damaged Deliveries: %d | Avg Unit Price: %.2f | Total Delivery Value: %.2f | Delivery Statuses: [%s] | Delivery Dates: [%s] | Remarks: [%s]%n",
//                vendorLabel,
//                vendorUser.getId(),
//                totalEligiblePos,
//                fullyDeliveredPos,
//                fullDeliveryShare,
//                partiallyDeliveredPos,
//                totalDeliveryRecords,
//                totalQuantityReceived,
//                damagedDeliveryCount,
//                avgUnitPrice,
//                totalDeliveryValue,
//                statusSummary,
//                dateSummary,
//                remarksSummary
//        );
//    }
//
//    private String buildPrompt(String requestedBy, String vendorMetricsContext) {
//        return """
//                You are an expert Enterprise Procurement Analyst helping procurement user '%s' rank the TOP %d performing vendors from the users table.
//                Evaluate vendors STRICTLY based on:
//                1. Vendor history & delivery performance rate from eligible Purchase Orders (ONLY Partial Delivered and Fully Delivered POs; Completed and Cancelled POs are excluded).
//                2. Full delivery track record and all DeliveryRecord attributes (fully delivered POs vs partially delivered POs, delivery dates, quantities received, delivery statuses, damage flags, remarks, unit price, and delivery value).
//
//                Do NOT use quote prices or bidding amounts. Never output "N/A".
//                Rank best performers first (rank 1 = best, up to %d vendors; if fewer than %d vendors exist, include all available).
//
//                %s
//
//                Return ONLY up to %d lines, one vendor per line, in this exact format:
//                Rank ||| VendorName ||| PerformanceAndFullDeliverySummary ||| RiskAssessment
//                """.formatted(requestedBy, TOP_LIMIT, TOP_LIMIT, TOP_LIMIT, vendorMetricsContext, TOP_LIMIT);
//    }
//
//    private String callOllamaModel(String prompt) {
//        String rawResponse = chatClient.prompt()
//                .user(prompt)
//                .call()
//                .content();
//
//        if (rawResponse == null || rawResponse.isBlank()) {
//            return "";
//        }
//        return rawResponse;
//    }
//
//    private String cleanSegment(String segment, String fallback) {
//        if (segment == null || segment.isBlank()) {
//            return fallback;
//        }
//        String trimmed = segment.trim();
//        if (trimmed.isEmpty() || "N/A".equalsIgnoreCase(trimmed)) {
//            return fallback;
//        }
//        return trimmed;
//    }
//
//    private int parseRank(String rawRank, int defaultRank) {
//        if (rawRank == null || rawRank.isBlank()) {
//            return defaultRank;
//        }
//        String digitsOnly = rawRank.replaceAll("[^0-9]", "");
//        if (digitsOnly.isEmpty()) {
//            return defaultRank;
//        }
//        try {
//            int parsed = Integer.parseInt(digitsOnly);
//            return parsed > 0 ? parsed : defaultRank;
//        } catch (NumberFormatException ex) {
//            return defaultRank;
//        }
//    }
//
//    private List<TopVendorItem> parseTopVendorsResponse(List<User> vendorUsers, String aiRawResponse) {
//        Map<String, Long> nameToUserId = new HashMap<>();
//        if (vendorUsers != null) {
//            for (User u : vendorUsers) {
//                nameToUserId.put(resolveVendorDisplayName(u).toLowerCase(Locale.ROOT), u.getId());
//            }
//        }
//
//        List<TopVendorItem> result = new ArrayList<>();
//        if (aiRawResponse != null && !aiRawResponse.isBlank()) {
//            String[] lines = aiRawResponse.split("\\R");
//            for (String line : lines) {
//                if (result.size() >= TOP_LIMIT) {
//                    break;
//                }
//                String trimmedLine = line.trim();
//                if (trimmedLine.isEmpty() || !trimmedLine.contains("|||")) {
//                    continue;
//                }
//                String[] parts = trimmedLine.split("\\|\\|\\|");
//                if (parts.length < 2) {
//                    continue;
//                }
//
//                int rank = parseRank(parts[0], result.size() + 1);
//                String vendorName = cleanSegment(parts[1], "Vendor #" + (result.size() + 1));
//                String summary = cleanSegment(
//                        parts.length > 2 ? parts[2] : null,
//                        "Evaluated on Partial/Fully Delivered POs and DeliveryRecord metrics."
//                );
//                String risk = cleanSegment(
//                        parts.length > 3 ? parts[3] : null,
//                        "Moderate Risk"
//                );
//
//                Long matchedUserId = nameToUserId.get(vendorName.toLowerCase(Locale.ROOT));
//                result.add(new TopVendorItem(rank, matchedUserId, vendorName, summary, risk));
//            }
//        }
//
//        // Agar AI response parse na ho paye toh fallback list (max 10) bana do taaki response kabhi empty na rahe
//        if (result.isEmpty() && vendorUsers != null && !vendorUsers.isEmpty()) {
//            int limit = Math.min(TOP_LIMIT, vendorUsers.size());
//            for (int i = 0; i < limit; i++) {
//                User u = vendorUsers.get(i);
//                result.add(new TopVendorItem(
//                        i + 1,
//                        u.getId(),
//                        resolveVendorDisplayName(u),
//                        "Fallback ranking from users table; verify Partial/Fully Delivered POs and delivery records.",
//                        "Moderate Risk"
//                ));
//            }
//        }
//
//        return result;
//    }
//}



package com.example.demo.Service;

import com.example.demo.Repository.PORepository;
import com.example.demo.Repository.UserRepository;
import com.example.demo.dto.TopVendorItem;
import com.example.demo.dto.TopVendorsRecommendationResponse;
import com.example.demo.models.DeliveryRecord;
import com.example.demo.models.PurchaseOrder;
import com.example.demo.models.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Method;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AiVendorService {

    private static final int TOP_LIMIT = 10;
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    private final ChatClient chatClient;
    private final UserRepository userRepository;
    private final PORepository poRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${GROQ_API_KEY:}")
    private String groqApiKey;

    public AiVendorService(
            @Autowired(required = false) ChatClient.Builder chatClientBuilder,
            UserRepository userRepository,
            PORepository poRepository
    ) {
        this.chatClient = (chatClientBuilder != null) ? chatClientBuilder.build() : null;
        this.userRepository = userRepository;
        this.poRepository = poRepository;
    }

    @Transactional(readOnly = true)
    public TopVendorsRecommendationResponse recommendTop10VendorsForProcurement(Principal principal) {
        String requestedBy = (principal != null && principal.getName() != null)
                ? principal.getName()
                : "PROCUREMENT_USER";

        List<User> vendorUsers = fetchVendorUsersFromUsersTable();
        String vendorMetricsContext = buildVendorMetricsContext(requestedBy, vendorUsers);
        String prompt = buildPrompt(requestedBy, vendorMetricsContext);
        String aiRawResponse = callAiModel(prompt);
        List<TopVendorItem> topVendors = parseTopVendorsResponse(vendorUsers, aiRawResponse);

        return new TopVendorsRecommendationResponse(0L, requestedBy, topVendors);
    }

    @Transactional(readOnly = true)
    public TopVendorsRecommendationResponse recommendTop10Vendors(Long prId, Principal principal) {
        String requestedBy = (principal != null && principal.getName() != null)
                ? principal.getName()
                : "PROCUREMENT_USER";

        Long responsePrId = (prId != null) ? prId : 0L;
        List<User> vendorUsers = fetchVendorUsersFromUsersTable();
        String vendorMetricsContext = buildVendorMetricsContext(requestedBy, vendorUsers);
        String prompt = buildPrompt(requestedBy, vendorMetricsContext);
        String aiRawResponse = callAiModel(prompt);
        List<TopVendorItem> topVendors = parseTopVendorsResponse(vendorUsers, aiRawResponse);

        return new TopVendorsRecommendationResponse(responsePrId, requestedBy, topVendors);
    }

    private String callAiModel(String prompt) {
        if (groqApiKey != null && !groqApiKey.isBlank()) {
            return callGroqModel(prompt);
        }
        return callOllamaModel(prompt);
    }

    private String callGroqModel(String prompt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey.trim());

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "llama-3.3-70b-versatile");
            body.put("messages", List.of(message));
            body.put("temperature", 0.2);

            HttpEntity request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(GROQ_API_URL, request, String.class);

            if (response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode content = root.path("choices").path(0).path("message").path("content");
                if (!content.isMissingNode() && !content.asText().isBlank()) {
                    return content.asText();
                }
            }
        } catch (Exception ex) {
            System.err.println("Groq API call failed: " + ex.getMessage());
        }
        return "";
    }

    private List<User> fetchVendorUsersFromUsersTable() {
        List<User> allUsers = userRepository.findAll();
        if (allUsers == null || allUsers.isEmpty()) {
            return Collections.emptyList();
        }

        List<User> vendors = new ArrayList<>();
        Set<Long> seenUserIds = new HashSet<>();

        for (User user : allUsers) {
            if (!isVendorUser(user)) {
                continue;
            }
            if (user.getId() != null) {
                if (seenUserIds.add(user.getId())) {
                    vendors.add(user);
                }
            } else {
                vendors.add(user);
            }
        }
        return vendors;
    }

    private boolean isVendorUser(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        String roleName = extractRoleName(user.getRole());
        return roleName.toUpperCase(Locale.ROOT).contains("VENDOR");
    }

    private String extractRoleName(Object roleObj) {
        if (roleObj == null) {
            return "";
        }
        if (roleObj instanceof Enum<?> enumRole) {
            return enumRole.name();
        }
        try {
            Method getNameMethod = roleObj.getClass().getMethod("getName");
            Object nameVal = getNameMethod.invoke(roleObj);
            if (nameVal != null) {
                return nameVal.toString();
            }
        } catch (Exception ignored) {
            // Fallback to toString()
        }
        return roleObj.toString();
    }

    private String resolveVendorDisplayName(User vendorUser) {
        if (vendorUser == null) {
            return "Unknown Vendor";
        }
        try {
            Method getCompanyName = vendorUser.getClass().getMethod("getCompanyName");
            Object company = getCompanyName.invoke(vendorUser);
            if (company != null && !company.toString().isBlank()) {
                return company.toString().trim();
            }
        } catch (Exception ignored) {
            // Fallback to username
        }

        if (vendorUser.getUsername() != null && !vendorUser.getUsername().isBlank()) {
            return vendorUser.getUsername().trim();
        }
        return "Vendor #" + vendorUser.getId();
    }

    private boolean isPartialDelivered(PurchaseOrder po) {
        if (po == null || po.getStatus() == null) {
            return false;
        }
        String normalized = normalizeStatus(po.getStatus().name());
        return normalized.contains("PARTIAL");
    }

    private boolean isFullyDelivered(PurchaseOrder po) {
        if (po == null || po.getStatus() == null) {
            return false;
        }
        String normalized = normalizeStatus(po.getStatus().name());
        if (normalized.contains("COMPLETED") || normalized.contains("CANCELLED") || normalized.contains("PARTIAL")) {
            return false;
        }
        return normalized.contains("FULLY_DELIVERED")
                || normalized.contains("FULL_DELIVERED")
                || normalized.equals("DELIVERED");
    }

    private boolean isEligibleDeliveryPo(PurchaseOrder po) {
        return isPartialDelivered(po) || isFullyDelivered(po);
    }

    private String normalizeStatus(String rawStatus) {
        return rawStatus.trim()
                .toUpperCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');
    }

    private List<PurchaseOrder> fetchEligibleOrdersForVendorUser(User vendorUser) {
        if (vendorUser == null || vendorUser.getId() == null) {
            return Collections.emptyList();
        }

        List<PurchaseOrder> orders = poRepository.findByVendorId(vendorUser.getId());
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }

        List<PurchaseOrder> eligibleOrders = new ArrayList<>();
        Set<Long> seenPoIds = new HashSet<>();

        for (PurchaseOrder po : orders) {
            if (!isEligibleDeliveryPo(po)) {
                continue;
            }
            if (po.getId() != null) {
                if (seenPoIds.add(po.getId())) {
                    eligibleOrders.add(po);
                }
            } else {
                eligibleOrders.add(po);
            }
        }
        return eligibleOrders;
    }

    private String buildVendorMetricsContext(String requestedBy, List<User> vendorUsers) {
        if (vendorUsers == null || vendorUsers.isEmpty()) {
            return "No VENDOR role users found in users table for procurement user: " + requestedBy;
        }

        StringBuilder context = new StringBuilder();
        context.append("Requested By Procurement User: ").append(requestedBy)
                .append(" | Vendor Pool Source: users table (role = VENDOR)\n")
                .append("Filter: ONLY Purchase Orders with Partial Delivered or Fully Delivered status (Completed & Cancelled POs excluded)\n")
                .append("Includes all DeliveryRecord attributes (deliveryDate, quantityReceived, deliveryStatus, isDamaged, remarks, unitPrice, priceAtDelivery)\n");

        for (User vendorUser : vendorUsers) {
            List<PurchaseOrder> eligibleOrders = fetchEligibleOrdersForVendorUser(vendorUser);
            context.append(summarizeVendorDeliveries(vendorUser, eligibleOrders));
        }

        return context.toString();
    }

    private String summarizeVendorDeliveries(User vendorUser, List<PurchaseOrder> eligibleOrders) {
        String vendorLabel = resolveVendorDisplayName(vendorUser);

        long totalEligiblePos = eligibleOrders.size();
        System.out.println(eligibleOrders.size());
        long fullyDeliveredPos = 0;
        long partiallyDeliveredPos = 0;

        long totalDeliveryRecords = 0;
        long totalQuantityReceived = 0;
        long damagedDeliveryCount = 0;
        double totalDeliveryValue = 0.0;
        double totalUnitPriceSum = 0.0;
        long unitPriceSamples = 0;

        List<String> deliveryStatuses = new ArrayList<>();
        List<String> deliveryDates = new ArrayList<>();
        List<String> remarksList = new ArrayList<>();

        for (PurchaseOrder po : eligibleOrders) {
            if (isFullyDelivered(po)) {
                fullyDeliveredPos++;
            } else if (isPartialDelivered(po)) {
                partiallyDeliveredPos++;
            }

            List<DeliveryRecord> deliveries = po.getDeliveries();
            if (deliveries != null) {
                for (DeliveryRecord dr : deliveries) {
                    totalDeliveryRecords++;

                    if (dr.getQuantityReceived() != null) {
                        totalQuantityReceived += dr.getQuantityReceived();
                    }
                    if (Boolean.TRUE.equals(dr.getIsDamaged())) {
                        damagedDeliveryCount++;
                    }
                    if (dr.getPriceAtDelivery() != null) {
                        totalDeliveryValue += dr.getPriceAtDelivery();
                    } else if (dr.getQuantityReceived() != null && dr.getUnitPrice() != null) {
                        totalDeliveryValue += dr.getQuantityReceived() * dr.getUnitPrice();
                    }
                    if (dr.getUnitPrice() != null) {
                        totalUnitPriceSum += dr.getUnitPrice();
                        unitPriceSamples++;
                    }
                    if (dr.getDeliveryStatus() != null && !dr.getDeliveryStatus().isBlank()) {
                        deliveryStatuses.add(dr.getDeliveryStatus().trim());
                    }
                    if (dr.getDeliveryDate() != null) {
                        deliveryDates.add(dr.getDeliveryDate().toString());
                    }
                    if (dr.getRemarks() != null && !dr.getRemarks().isBlank()) {
                        remarksList.add(dr.getRemarks().trim());
                    }
                }
            }
        }

        double fullDeliveryShare = (totalEligiblePos > 0)
                ? (fullyDeliveredPos * 100.0) / totalEligiblePos
                : 0.0;
        double avgUnitPrice = (unitPriceSamples > 0)
                ? totalUnitPriceSum / unitPriceSamples
                : 0.0;

        String statusSummary = deliveryStatuses.isEmpty() ? "None" : String.join(", ", deliveryStatuses);
        String dateSummary = deliveryDates.isEmpty() ? "None" : String.join(", ", deliveryDates);
        String remarksSummary = remarksList.isEmpty() ? "None" : String.join(" | ", remarksList);

        return String.format(
                "- Vendor: %s (User ID: %s) | Eligible POs (Partial+Full): %d | Fully Delivered POs: %d (%.1f%%) | Partially Delivered POs: %d | Delivery Records: %d | Total Qty Received: %d | Damaged Deliveries: %d | Avg Unit Price: %.2f | Total Delivery Value: %.2f | Delivery Statuses: [%s] | Delivery Dates: [%s] | Remarks: [%s]%n",
                vendorLabel,
                vendorUser.getId(),
                totalEligiblePos,
                fullyDeliveredPos,
                fullDeliveryShare,
                partiallyDeliveredPos,
                totalDeliveryRecords,
                totalQuantityReceived,
                damagedDeliveryCount,
                avgUnitPrice,
                totalDeliveryValue,
                statusSummary,
                dateSummary,
                remarksSummary
        );
    }

    private String buildPrompt(String requestedBy, String vendorMetricsContext) {
        return """
                You are an expert Enterprise Procurement Analyst helping procurement user '%s' rank the TOP %d performing vendors from the users table.
                Evaluate vendors STRICTLY based on:
                1. Vendor history & delivery performance rate from eligible Purchase Orders (ONLY Partial Delivered and Fully Delivered POs; Completed and Cancelled POs are excluded).
                2. Full delivery track record and all DeliveryRecord attributes (fully delivered POs vs partially delivered POs, delivery dates, quantities received, delivery statuses, damage flags, remarks, unit price, and delivery value).

                Do NOT use quote prices or bidding amounts. Never output "N/A".
                Rank best performers first (rank 1 = best, up to %d vendors; if fewer than %d vendors exist, include all available).

                %s

                Return ONLY up to %d lines, one vendor per line, in this exact format:
                Rank ||| VendorName ||| PerformanceAndFullDeliverySummary ||| RiskAssessment
                """.formatted(requestedBy, TOP_LIMIT, TOP_LIMIT, TOP_LIMIT, vendorMetricsContext, TOP_LIMIT);
    }

    private String callOllamaModel(String prompt) {
        if (chatClient == null) {
            return "";
        }
        String rawResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        if (rawResponse == null || rawResponse.isBlank()) {
            return "";
        }
        return rawResponse;
    }

    private String cleanSegment(String segment, String fallback) {
        if (segment == null || segment.isBlank()) {
            return fallback;
        }
        String trimmed = segment.trim();
        if (trimmed.isEmpty() || "N/A".equalsIgnoreCase(trimmed)) {
            return fallback;
        }
        return trimmed;
    }

    private int parseRank(String rawRank, int defaultRank) {
        if (rawRank == null || rawRank.isBlank()) {
            return defaultRank;
        }
        String digitsOnly = rawRank.replaceAll("[^0-9]", "");
        if (digitsOnly.isEmpty()) {
            return defaultRank;
        }
        try {
            int parsed = Integer.parseInt(digitsOnly);
            return parsed > 0 ? parsed : defaultRank;
        } catch (NumberFormatException ex) {
            return defaultRank;
        }
    }

    private List<TopVendorItem> parseTopVendorsResponse(List<User> vendorUsers, String aiRawResponse) {
        Map<String, Long> nameToUserId = new HashMap<>();
        if (vendorUsers != null) {
            for (User u : vendorUsers) {
                nameToUserId.put(resolveVendorDisplayName(u).toLowerCase(Locale.ROOT), u.getId());
            }
        }

        List<TopVendorItem> result = new ArrayList<>();
        if (aiRawResponse != null && !aiRawResponse.isBlank()) {
            String[] lines = aiRawResponse.split("\\R");
            for (String line : lines) {
                if (result.size() >= TOP_LIMIT) {
                    break;
                }
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || !trimmedLine.contains("|||")) {
                    continue;
                }
                String[] parts = trimmedLine.split("\\|\\|\\|");
                if (parts.length < 2) {
                    continue;
                }

                int rank = parseRank(parts[0], result.size() + 1);
                String vendorName = cleanSegment(parts[1], "Vendor #" + (result.size() + 1));
                String summary = cleanSegment(
                        parts.length > 2 ? parts[2] : null,
                        "Evaluated on Partial/Fully Delivered POs and DeliveryRecord metrics."
                );
                String risk = cleanSegment(
                        parts.length > 3 ? parts[3] : null,
                        "Moderate Risk"
                );

                Long matchedUserId = nameToUserId.get(vendorName.toLowerCase(Locale.ROOT));
                result.add(new TopVendorItem(rank, matchedUserId, vendorName, summary, risk));
            }
        }

        if (result.isEmpty() && vendorUsers != null && !vendorUsers.isEmpty()) {
            int limit = Math.min(TOP_LIMIT, vendorUsers.size());
            for (int i = 0; i < limit; i++) {
                User u = vendorUsers.get(i);
                result.add(new TopVendorItem(
                        i + 1,
                        u.getId(),
                        resolveVendorDisplayName(u),
                        "Fallback ranking from users table; verify Partial/Fully Delivered POs and delivery records.",
                        "Moderate Risk"
                ));
            }
        }

        return result;
    }
}