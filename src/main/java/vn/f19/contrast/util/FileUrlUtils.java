package vn.f19.contrast.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class FileUrlUtils {

    /**
     * Builds a complete file URL based on the current server information
     * @param filePath The relative file path
     * @return Complete URL including server address and port
     */
    public String buildFileUrl(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return null;
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        
        HttpServletRequest request = attributes.getRequest();
        String serverAddress = request.getServerName();
        int serverPort = request.getServerPort();
        String scheme = request.getScheme();
        
        return String.format("%s://%s:%d/v1/file?filePath=%s", 
            scheme, serverAddress, serverPort, filePath);
    }
} 