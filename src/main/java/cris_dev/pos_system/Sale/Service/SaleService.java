package cris_dev.pos_system.Sale.Service;

import cris_dev.pos_system.Sale.Model.DTO.Request.SaleCreateRequest;
import cris_dev.pos_system.Sale.Model.DTO.Response.SaleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SaleService {

    Page<SaleResponse> getAllSales(
            String cash_register,
            String payment_method,
            Pageable pageable);

    String createSale(SaleCreateRequest payload);
}
