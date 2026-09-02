package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.LichLamViec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LichLamViecRepository extends JpaRepository<LichLamViec, Long> {
    List<LichLamViec> findByNhanVien_IdAndNgayLamViecBetweenOrderByNgayLamViecAsc(Long idNhanVien, LocalDate tuNgay, LocalDate denNgay);
    List<LichLamViec> findByNgayLamViecBetweenOrderByNgayLamViecAsc(LocalDate tuNgay, LocalDate denNgay);
}
