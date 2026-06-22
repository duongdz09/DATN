package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.ThuongHieu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ThuongHieuRepository extends JpaRepository<ThuongHieu, Long> {
    Optional<ThuongHieu> findByTenThuongHieu(String tenThuongHieu);
}
