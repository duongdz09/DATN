package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.BoThuGiayAi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoThuGiayAiRepository extends JpaRepository<BoThuGiayAi, Long> {

    List<BoThuGiayAi> findBySanPhamIdAndTrangThaiTrue(Long sanPhamId);

    List<BoThuGiayAi> findByTrangThaiTrue();

    Optional<BoThuGiayAi> findByMaBoThu(String maBoThu);

    Optional<BoThuGiayAi> findFirstBySanPhamIdAndDuongDanAnhModelAndTrangThaiTrue(Long sanPhamId, String duongDanAnhModel);
}
