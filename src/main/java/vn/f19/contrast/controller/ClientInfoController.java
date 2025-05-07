package vn.f19.contrast.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import vn.f19.contrast.util.UserAgentParser;

@RestController
@RequestMapping("/v1/client-info")
@RequiredArgsConstructor
public class ClientInfoController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getClientInfo(HttpServletRequest request) {
        Map<String, Object> clientInfo = new HashMap<>();
        
        // Get client IP address
        String ipAddress = request.getRemoteAddr();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        
        if (forwardedFor != null && !forwardedFor.isEmpty()) {
            // X-Forwarded-For might contain multiple IPs (client, proxy1, proxy2...)
            // The first one is the original client IP
            ipAddress = forwardedFor.split(",")[0].trim();
        }
        
        
        clientInfo.put("ipAddress", ipAddress);
        
        // Get browser and device info using User-Agent parser
        String userAgent = request.getHeader("User-Agent");
        clientInfo.put("userAgent", userAgent);
        
        // Parse user agent to get detailed browser and device info
        Map<String, String> deviceInfo = UserAgentParser.parseUserAgent(userAgent);
        clientInfo.put("device", deviceInfo);
        
        // Get other relevant headers
        Map<String, String> headers = new HashMap<>();
        request.getHeaderNames().asIterator().forEachRemaining(headerName -> 
            headers.put(headerName, request.getHeader(headerName))
        );
        
        clientInfo.put("headers", headers);
        
        return ResponseEntity.ok(clientInfo);
    }
} 