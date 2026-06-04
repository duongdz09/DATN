package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.PhieuNhapKhoChiTiet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhieuNhapKhoChiTietRepository extends JpaRepository<PhieuNhapKhoChiTiet, Long> {
    List<PhieuNhapKhoChiTiet> findByPhieuNhapKhoId(Long phieuNhapKhoId);
}
