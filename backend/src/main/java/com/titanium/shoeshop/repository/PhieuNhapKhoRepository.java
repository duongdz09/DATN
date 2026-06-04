package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.PhieuNhapKho;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PhieuNhapKhoRepository extends JpaRepository<PhieuNhapKho, Long> {

    Optional<PhieuNhapKho> findByMaPhieuNhap(String maPhieuNhap);

    @Query("SELECT p FROM PhieuNhapKho p WHERE " +
           "(:keyword IS NULL OR LOWER(p.maPhieuNhap) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.nhaCungCap.tenNhaCungCap) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR p.trangThai = :status)")
    Page<PhieuNhapKho> searchImports(@Param("keyword") String keyword, 
                                     @Param("status") Integer status, 
                                     Pageable pageable);
}
