package cris_dev.pos_system.Sale.Model.DTO.Response;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleResponse(
        UUID id,
        String employer_name,
        String cash_register_name,
        String payment_method,
        BigDecimal subtotal,
        Integer ptax,
        BigDecimal tax,
        BigDecimal total) {
}
