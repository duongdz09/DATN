package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.SanPham;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPham, Long> {

    Optional<SanPham> findByDuongDanTinh(String duongDanTinh);

    boolean existsByMaSanPham(String maSanPham);

    boolean existsByMaSanPhamAndIdNot(String maSanPham, Long id);

    boolean existsByTenSanPham(String tenSanPham);

    boolean existsByTenSanPhamAndIdNot(String tenSanPham, Long id);

    @Query("SELECT s FROM SanPham s WHERE " +
           "(:keyword IS NULL OR LOWER(s.tenSanPham) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.maSanPham) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.moTaChiTiet) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "EXISTS (SELECT 1 FROM SanPhamChiTiet spct WHERE spct.sanPham = s AND LOWER(spct.maSku) LIKE LOWER(CONCAT('%', :keyword, '%')))) AND " +
           "(:brandId IS NULL OR s.thuongHieu.id = :brandId) AND " +
           "(:categoryId IS NULL OR s.danhMuc.id = :categoryId) AND " +
           "(:status IS NULL OR s.trangThai = :status)")
    Page<SanPham> searchProducts(@Param("keyword") String keyword, 
                                 @Param("brandId") Long brandId, 
                                 @Param("categoryId") Long categoryId, 
                                 @Param("status") Byte status,
                                 Pageable pageable);
}
