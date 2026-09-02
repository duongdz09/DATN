package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.NguoiDung;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {
    Optional<NguoiDung> findByTenDangNhap(String tenDangNhap);
    Optional<NguoiDung> findByEmail(String email);

    @Query("SELECT COUNT(n) FROM NguoiDung n WHERE n.vaiTro.tenVaiTro = :roleName")
    long countByRoleName(@Param("roleName") String roleName);

    @Query("SELECT n FROM NguoiDung n WHERE n.vaiTro.tenVaiTro = :roleName " +
           "AND (:keyword IS NULL OR LOWER(n.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(n.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR n.soDienThoai LIKE CONCAT('%', :keyword, '%')) " +
           "AND (:active IS NULL OR n.trangThaiHoatDong = :active) " +
           "AND (:hangThanhVien IS NULL OR n.hangThanhVien = :hangThanhVien)")
    Page<NguoiDung> searchUsersByRole(
            @Param("roleName") String roleName,
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            @Param("hangThanhVien") String hangThanhVien,
            Pageable pageable);

    @Query("SELECT n FROM NguoiDung n WHERE (n.vaiTro.tenVaiTro IN ('STAFF', 'ADMIN', 'ROLE_STAFF', 'ROLE_ADMIN') OR n.vaiTro.tenVaiTro LIKE '%STAFF%' OR n.vaiTro.tenVaiTro LIKE '%ADMIN%') " +
           "AND (:roleName IS NULL OR n.vaiTro.tenVaiTro = :roleName) " +
           "AND (:keyword IS NULL OR LOWER(n.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(n.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(n.tenDangNhap) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR n.soDienThoai LIKE CONCAT('%', :keyword, '%')) " +
           "AND (:active IS NULL OR n.trangThaiHoatDong = :active)")
    Page<NguoiDung> searchStaffs(
            @Param("roleName") String roleName,
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            Pageable pageable);
}
