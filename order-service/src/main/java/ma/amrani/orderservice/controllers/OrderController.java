package ma.amrani.orderservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.amrani.orderservice.dtos.OrderRequest;
import ma.amrani.orderservice.dtos.OrderResponse;
import ma.amrani.orderservice.dtos.OrderSummaryResponse;
import ma.amrani.orderservice.services.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody OrderRequest request,
            @RequestHeader("Authorization") String authHeader) {
        OrderResponse order = orderService.checkout(jwt.getSubject(), request, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping
    public Page<OrderSummaryResponse> getOrders(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return orderService.getOrders(jwt.getSubject(), pageable);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        return orderService.getOrderById(jwt.getSubject(), id);
    }

    @DeleteMapping("/{id}")
    public OrderResponse cancelOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        return orderService.cancelOrder(jwt.getSubject(), id);
    }
}
