package cris_dev.pos_system.Sale.Controller;

import cris_dev.pos_system.Sale.Model.DTO.Request.SaleCreateRequest;
import cris_dev.pos_system.Sale.Model.DTO.Response.SaleResponse;
import cris_dev.pos_system.Sale.Service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("sale")
public class SaleController {
    private final SaleService saleService;

    @GetMapping("all")
    public ResponseEntity<Page<SaleResponse>> allSales(
            @RequestParam(required = false) String cash_register,
            @RequestParam(required = false) String payment_method,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                page - 1,
                size);
        Page<SaleResponse> sales = saleService.getAllSales(
                cash_register,
                payment_method,
                pageable);
        return ResponseEntity.status(HttpStatus.OK).body(sales);
    }

    @PostMapping("register")
    public ResponseEntity<String> createSale(
            @RequestBody SaleCreateRequest payload) {
        String msg = saleService.createSale(payload);
        return ResponseEntity.status(HttpStatus.OK).body(msg);
    }

    @PutMapping("revert")
    public ResponseEntity<String> revertSale() {
        return ResponseEntity.status(HttpStatus.OK).body("hello");
    }

    @PutMapping("cancel")
    public ResponseEntity<String> cancelSale() {
        return ResponseEntity.status(HttpStatus.OK).body("hello");
    }
}
