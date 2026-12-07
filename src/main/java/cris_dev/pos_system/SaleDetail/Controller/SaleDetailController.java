package cris_dev.pos_system.SaleDetail.Controller;

import cris_dev.pos_system.SaleDetail.Model.DTO.Response.SaleDetailResponse;
import cris_dev.pos_system.SaleDetail.Service.SaleDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("sale_detail")
public class SaleDetailController {

    private final SaleDetailService saleDetailService;

    @GetMapping("{id}")
    public ResponseEntity<List<SaleDetailResponse>> saleDetail(
            @PathVariable UUID id) {
        List<SaleDetailResponse> saleDetail = saleDetailService.saleDetail(id);
        return ResponseEntity.status(HttpStatus.OK).body(saleDetail);
    }
}
