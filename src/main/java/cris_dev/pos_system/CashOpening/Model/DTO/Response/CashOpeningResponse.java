package cris_dev.pos_system.CashOpening.Model.DTO.Response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CashOpeningResponse(
        UUID id,
        BigDecimal openingAmount,
        OffsetDateTime openedAt,
        OffsetDateTime closedAt,
        BigDecimal closingAmount,
        String status,
        UserResponse user,
        CashRegisterResponse cashRegister) {
    public record UserResponse(
            UUID id,
            String name,
            String fatherLastName,
            String motherLastName,
            String fullName) {
    }

    public record CashRegisterResponse(
            UUID id,
            String name) {
    }
}
