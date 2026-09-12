package com.ourgallery.adpcsshah.service;

import com.ourgallery.adpcsshah.model.Channel;
import com.ourgallery.adpcsshah.model.Video;
import com.ourgallery.adpcsshah.repository.ChannelRepository;
import com.ourgallery.adpcsshah.repository.VideoRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
public class VideoService {
    private final VideoRepository videoRepository;
    private final ChannelRepository channelRepository;
    private final FileStorageService fileStorageService;

    public VideoService(VideoRepository videoRepository, ChannelRepository channelRepository,
                        FileStorageService fileStorageService) {
        this.videoRepository = videoRepository;
        this.channelRepository = channelRepository;
        this.fileStorageService = fileStorageService;
    }

    public Video uploadVideo(Video video) {
        if (video.getAuthor() == null || video.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Author is required");
        }

        Optional<Channel> channel = channelRepository.findByOwnerUsername(video.getAuthor());
        if (channel.isEmpty()) {
            throw new IllegalArgumentException("User must create a channel before uploading a video");
        }

        return videoRepository.save(video);
    }

    public List<Video> getAllVideos() {
        return videoRepository.findAll();
    }

    public Optional<Video> getVideoById(Long id) {
        return videoRepository.findById(id);
    }

    public Video uploadVideoFile(String title, String description, String category,
                                 String author, MultipartFile file) {
        if (channelRepository.findByOwnerUsername(author).isEmpty()) {
            throw new IllegalArgumentException("User must create a channel before uploading a video");
        }

        FileStorageService.StoredFile storedFile = fileStorageService.store(file);
        Video video = new Video();
        video.setTitle(title);
        video.setDescription(description);
        video.setCategory(category);
        video.setAuthor(author);
        video.setFileName(storedFile.originalName());
        video.setStoredFileName(storedFile.storedName());
        video.setContentType(storedFile.contentType());
        video.setFileSize(storedFile.size());
        Video saved = videoRepository.save(video);
        saved.setUrl("/api/videos/" + saved.getId() + "/stream");
        return videoRepository.save(saved);
    }

    public Resource loadVideoFile(Video video) {
        return fileStorageService.load(video.getStoredFileName());
    }
}
