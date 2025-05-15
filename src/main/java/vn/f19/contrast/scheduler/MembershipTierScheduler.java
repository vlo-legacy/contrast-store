package vn.f19.contrast.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import vn.f19.contrast.dto.ApiResponse;
import vn.f19.contrast.repository.OrderRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class MembershipTierScheduler {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    
    @Value("${contrast.services.membership.url}")
    private String membershipServiceUrl;
    
    @Value("${contrast.services.membership.api-key}")
    private String membershipApiKey;
    
    /**
     * Scheduled job that runs on the 1st day of each month at 3:00 AM
     * Checks for members who haven't placed orders in the last 3 months and reduces their tier
     */
    @Scheduled(cron = "0 0 3 1 * ?")
    public void checkAndReduceInactiveMemberTiers() {
        log.info("Starting scheduled job to check and reduce inactive member tiers");
        
        try {
            // Get the date 3 months ago
            LocalDateTime threeMonthsAgo = LocalDateTime.now().minusMonths(3);
            // Convert LocalDateTime to Date for repository method
            Date threeMonthsAgoDate = Date.from(threeMonthsAgo.atZone(ZoneId.systemDefault()).toInstant());
            
            // Find all unique user IDs who placed orders in the last 3 months
            List<String> activeUserIds = orderRepository.findDistinctUserIdsWithOrdersAfter(threeMonthsAgoDate);
            log.info("Found {} active users with orders in the last 3 months", activeUserIds.size());
            
            // Call the membership service to reduce tiers for inactive members
            // First, we'll call an endpoint that reduces all inactive members' tiers
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-API-KEY", membershipApiKey);
            
            String url = membershipServiceUrl + "/v1/membership/members/reduce-inactive-tiers";
            
            ResponseEntity<ApiResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(headers),
                    ApiResponse.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
                int membersReduced = (int) data.get("membersReduced");
                log.info("Successfully reduced tier for {} inactive members", membersReduced);
            } else {
                log.error("Failed to reduce tiers for inactive members. Response: {}", response);
            }
            
        } catch (Exception e) {
            log.error("Error occurred during membership tier check and reduction", e);
        }
    }
}