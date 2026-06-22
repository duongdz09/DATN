package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.Voucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import java.util.List;
import java.math.BigDecimal;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    Optional<Voucher> findByMaVoucher(String maVoucher);
    Optional<Voucher> findByMaVoucherAndTrangThai(String code, Integer status);

    @Query("SELECT v FROM Voucher v WHERE " +
           "(:keyword IS NULL OR LOWER(v.maVoucher) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(v.tenVoucher) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR v.trangThai = :status)")
    Page<Voucher> searchVouchers(@Param("keyword") String keyword, @Param("status") Integer status, Pageable pageable);

    @Query("SELECT v FROM Voucher v WHERE v.trangThai = 1 AND v.soLuong > 0 AND v.ngayBatDau <= CURRENT_TIMESTAMP AND v.ngayKetThuc >= CURRENT_TIMESTAMP AND v.donToiThieu <= :orderAmount")
    List<Voucher> findAvailableVouchers(@Param("orderAmount") BigDecimal orderAmount);
}
