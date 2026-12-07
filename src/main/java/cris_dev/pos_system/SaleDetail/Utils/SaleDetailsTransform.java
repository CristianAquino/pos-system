package cris_dev.pos_system.SaleDetail.Utils;

import cris_dev.pos_system.SaleDetail.Model.DTO.Response.SaleDetailResponse;
import cris_dev.pos_system.SaleDetail.Model.Entity.SaleDetailEntity;

import java.util.List;

public class SaleDetailsTransform {

    public static SaleDetailResponse saleDetail(SaleDetailEntity entity) {
        return new SaleDetailResponse(
                entity.getId(),
                entity.getProduct().getName(),
                entity.getQuantity(),
                entity.getUnitPrice(),
                entity.getAmount());
    }

    public static List<SaleDetailResponse> saleDetailList(List<SaleDetailEntity> entity) {
        return entity.stream().map(SaleDetailsTransform::saleDetail).toList();
    }
}
