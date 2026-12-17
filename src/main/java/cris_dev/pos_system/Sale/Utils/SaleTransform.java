package cris_dev.pos_system.Sale.Utils;

import cris_dev.pos_system.Sale.Model.DTO.Response.SaleResponse;
import cris_dev.pos_system.Sale.Model.Entity.SaleEntity;

public class SaleTransform {
    public static SaleResponse sales(SaleEntity entity) {
        return new SaleResponse(
                entity.getId(),
                entity.getUser().getFullName(),
                entity.getCashOpening().getCashRegister().getName(),
                entity.getPaymentMethod().getName(),
                entity.getSubtotal(),
                entity.getPtax(),
                entity.getTax(),
                entity.getTotal());
    }
}
