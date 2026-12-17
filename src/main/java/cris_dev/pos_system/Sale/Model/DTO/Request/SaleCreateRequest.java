package cris_dev.pos_system.Sale.Model.DTO.Request;

import java.util.List;
import java.util.UUID;

public record SaleCreateRequest(
        UUID user_id,
        UUID cash_op,
        Long payment_id,
        List<ProductRequest> products) {
    public record ProductRequest(
            Long id,
            Integer quantity) {
    }
}
