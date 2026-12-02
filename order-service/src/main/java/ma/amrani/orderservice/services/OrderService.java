package ma.amrani.orderservice.services;

import lombok.RequiredArgsConstructor;
import ma.amrani.orderservice.clients.CartClient;
import ma.amrani.orderservice.dtos.*;
import ma.amrani.orderservice.entities.*;
import ma.amrani.orderservice.mappers.OrderMapper;
import ma.amrani.orderservice.repositories.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse checkout(String customerId, OrderRequest request, String authHeader) {
        CartResponse cart = cartClient.getCart(authHeader);

        if (cart.items() == null || cart.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setOrderNumber(generateOrderNumber());
        order.setCouponCode(request.couponCode());
        order.setCurrency(cart.items().get(0).currency());

        cart.items().forEach(cartItem -> {
            OrderItem item = new OrderItem();
            item.setProductId(cartItem.productId());
            item.setVariantId(cartItem.variantId());
            item.setProductName(cartItem.productName());
            item.setSku(cartItem.sku());
            item.setUnitPrice(cartItem.unitPrice());
            item.setCurrency(cartItem.currency());
            item.setQuantity(cartItem.quantity());
            item.setOrder(order);
            order.getOrderItems().add(item);
        });

        BigDecimal subtotal = order.getOrderItems().stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setSubtotal(subtotal);
        order.setDiscount(BigDecimal.ZERO);
        order.setShippingCost(BigDecimal.ZERO);

        ShippingAddressSnapshot address = new ShippingAddressSnapshot();
        address.setFullName(request.shippingAddress().fullName());
        address.setStreet(request.shippingAddress().street());
        address.setCity(request.shippingAddress().city());
        address.setPostalCode(request.shippingAddress().postalCode());
        address.setCountry(request.shippingAddress().country());
        address.setPhone(request.shippingAddress().phone());
        address.setOrder(order);
        order.setShippingAddress(address);

        Order savedOrder = orderRepository.save(order);
        cartClient.clearCart(authHeader);

        return orderMapper.toResponse(savedOrder);
    }

    public Page<OrderSummaryResponse> getOrders(String customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(customerId, pageable)
                .map(orderMapper::toSummaryResponse);
    }

    public OrderResponse getOrderById(String customerId, UUID id) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getCustomerId().equals(customerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(String customerId, UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getCustomerId().equals(customerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot cancel order with status: " + order.getStatus());
        }

        order.cancel("Cancelled by customer");
        return orderMapper.toResponse(orderRepository.save(order));
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
