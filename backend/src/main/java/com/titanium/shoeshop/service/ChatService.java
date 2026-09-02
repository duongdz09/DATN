package com.titanium.shoeshop.service;

import com.titanium.shoeshop.entity.KenhChat;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.TinNhanChat;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.KenhChatRepository;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.TinNhanChatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public interface ChatService {
    public KenhChat getOrCreateActiveChannel(Long userId);

    public List<TinNhanChat> getChannelMessages(Long channelId);

    public List<TinNhanChat> sendMessage(Long channelId, Long senderId, String text);

    public List<KenhChat> getAllOpenChannels();

    public List<KenhChat> getAllChannels();

    public KenhChat takeOverChannel(Long channelId, Long staffId);

    public KenhChat releaseChannel(Long channelId);

    public KenhChat closeChannel(Long channelId);

    public List<TinNhanChat> sendAdminMessage(Long channelId, Long staffId, String text);

}
