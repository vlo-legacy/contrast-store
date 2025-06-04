package vn.f19.contrast.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import vn.f19.contrast.dto.res.ResponseDto;

@FeignClient(name = "user-service", url = "${service.user.url}")
public interface UserClient {
    @GetMapping("/v1/users/statistics")
    ResponseEntity<ResponseDto> getStatistics();
} 