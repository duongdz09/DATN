package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.GioiTinh;
import com.titanium.shoeshop.entity.SanPham;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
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
           "(:soleId IS NULL OR s.deGiay.id = :soleId) AND " +
           "(:materialId IS NULL OR s.chatLieu.id = :materialId) AND " +
           "(:collarId IS NULL OR s.coGiay.id = :collarId) AND " +
           "(:gender IS NULL OR s.gioiTinh = :gender) AND " +
           "(:status IS NULL OR s.trangThai = :status) AND " +
           "(:sizeId IS NULL OR EXISTS (SELECT 1 FROM SanPhamChiTiet spSize WHERE spSize.sanPham = s AND spSize.kichCo.id = :sizeId)) AND " +
           "(:colorId IS NULL OR EXISTS (SELECT 1 FROM SanPhamChiTiet spColor WHERE spColor.sanPham = s AND spColor.mauSac.id = :colorId)) AND " +
           "(:minPrice IS NULL OR EXISTS (SELECT 1 FROM SanPhamChiTiet pMin WHERE pMin.sanPham = s AND pMin.giaBan >= :minPrice)) AND " +
           "(:maxPrice IS NULL OR EXISTS (SELECT 1 FROM SanPhamChiTiet pMax WHERE pMax.sanPham = s AND pMax.giaBan <= :maxPrice)) AND " +
           "(:stockStatus IS NULL OR " +
           " (:stockStatus = 'IN_STOCK' AND EXISTS (SELECT 1 FROM SanPhamChiTiet stIn WHERE stIn.sanPham = s AND stIn.soLuongTon > 0)) OR " +
           " (:stockStatus = 'OUT_OF_STOCK' AND NOT EXISTS (SELECT 1 FROM SanPhamChiTiet stOut WHERE stOut.sanPham = s AND stOut.soLuongTon > 0)) OR " +
           " (:stockStatus = 'LOW_STOCK' AND EXISTS (SELECT 1 FROM SanPhamChiTiet stLow WHERE stLow.sanPham = s AND stLow.soLuongTon > 0 AND stLow.soLuongTon <= 10)))")
    Page<SanPham> searchProducts(
            @Param("keyword") String keyword, 
            @Param("brandId") Long brandId, 
            @Param("categoryId") Long categoryId, 
            @Param("soleId") Integer soleId,
            @Param("materialId") Integer materialId,
            @Param("collarId") Integer collarId,
            @Param("gender") GioiTinh gender,
            @Param("status") Byte status,
            @Param("sizeId") Integer sizeId,
            @Param("colorId") Integer colorId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("stockStatus") String stockStatus,
            Pageable pageable);
}
