package ma.amrani.paymentservice.clients;

import ma.amrani.paymentservice.dtos.OrderSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "order-service")
public interface OrderClient {

    @GetMapping("/orders/{id}")
    OrderSummary getOrder(@PathVariable UUID id, @RequestHeader("Authorization") String authHeader);
}
