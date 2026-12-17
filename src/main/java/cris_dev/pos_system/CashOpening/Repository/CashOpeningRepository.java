package cris_dev.pos_system.CashOpening.Repository;

import cris_dev.pos_system.CashOpening.Model.Entity.CashOpeningEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CashOpeningRepository extends JpaRepository<CashOpeningEntity, UUID> {
    boolean existsByCashRegisterIdAndStatus(
            UUID cashRegisterId,
            String status);

    boolean existsByCashRegisterId(UUID cashRegisterId);

    @Query("""
                SELECT co
                FROM CashOpeningEntity co
                INNER JOIN co.user us
                INNER JOIN co.cashRegister cr
                WHERE (:status IS NULL OR co.status = :status)
            """)
    Page<CashOpeningEntity> findCashOpeningsActive(
            @Param("status") String status,
            Pageable pageable);

    boolean existsByUser_IdAndStatus(
            UUID id,
            String status);
}
