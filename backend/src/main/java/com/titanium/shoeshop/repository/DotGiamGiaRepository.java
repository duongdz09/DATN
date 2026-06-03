package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.DotGiamGia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DotGiamGiaRepository extends JpaRepository<DotGiamGia, Long> {
    Optional<DotGiamGia> findByTenChienDich(String tenChienDich);

    @Query("SELECT d FROM DotGiamGia d WHERE (:keyword IS NULL OR LOWER(d.tenChienDich) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<DotGiamGia> searchPromotions(@Param("keyword") String keyword, Pageable pageable);
}
