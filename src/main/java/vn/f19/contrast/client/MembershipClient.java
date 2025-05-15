package vn.f19.contrast.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "contrast-membership", url = "${service.membership.url}")
public interface MembershipClient {
    
    @PatchMapping("/v1/vouchers/member/use/code/{code}")
    ResponseEntity<?> useVoucherByCode(
            @PathVariable String code, 
            @RequestParam(required = false) String reference);
            
    @PatchMapping("/v1/membership/members/reduce-tier/{userId}")
    ResponseEntity<?> reduceMemberTier(
            @PathVariable String userId,
            @RequestParam(required = false) String reason);
} 