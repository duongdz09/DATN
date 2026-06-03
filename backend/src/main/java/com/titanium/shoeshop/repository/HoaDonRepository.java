package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.HoaDon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {

    Optional<HoaDon> findByMaHoaDon(String maHoaDon);

    @Query("SELECT h FROM HoaDon h WHERE " +
           "(:keyword IS NULL OR LOWER(h.maHoaDon) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(h.hoTenNguoiNhan) LIKE LOWER(CONCAT('%', :keyword, '%')) OR h.soDienThoaiNhan LIKE CONCAT('%', :keyword, '%')) AND " +
           "(:status IS NULL OR h.trangThai = :status) AND " +
           "(:orderType IS NULL OR " +
           "(:orderType = 'POS' AND h.maHoaDon LIKE 'HD-POS-%') OR " +
           "(:orderType = 'WEB' AND h.maHoaDon LIKE 'HD-WEB-%'))")
    Page<HoaDon> searchOrders(@Param("keyword") String keyword, 
                              @Param("status") Integer status, 
                              @Param("orderType") String orderType,
                              Pageable pageable);
}
