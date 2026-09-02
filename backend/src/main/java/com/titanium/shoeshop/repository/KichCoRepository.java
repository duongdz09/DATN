package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.KichCo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KichCoRepository extends JpaRepository<KichCo, Integer> {
    Optional<KichCo> findByGiaTri(Integer giaTri);
}
