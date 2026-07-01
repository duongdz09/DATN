package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.HoaDon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {

    Optional<HoaDon> findByMaHoaDon(String maHoaDon);

    List<HoaDon> findByTrangThai(Integer status);

    @Query("SELECT h FROM HoaDon h LEFT JOIN h.voucher v LEFT JOIN h.khachHang c WHERE " +
           "(:keyword IS NULL OR LOWER(h.maHoaDon) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(h.hoTenNguoiNhan) LIKE LOWER(CONCAT('%', :keyword, '%')) OR h.soDienThoaiNhan LIKE CONCAT('%', :keyword, '%') OR (c IS NOT NULL AND (LOWER(c.tenDangNhap) = LOWER(:keyword) OR c.soDienThoai LIKE CONCAT('%', :keyword, '%') OR LOWER(c.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')))) OR (v IS NOT NULL AND LOWER(v.maVoucher) LIKE LOWER(CONCAT('%', :keyword, '%')))) AND " +
           "(:status IS NULL OR h.trangThai = :status) AND " +
           "(:paymentMethod IS NULL OR LOWER(h.phuongThucThanhToan) LIKE LOWER(CONCAT('%', :paymentMethod, '%'))) AND " +
           "(:orderType IS NULL OR " +
           "(:orderType = 'POS' AND h.maHoaDon LIKE 'HD-POS-%') OR " +
           "(:orderType = 'WEB' AND h.maHoaDon LIKE 'HD-WEB-%'))")
    Page<HoaDon> searchOrders(@Param("keyword") String keyword, 
                              @Param("status") Integer status, 
                              @Param("paymentMethod") String paymentMethod,
                              @Param("orderType") String orderType,
                              Pageable pageable);
}
