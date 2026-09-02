package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.DiaChiKhachHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiaChiKhachHangRepository extends JpaRepository<DiaChiKhachHang, Long> {

    List<DiaChiKhachHang> findByNguoiDungIdOrderByIdDesc(Long nguoiDungId);

    List<DiaChiKhachHang> findByNguoiDungIdOrderByLaMacDinhDescIdDesc(Long nguoiDungId);

    Optional<DiaChiKhachHang> findByNguoiDungIdAndLaMacDinhTrue(Long nguoiDungId);

    Optional<DiaChiKhachHang> findByIdAndNguoiDungId(Long id, Long nguoiDungId);

    @Query("SELECT d FROM DiaChiKhachHang d WHERE d.nguoiDung.id = :userId ORDER BY d.laMacDinh DESC, d.id ASC")
    List<DiaChiKhachHang> findAllByUserIdOrdered(@Param("userId") Long userId);
}
