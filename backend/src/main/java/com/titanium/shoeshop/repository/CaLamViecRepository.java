package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.CaLamViec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaLamViecRepository extends JpaRepository<CaLamViec, Long> {

    Optional<CaLamViec> findFirstByNhanVien_IdAndTrangThaiInOrderByThoiGianMoDesc(Long idNhanVien, List<Integer> trangThais);

    Optional<CaLamViec> findFirstByTrangThaiOrderByThoiGianMoDesc(Integer trangThai);

    Optional<CaLamViec> findFirstByTrangThaiInOrderByThoiGianMoDesc(List<Integer> trangThais);

    @Query("SELECT c FROM CaLamViec c WHERE c.nhanVienNhanCa.id = :idNhanVien AND c.trangThai = 2 ORDER BY c.thoiGianMo DESC")
    List<CaLamViec> findChoXacNhanNhanCa(@Param("idNhanVien") Long idNhanVien);

    List<CaLamViec> findAllByOrderByThoiGianMoDesc();
}
