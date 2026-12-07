package cris_dev.pos_system.SaleDetail.Model.DTO.Response;

import java.math.BigDecimal;

public record SaleDetailResponse(
        Long id,
        String product_name,
        Integer quantity,
        BigDecimal unit_price,
        BigDecimal amount) {
}
