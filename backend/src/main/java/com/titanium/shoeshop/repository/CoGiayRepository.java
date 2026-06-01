package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.CoGiay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoGiayRepository extends JpaRepository<CoGiay, Integer> {
}
