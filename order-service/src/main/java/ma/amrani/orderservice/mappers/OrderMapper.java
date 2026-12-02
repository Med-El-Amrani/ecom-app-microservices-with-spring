package ma.amrani.orderservice.mappers;

import ma.amrani.orderservice.dtos.OrderItemResponse;
import ma.amrani.orderservice.dtos.OrderResponse;
import ma.amrani.orderservice.dtos.OrderSummaryResponse;
import ma.amrani.orderservice.dtos.ShippingAddressResponse;
import ma.amrani.orderservice.entities.Order;
import ma.amrani.orderservice.entities.OrderItem;
import ma.amrani.orderservice.entities.ShippingAddressSnapshot;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getOrderItems().stream()
                .map(this::toItemResponse)
                .toList();

        ShippingAddressResponse shippingAddress = order.getShippingAddress() != null
                ? toAddressResponse(order.getShippingAddress())
                : null;

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getSubtotal(),
                order.getDiscount(),
                order.getShippingCost(),
                order.totalAmount(),
                order.getCurrency(),
                order.getCouponCode(),
                order.getCreatedAt(),
                items,
                shippingAddress
        );
    }

    public OrderSummaryResponse toSummaryResponse(Order order) {
        return new OrderSummaryResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.totalAmount(),
                order.getCurrency(),
                order.getCreatedAt()
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getVariantId(),
                item.getProductName(),
                item.getSku(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.lineTotal(),
                item.getCurrency()
        );
    }

    private ShippingAddressResponse toAddressResponse(ShippingAddressSnapshot address) {
        return new ShippingAddressResponse(
                address.getFullName(),
                address.getStreet(),
                address.getCity(),
                address.getPostalCode(),
                address.getCountry(),
                address.getPhone()
        );
    }
}
