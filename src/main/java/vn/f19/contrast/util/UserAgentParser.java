package vn.f19.contrast.util;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class to parse User-Agent strings and extract useful information
 * about the client's browser, operating system, and device.
 */
public class UserAgentParser {

    // Pattern to identify major browsers
    private static final Pattern BROWSER_PATTERN = Pattern.compile(
            "(Chrome|Firefox|Safari|Edge|Opera|MSIE|Trident)(?:/|\\s+)(\\d+\\.\\d+)",
            Pattern.CASE_INSENSITIVE
    );

    // Pattern to identify operating systems
    private static final Pattern OS_PATTERN = Pattern.compile(
            "(Windows NT|Mac OS X|Android|iOS|Linux|iPhone OS)(?:[ /-])(\\d+(?:\\.\\d+)*)",
            Pattern.CASE_INSENSITIVE
    );

    // Pattern to identify mobile devices
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
            "(iPhone|iPad|Android|Mobile|Tablet)",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Parse a User-Agent string and extract browser, OS, and device information.
     *
     * @param userAgent The User-Agent string from the HTTP request
     * @return A map containing parsed information
     */
    public static Map<String, String> parseUserAgent(String userAgent) {
        Map<String, String> result = new HashMap<>();
        
        if (userAgent == null || userAgent.isEmpty()) {
            result.put("browser", "Unknown");
            result.put("browserVersion", "Unknown");
            result.put("os", "Unknown");
            result.put("osVersion", "Unknown");
            result.put("deviceType", "Unknown");
            return result;
        }
        
        // Extract browser information
        Matcher browserMatcher = BROWSER_PATTERN.matcher(userAgent);
        if (browserMatcher.find()) {
            String browser = browserMatcher.group(1);
            String version = browserMatcher.group(2);
            
            // Handle special case for IE/Trident
            if (browser.equals("Trident")) {
                browser = "Internet Explorer";
            }
            
            result.put("browser", browser);
            result.put("browserVersion", version);
        } else {
            result.put("browser", "Unknown");
            result.put("browserVersion", "Unknown");
        }
        
        // Extract OS information
        Matcher osMatcher = OS_PATTERN.matcher(userAgent);
        if (osMatcher.find()) {
            String os = osMatcher.group(1);
            String version = osMatcher.group(2);
            
            // Normalize OS names
            if (os.equals("Windows NT")) {
                os = "Windows";
            } else if (os.equals("iPhone OS")) {
                os = "iOS";
            }
            
            result.put("os", os);
            result.put("osVersion", version);
        } else {
            result.put("os", "Unknown");
            result.put("osVersion", "Unknown");
        }
        
        // Determine device type
        Matcher mobileMatcher = MOBILE_PATTERN.matcher(userAgent);
        if (mobileMatcher.find()) {
            String deviceMatch = mobileMatcher.group(1);
            if (deviceMatch.equalsIgnoreCase("iPhone") || deviceMatch.equalsIgnoreCase("Android") ||
                deviceMatch.equalsIgnoreCase("Mobile")) {
                result.put("deviceType", "Mobile");
            } else if (deviceMatch.equalsIgnoreCase("iPad") || deviceMatch.equalsIgnoreCase("Tablet")) {
                result.put("deviceType", "Tablet");
            }
        } else {
            result.put("deviceType", "Desktop");
        }
        
        return result;
    }
} 