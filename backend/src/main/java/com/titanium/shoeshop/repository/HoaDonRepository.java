package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.HoaDon;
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
public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {

    Optional<HoaDon> findByMaHoaDon(String maHoaDon);

    List<HoaDon> findByTrangThai(Integer status);

    List<HoaDon> findByKhachHangId(Long khachHangId);

    List<HoaDon> findByKhachHangIdAndTrangThai(Long khachHangId, Integer trangThai);

    @Query("SELECT DISTINCT h FROM HoaDon h " +
           "LEFT JOIN FETCH h.chiTietHoaDons d " +
           "LEFT JOIN FETCH d.sanPhamChiTiet spct " +
           "LEFT JOIN FETCH spct.sanPham sp " +
           "LEFT JOIN FETCH spct.kichCo kc " +
           "LEFT JOIN FETCH spct.mauSac ms " +
           "LEFT JOIN FETCH h.khachHang c " +
           "LEFT JOIN FETCH h.voucher v " +
           "WHERE h.id = :id")
    Optional<HoaDon> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT h FROM HoaDon h " +
           "LEFT JOIN FETCH h.chiTietHoaDons d " +
           "LEFT JOIN FETCH d.sanPhamChiTiet spct " +
           "LEFT JOIN FETCH spct.sanPham sp " +
           "LEFT JOIN FETCH spct.kichCo kc " +
           "LEFT JOIN FETCH spct.mauSac ms " +
           "LEFT JOIN h.khachHang c " +
           "WHERE (TRIM(LOWER(h.email)) = LOWER(TRIM(:email)) OR (c IS NOT NULL AND TRIM(LOWER(c.email)) = LOWER(TRIM(:email)))) " +
           "AND (:orderCode IS NULL OR :orderCode = '' OR TRIM(LOWER(h.maHoaDon)) LIKE LOWER(CONCAT('%', TRIM(:orderCode), '%'))) " +
           "ORDER BY h.id DESC")
    List<HoaDon> findGuestOrders(@Param("email") String email, @Param("orderCode") String orderCode);

    @Query("SELECT h FROM HoaDon h LEFT JOIN h.voucher v LEFT JOIN h.khachHang c LEFT JOIN h.nhanVien nv WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(h.maHoaDon) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(h.hoTenNguoiNhan) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "h.soDienThoaiNhan LIKE CONCAT('%', :keyword, '%') OR " +
           "(c IS NOT NULL AND (LOWER(c.tenDangNhap) LIKE LOWER(CONCAT('%', :keyword, '%')) OR c.soDienThoai LIKE CONCAT('%', :keyword, '%') OR LOWER(c.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')))) OR " +
           "(v IS NOT NULL AND LOWER(v.maVoucher) LIKE LOWER(CONCAT('%', :keyword, '%'))) OR " +
           "(nv IS NOT NULL AND (LOWER(nv.tenDangNhap) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(nv.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')) OR CONCAT('NV', nv.id) LIKE CONCAT('%', :keyword, '%')))) AND " +
           "(:status IS NULL OR (:status IN (3, 7) AND h.trangThai IN (3, 7)) OR (:status NOT IN (3, 7) AND h.trangThai = :status)) AND " +
           "(:paymentMethod IS NULL OR :paymentMethod = '' OR LOWER(h.phuongThucThanhToan) LIKE LOWER(CONCAT('%', :paymentMethod, '%'))) AND " +
           "(:orderType IS NULL OR :orderType = '' OR :orderType = 'all' OR " +
           "(:orderType = 'POS' AND h.maHoaDon LIKE 'HD-POS-%') OR " +
           "(:orderType = 'WEB' AND h.maHoaDon LIKE 'HD-WEB-%')) AND " +
           "(:startDate IS NULL OR h.ngayTao >= :startDate) AND " +
           "(:endDate IS NULL OR h.ngayTao <= :endDate)")
    Page<HoaDon> searchOrders(@Param("keyword") String keyword, 
                              @Param("status") Integer status, 
                              @Param("paymentMethod") String paymentMethod,
                              @Param("orderType") String orderType,
                              @Param("startDate") LocalDateTime startDate,
                              @Param("endDate") LocalDateTime endDate,
                              Pageable pageable);

    @Query("SELECT h.trangThai, COUNT(h) FROM HoaDon h LEFT JOIN h.khachHang c LEFT JOIN h.nhanVien nv WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(h.maHoaDon) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(h.hoTenNguoiNhan) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "h.soDienThoaiNhan LIKE CONCAT('%', :keyword, '%') OR " +
           "(c IS NOT NULL AND (LOWER(c.tenDangNhap) LIKE LOWER(CONCAT('%', :keyword, '%')) OR c.soDienThoai LIKE CONCAT('%', :keyword, '%') OR LOWER(c.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')))) OR " +
           "(nv IS NOT NULL AND (LOWER(nv.tenDangNhap) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(nv.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')) OR CONCAT('NV', nv.id) LIKE CONCAT('%', :keyword, '%')))) AND " +
           "(:orderType IS NULL OR :orderType = '' OR :orderType = 'all' OR " +
           "(:orderType = 'POS' AND h.maHoaDon LIKE 'HD-POS-%') OR " +
           "(:orderType = 'WEB' AND h.maHoaDon LIKE 'HD-WEB-%')) AND " +
           "(:startDate IS NULL OR h.ngayTao >= :startDate) AND " +
           "(:endDate IS NULL OR h.ngayTao <= :endDate) " +
           "GROUP BY h.trangThai")
    List<Object[]> countOrdersByStatusGrouped(@Param("keyword") String keyword,
                                              @Param("orderType") String orderType,
                                              @Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);
}
