package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.AiModelPose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiModelPoseRepository extends JpaRepository<AiModelPose, Long> {
    
    List<AiModelPose> findByTrangThaiTrue();
}
