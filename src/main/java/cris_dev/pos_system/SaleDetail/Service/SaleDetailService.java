package cris_dev.pos_system.SaleDetail.Service;

import cris_dev.pos_system.SaleDetail.Model.DTO.Response.SaleDetailResponse;

import java.util.List;
import java.util.UUID;

public interface SaleDetailService {
    List<SaleDetailResponse> saleDetail(UUID id);
}
