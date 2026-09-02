package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.DanhGiaSanPham;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DanhGiaSanPhamRepository extends JpaRepository<DanhGiaSanPham, Long> {

    List<DanhGiaSanPham> findAllByOrderByNgayTaoDesc();

    List<DanhGiaSanPham> findBySanPhamIdOrderByNgayTaoDesc(Long idSanPham);

    List<DanhGiaSanPham> findBySanPhamIdAndTrangThaiOrderByNgayTaoDesc(Long idSanPham, Integer trangThai);

    List<DanhGiaSanPham> findBySanPhamIdAndSoSaoOrderByNgayTaoDesc(Long idSanPham, Integer soSao);

    List<DanhGiaSanPham> findBySanPhamIdAndSoSaoAndTrangThaiOrderByNgayTaoDesc(Long idSanPham, Integer soSao, Integer trangThai);

    List<DanhGiaSanPham> findByNguoiDungIdOrderByNgayTaoDesc(Long idNguoiDung);

    List<DanhGiaSanPham> findByHoaDonIdOrderByNgayTaoDesc(Long idHoaDon);

    long countBySoSao(Integer soSao);

    long countByPhanHoiAdminIsNull();

    long countByTrangThai(Integer trangThai);

    boolean existsBySanPhamIdAndNguoiDungIdAndHoaDonId(Long idSanPham, Long idNguoiDung, Long idHoaDon);
}
