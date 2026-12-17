package cris_dev.pos_system.Sale.Repository;

import cris_dev.pos_system.Sale.Model.Entity.SaleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SaleRepository extends JpaRepository<SaleEntity, UUID> {
    @Query("""
                SELECT s
                FROM SaleEntity s
                INNER JOIN s.user 
                INNER JOIN s.cashOpening
                INNER JOIN s.paymentMethod
                WHERE (:cash_register IS NULL OR s.cashOpening.cashRegister.name = :cash_register)
                AND (:payment_method IS NULL OR s.paymentMethod.name = :payment_method)
            """)
    Page<SaleEntity> historySales(
            @Param("cash_register") String cash_register,
            @Param("payment_method") String payment_method,
            Pageable pageable);

    boolean existsByPaymentMethodId(Long paymentMethodId);
}
