package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.KenhChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KenhChatRepository extends JpaRepository<KenhChat, Long> {

    @Query("SELECT k FROM KenhChat k LEFT JOIN FETCH k.nguoiDung LEFT JOIN FETCH k.nhanVien WHERE k.nguoiDung.id = :userId AND k.trangThai = 'OPEN'")
    Optional<KenhChat> findActiveChannelByUserId(@Param("userId") Long userId);

    @Query("SELECT k FROM KenhChat k LEFT JOIN FETCH k.nguoiDung LEFT JOIN FETCH k.nhanVien WHERE k.trangThai = 'OPEN' ORDER BY k.id DESC")
    List<KenhChat> findAllOpenChannels();

    @Query("SELECT k FROM KenhChat k LEFT JOIN FETCH k.nguoiDung LEFT JOIN FETCH k.nhanVien ORDER BY k.id DESC")
    List<KenhChat> findAll();
}
