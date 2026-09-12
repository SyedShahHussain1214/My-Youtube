package com.ourgallery.adpcsshah.service;

import com.ourgallery.adpcsshah.model.Channel;
import com.ourgallery.adpcsshah.repository.ChannelRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChannelService {
    private final ChannelRepository channelRepository;

    public ChannelService(ChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
    }

    public Channel createChannel(String ownerUsername, String name, String description) {
        if (channelRepository.findByOwnerUsername(ownerUsername).isPresent()) {
            throw new IllegalArgumentException("User already has a channel");
        }
        Channel channel = new Channel();
        channel.setOwnerUsername(ownerUsername);
        channel.setName(name);
        channel.setDescription(description);
        return channelRepository.save(channel);
    }

    public Channel getChannelByOwner(String ownerUsername) {
        return channelRepository.findByOwnerUsername(ownerUsername).orElse(null);
    }

    public List<Channel> getAllChannels() {
        return channelRepository.findAll();
    }
}
