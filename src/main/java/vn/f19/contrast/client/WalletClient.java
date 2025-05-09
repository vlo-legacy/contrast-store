package vn.f19.contrast.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vn.f19.contrast.dto.req.PaymentReqDto;

@FeignClient(name = "contrast-wallet", url = "${service.wallet.url}")
public interface WalletClient {
    
    @PostMapping("/v1/wallet/payment")
    ResponseEntity<?> createPayment(@RequestBody PaymentReqDto paymentReqDto);
    
    @PostMapping("/v1/wallet/payment-and-deposit")
    ResponseEntity<?> createPaymentAndDeposit(@RequestBody PaymentReqDto paymentReqDto);
    
    @PostMapping("/v1/wallet/refund/order/{orderId}")
    ResponseEntity<?> refundOrder(@PathVariable("orderId") Long orderId);
} 