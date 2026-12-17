package cris_dev.pos_system.CashOpening.Controller;

import cris_dev.pos_system.CashOpening.Model.DTO.Request.CashOpeningCreateRequest;
import cris_dev.pos_system.CashOpening.Model.DTO.Response.CashOpeningResponse;
import cris_dev.pos_system.CashOpening.Service.CashOpeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("cash_opening")
public class CashOpeningController {

    private final CashOpeningService cashOpeningService;

    @GetMapping("history")
    public ResponseEntity<Page<CashOpeningResponse>> historyCashOpening(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                page - 1,
                size);
        Page<CashOpeningResponse> cashRegisterResponses = cashOpeningService.allCashOpeningHistory(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(cashRegisterResponses);
    }

    @GetMapping("active")
    public ResponseEntity<Page<CashOpeningResponse>> allCashOpeningActive(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                page - 1,
                size);
        Page<CashOpeningResponse> cashRegisterResponses = cashOpeningService.allCashOpeningActive(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(cashRegisterResponses);
    }

    @PostMapping("opened")
    public ResponseEntity<String> createCashOpening(@RequestBody CashOpeningCreateRequest payload) {
        String msg = cashOpeningService.createCashOpening(payload);
        return ResponseEntity.status(HttpStatus.CREATED).body(msg);
    }

    @PatchMapping("closed/{id}")
    public ResponseEntity<String> closedCashOpening(@PathVariable UUID id) {
        String msg = cashOpeningService.closedCashOpening(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(msg);
    }

    
}
