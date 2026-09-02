package com.titanium.shoeshop.repository;

import com.titanium.shoeshop.entity.TinNhanChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TinNhanChatRepository extends JpaRepository<TinNhanChat, Long> {

    @Query("SELECT t FROM TinNhanChat t LEFT JOIN FETCH t.nguoiGui WHERE t.kenhChat.id = :channelId ORDER BY t.ngayGui ASC")
    List<TinNhanChat> findByKenhChatIdOrderByNgayGuiAsc(@Param("channelId") Long channelId);
}
