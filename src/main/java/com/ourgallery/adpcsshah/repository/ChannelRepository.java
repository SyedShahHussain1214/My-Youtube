package com.ourgallery.adpcsshah.repository;

import com.ourgallery.adpcsshah.model.Channel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChannelRepository extends JpaRepository<Channel, Long> {
    Optional<Channel> findByOwnerUsername(String ownerUsername);
    Optional<Channel> findByName(String name);
}
