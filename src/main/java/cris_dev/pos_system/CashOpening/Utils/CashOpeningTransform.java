package cris_dev.pos_system.CashOpening.Utils;

import cris_dev.pos_system.CashOpening.Model.DTO.Response.CashOpeningResponse;
import cris_dev.pos_system.CashOpening.Model.Entity.CashOpeningEntity;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class CashOpeningTransform {

    public static CashOpeningResponse cashOpenings(CashOpeningEntity entity) {
        return new CashOpeningResponse(
                entity.getId(),
                entity.getOpeningAmount(),
                entity.getOpenedAt(),
                entity.getClosedAt(),
                entity.getClosingAmount(),
                entity.getStatus(),
                new CashOpeningResponse.UserResponse(
                        entity.getUser().getId(),
                        entity.getUser().getName(),
                        entity.getUser().getFatherLastName(),
                        entity.getUser().getMotherLastName(),
                        entity.getUser().getFullName()),
                new CashOpeningResponse.CashRegisterResponse(
                        entity.getCashRegister().getId(),
                        entity.getCashRegister().getName()));
    }
}
