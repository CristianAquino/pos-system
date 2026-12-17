package cris_dev.pos_system.CashOpening.Service;

import cris_dev.pos_system.CashOpening.Model.DTO.Request.CashOpeningCreateRequest;
import cris_dev.pos_system.CashOpening.Model.DTO.Response.CashOpeningResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CashOpeningService {
    Page<CashOpeningResponse> allCashOpeningHistory(Pageable pageable);

    Page<CashOpeningResponse> allCashOpeningActive(Pageable pageable);

    String createCashOpening(CashOpeningCreateRequest payload);

    String closedCashOpening(UUID id);
}
