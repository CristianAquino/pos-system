package cris_dev.pos_system.SaleDetail.Service.Impl;

import cris_dev.pos_system.SaleDetail.Model.DTO.Response.SaleDetailResponse;
import cris_dev.pos_system.SaleDetail.Model.Entity.SaleDetailEntity;
import cris_dev.pos_system.SaleDetail.Repository.SaleDetailRepository;
import cris_dev.pos_system.SaleDetail.Service.SaleDetailService;
import cris_dev.pos_system.SaleDetail.Utils.SaleDetailsTransform;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SaleDetailServiceImpl implements SaleDetailService {

    private final SaleDetailRepository saleDetailRepository;

    @Override
    public List<SaleDetailResponse> saleDetail(UUID id) {
        List<SaleDetailEntity> sd = saleDetailRepository.findSaleDetail(id);
        return SaleDetailsTransform.saleDetailList(sd);
    }
}
