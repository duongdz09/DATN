package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.DoiTraHang;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DoiTraHangRepository extends JpaRepository<DoiTraHang, Long> {

    Optional<DoiTraHang> findByMaYeuCau(String maYeuCau);

    @Query("SELECT d FROM DoiTraHang d WHERE " +
           "(:keyword IS NULL OR LOWER(d.maYeuCau) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(d.hoaDon.maHoaDon) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(d.hoaDon.hoTenNguoiNhan) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR d.trangThai = :status) AND " +
           "(:requestType IS NULL OR d.kieuYeuCau = :requestType)")
    Page<DoiTraHang> searchDoiTra(@Param("keyword") String keyword, 
                                 @Param("status") Integer status, 
                                 @Param("requestType") Integer requestType,
                                 Pageable pageable);
}
