package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.PhieuThuChiCa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhieuThuChiCaRepository extends JpaRepository<PhieuThuChiCa, Long> {
    List<PhieuThuChiCa> findByCaLamViec_IdOrderByNgayTaoDesc(Long idCaLamViec);
}
