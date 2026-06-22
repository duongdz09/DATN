package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.DanhMuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DanhMucRepository extends JpaRepository<DanhMuc, Long> {
    List<DanhMuc> findByDanhMucChaIsNull();
    Optional<DanhMuc> findByTenDanhMuc(String tenDanhMuc);
}
