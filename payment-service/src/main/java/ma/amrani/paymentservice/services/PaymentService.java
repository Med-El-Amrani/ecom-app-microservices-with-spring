package ma.amrani.paymentservice.services;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import ma.amrani.paymentservice.clients.OrderClient;
import ma.amrani.paymentservice.dtos.OrderSummary;
import ma.amrani.paymentservice.dtos.PaymentRequest;
import ma.amrani.paymentservice.dtos.PaymentResponse;
import ma.amrani.paymentservice.entities.Payment;
import ma.amrani.paymentservice.entities.PaymentStatus;
import ma.amrani.paymentservice.repositories.PaymentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;

    private static final List<String> PAYABLE_STATUSES = List.of("PENDING", "CONFIRMED");

    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request, String authHeader) {
        if (request.idempotencyKey() != null) {
            var existing = paymentRepository.findByIdempotencyKey(request.idempotencyKey());
            if (existing.isPresent()) {
                return toResponse(existing.get(), null);
            }
        }

        paymentRepository.findByOrderId(request.orderId())
                .ifPresent(existing -> {
                    if (existing.getStatus() != PaymentStatus.FAILED) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "A payment already exists for order: " + request.orderId());
                    }
                });

        OrderSummary order = orderClient.getOrder(request.orderId(), authHeader);

        if (!PAYABLE_STATUSES.contains(order.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Order cannot be paid in its current status: " + order.status());
        }

        // Create PaymentIntent in Stripe — amount must be in smallest currency unit (cents)
        PaymentIntent intent;
        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(order.totalAmount().movePointRight(2).longValue())
                    .setCurrency(order.currency().toLowerCase())
                    .addPaymentMethodType("card")
                    .putMetadata("orderId", request.orderId().toString())
                    .build();
            intent = PaymentIntent.create(params);
        } catch (StripeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Payment provider error: " + ex.getMessage());
        }

        Payment payment = new Payment();
        payment.setOrderId(request.orderId());
        payment.setAmount(order.totalAmount());
        payment.setCurrency(order.currency());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setIdempotencyKey(request.idempotencyKey());
        payment.setProviderPaymentId(intent.getId());

        try {
            Payment saved = paymentRepository.save(payment);
            return toResponse(saved, intent.getClientSecret());
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A payment already exists for order: " + request.orderId());
        }
    }

    public PaymentResponse getPayment(UUID id) {
        return paymentRepository.findById(id)
                .map(p -> toResponse(p, null))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found: " + id));
    }

    public PaymentResponse getPaymentByOrder(UUID orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(p -> toResponse(p, null))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No payment found for order: " + orderId));
    }

    private PaymentResponse toResponse(Payment payment, String clientSecret) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getIdempotencyKey(),
                clientSecret,
                payment.getCreatedAt()
        );
    }
}
