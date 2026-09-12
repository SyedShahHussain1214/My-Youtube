package com.ourgallery.adpcsshah.controller;

import com.ourgallery.adpcsshah.model.Channel;
import com.ourgallery.adpcsshah.service.ChannelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChannelController {
    private final ChannelService channelService;

    public ChannelController(ChannelService channelService) {
        this.channelService = channelService;
    }

    @PostMapping("/channels")
    public ResponseEntity<Channel> createChannel(@RequestParam String ownerUsername,
                                                @RequestParam String name,
                                                @RequestParam(required = false) String description) {
        Channel channel = channelService.createChannel(ownerUsername, name, description == null ? "" : description);
        return ResponseEntity.status(HttpStatus.CREATED).body(channel);
    }

    @GetMapping("/channels")
    public List<Channel> getChannels() {
        return channelService.getAllChannels();
    }
}
