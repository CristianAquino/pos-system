package cris_dev.pos_system.SaleDetail.Repository;

import cris_dev.pos_system.SaleDetail.Model.Entity.SaleDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SaleDetailRepository extends JpaRepository<SaleDetailEntity, Long> {

    @Query("""
                SELECT s
                FROM SaleDetailEntity s
                WHERE s.sale.id = :id 
            """)
    List<SaleDetailEntity> findSaleDetail(
            @Param("id") UUID id);
}
