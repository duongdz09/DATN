package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.NhaCungCap;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NhaCungCapRepository extends JpaRepository<NhaCungCap, Long> {

    Optional<NhaCungCap> findByMaNhaCungCap(String maNhaCungCap);

    @Query("SELECT n FROM NhaCungCap n WHERE " +
           "(:keyword IS NULL OR LOWER(n.maNhaCungCap) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(n.tenNhaCungCap) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR n.soDienThoai LIKE CONCAT('%', :keyword, '%')) AND " +
           "(:status IS NULL OR n.trangThai = :status)")
    Page<NhaCungCap> searchSuppliers(@Param("keyword") String keyword, 
                                     @Param("status") Integer status, 
                                     Pageable pageable);
}
