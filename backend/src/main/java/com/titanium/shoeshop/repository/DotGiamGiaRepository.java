package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.DotGiamGia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DotGiamGiaRepository extends JpaRepository<DotGiamGia, Long> {
    Optional<DotGiamGia> findByTenChienDich(String tenChienDich);

    @Query("SELECT DISTINCT d FROM DotGiamGia d " +
           "LEFT JOIN d.sanPhamChiTiets v " +
           "WHERE (:keyword IS NULL OR " +
           "LOWER(d.tenChienDich) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.maSku) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(v.sanPham.tenSanPham) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR :status = 'all' OR " +
           "  (:status = 'active' AND d.trangThai = 1 AND d.ngayBatDau <= CURRENT_TIMESTAMP AND d.ngayKetThuc >= CURRENT_TIMESTAMP) OR " +
           "  (:status = 'upcoming' AND d.trangThai = 1 AND d.ngayBatDau > CURRENT_TIMESTAMP) OR " +
           "  (:status = 'expired' AND d.trangThai = 1 AND d.ngayKetThuc < CURRENT_TIMESTAMP) OR " +
           "  (:status = 'inactive' AND d.trangThai = 0)" +
           ") AND " +
           "(:variantId IS NULL OR v.id = :variantId) AND " +
           "(:startDate IS NULL OR d.ngayBatDau >= :startDate) AND " +
           "(:endDate IS NULL OR d.ngayKetThuc <= :endDate)")
    Page<DotGiamGia> searchPromotions(
           @Param("keyword") String keyword,
           @Param("status") String status,
           @Param("variantId") Long variantId,
           @Param("startDate") LocalDateTime startDate,
           @Param("endDate") LocalDateTime endDate,
           Pageable pageable);

    @Query("SELECT DISTINCT d FROM DotGiamGia d LEFT JOIN FETCH d.sanPhamChiTiets v WHERE d.trangThai = 1 AND d.ngayBatDau <= :now AND d.ngayKetThuc >= :now")
    List<DotGiamGia> findActivePromotions(@Param("now") LocalDateTime now);

    @Query("SELECT DISTINCT v.id FROM DotGiamGia d JOIN d.sanPhamChiTiets v")
    List<Long> findAllPromotionVariantIds();
}

