package ma.amrani.cartservice.dtos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CartResponse(
        UUID id,
        List<CartItemResponse> items,
        Integer totalItems,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
