package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.SanPhamChiTiet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

@Repository
public interface SanPhamChiTietRepository extends JpaRepository<SanPhamChiTiet, Long> {

    List<SanPhamChiTiet> findBySanPhamId(Long sanPhamId);

    Optional<SanPhamChiTiet> findByMaSku(String maSku);

    boolean existsByMaSku(String maSku);

    @Query("SELECT COUNT(s) FROM SanPhamChiTiet s WHERE s.soLuongTon <= s.mucTonKhoToiThieu")
    long countLowStock();

    @Query("SELECT s FROM SanPhamChiTiet s WHERE s.soLuongTon <= s.mucTonKhoToiThieu")
    List<SanPhamChiTiet> findLowStockVariants();

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE SanPhamChiTiet s SET s.soLuongTamGiu = 0")
    void resetAllReservedStock();

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE SanPhamChiTiet s SET s.soLuongTamGiu = :qty WHERE s.id = :id")
    void updateReservedStock(@org.springframework.data.repository.query.Param("id") Long id, @org.springframework.data.repository.query.Param("qty") Integer qty);
}
