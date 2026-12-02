package ma.amrani.orderservice.clients;

import ma.amrani.orderservice.dtos.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "cart-service")
public interface CartClient {

    @GetMapping("/cart")
    CartResponse getCart(@RequestHeader("Authorization") String authorizationHeader);

    @DeleteMapping("/cart")
    void clearCart(@RequestHeader("Authorization") String authorizationHeader);
}
