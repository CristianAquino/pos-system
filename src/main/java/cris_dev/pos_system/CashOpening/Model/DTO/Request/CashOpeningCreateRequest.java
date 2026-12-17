package cris_dev.pos_system.CashOpening.Model.DTO.Request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CashOpeningCreateRequest(
        @NotNull
        UUID user_id,
        @NotNull
        UUID cash_register_id,
        @Positive
        BigDecimal opening_amount) {
}
