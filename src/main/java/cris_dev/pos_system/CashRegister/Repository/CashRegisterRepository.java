package cris_dev.pos_system.CashRegister.Repository;

import cris_dev.pos_system.CashRegister.Model.Entity.CashRegisterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CashRegisterRepository extends JpaRepository<CashRegisterEntity, UUID> {
    @Modifying
    @Query("""
                UPDATE CashRegisterEntity cr
                SET cr.softDelete = CURRENT_TIMESTAMP, cr.status = 'I'
                WHERE cr.id = :id
            """)
    Integer softDelete(@Param("id") UUID id);

    @Modifying
    @Query("""
                UPDATE CashRegisterEntity cr
                SET cr.softDelete = null, cr.status = 'I'
                WHERE cr.id = :id
            """)
    Integer restoreSoftDelete(@Param("id") UUID id);

    @Query("""
                SELECT cr
                FROM CashRegisterEntity cr
                WHERE cr.id = :id AND cr.status = 'I' AND cr.softDelete IS NULL
            """)
    Optional<CashRegisterEntity> cashRegisterOpen(@Param("id") UUID id);

    boolean existsByName(String name);

    boolean existsByIdAndSoftDeleteIsNull(UUID id);

    boolean existsByIdAndSoftDeleteIsNotNull(UUID id);

    List<CashRegisterEntity> findBySoftDeleteIsNullOrderByStatusDesc();

    List<CashRegisterEntity> findBySoftDeleteIsNotNull();

    List<CashRegisterEntity> findByStatusAndSoftDeleteIsNull(String status);

    boolean existsByIdAndStatus(
            UUID id,
            String status);
}
