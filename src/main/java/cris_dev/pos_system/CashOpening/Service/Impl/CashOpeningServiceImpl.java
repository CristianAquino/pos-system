package cris_dev.pos_system.CashOpening.Service.Impl;

import cris_dev.pos_system.CashOpening.Model.DTO.Request.CashOpeningCreateRequest;
import cris_dev.pos_system.CashOpening.Model.DTO.Response.CashOpeningResponse;
import cris_dev.pos_system.CashOpening.Model.Entity.CashOpeningEntity;
import cris_dev.pos_system.CashOpening.Repository.CashOpeningRepository;
import cris_dev.pos_system.CashOpening.Service.CashOpeningService;
import cris_dev.pos_system.CashOpening.Utils.CashOpeningTransform;
import cris_dev.pos_system.CashRegister.Model.Entity.CashRegisterEntity;
import cris_dev.pos_system.CashRegister.Repository.CashRegisterRepository;
import cris_dev.pos_system.User.Model.Entity.UserEntity;
import cris_dev.pos_system.User.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CashOpeningServiceImpl implements CashOpeningService {

    final private CashOpeningRepository cashOpeningRepository;
    final private UserRepository userRepository;
    final private CashRegisterRepository cashRegisterRepository;

    @Override
    public Page<CashOpeningResponse> allCashOpeningHistory(Pageable pageable) {
        return cashOpeningRepository.findCashOpeningsActive(
                null,
                pageable).map(CashOpeningTransform::cashOpenings);
    }

    @Override
    public Page<CashOpeningResponse> allCashOpeningActive(Pageable pageable) {
        return cashOpeningRepository.findCashOpeningsActive(
                "A",
                pageable).map(CashOpeningTransform::cashOpenings);
    }

    @Transactional
    @Override
    public String createCashOpening(CashOpeningCreateRequest payload) {
        UUID user = payload.user_id();
        UUID cash_register = payload.cash_register_id();

        if (cashOpeningRepository.existsByUser_IdAndStatus(
                user,
                "A")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Usuario activo, no puede reasignarle una caja sin " + "antes desactivar la caja previamente asignada.");
        }

        UserEntity us = userRepository.findById(user).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "usuario no encontrado"));

        boolean rol = us.getRoles().stream().anyMatch(ur -> ur.getDescription().equals("CAJA"));

        if (!rol) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se le puede asignar una caja a este usuario.");
        }

        CashRegisterEntity cashR = cashRegisterRepository.cashRegisterOpen(cash_register).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "caja registradora no encontrada o se encuentra activa."));

        CashOpeningEntity cashOpening = new CashOpeningEntity();

        cashOpening.setUser(us);
        cashOpening.setCashRegister(cashR);
        cashOpening.setOpeningAmount(Objects.requireNonNullElse(
                payload.opening_amount(),
                BigDecimal.ZERO));

        cashR.setStatus("A");

        cashOpeningRepository.save(cashOpening);
        return "La caja " + cashR.getName() + " ha sido asignada al usuario " + us.getFullName() + " correctamente.";
    }

    @Transactional
    @Override
    public String closedCashOpening(UUID id) {
        CashOpeningEntity cash = cashOpeningRepository.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "caja registradora no encontrada."));
        cash.setClosedAt(OffsetDateTime.now());
        cash.setStatus("I");
        return "Se realizo el cierre de la caja.";
    }
}
