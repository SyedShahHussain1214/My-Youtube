package com.ourgallery.adpcsshah.controller;

import com.ourgallery.adpcsshah.model.Video;
import com.ourgallery.adpcsshah.service.VideoService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class VideoController {
    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @PostMapping("/videos")
    public ResponseEntity<Video> uploadVideo(@RequestBody Video video) {
        Video saved = videoService.uploadVideo(video);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping(value = "/videos/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Video> uploadVideoFile(@RequestParam String title,
                                                  @RequestParam(required = false) String description,
                                                  @RequestParam String category,
                                                  Authentication authentication,
                                                  @RequestPart MultipartFile file) {
        Video saved = videoService.uploadVideoFile(title, description, category, authentication.getName(), file);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/videos")
    public List<Video> getVideos() {
        return videoService.getAllVideos();
    }

    @GetMapping("/videos/{id}")
    public ResponseEntity<Video> getVideoById(@PathVariable Long id) {
        Optional<Video> video = videoService.getVideoById(id);
        return video.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/videos/{id}/stream")
    public ResponseEntity<Resource> streamVideo(@PathVariable Long id) {
        return videoService.getVideoById(id)
                .filter(video -> video.getStoredFileName() != null)
                .map(video -> ResponseEntity.ok()
                        .contentType(resolveMediaType(video.getContentType()))
                        .header("Content-Disposition", "inline; filename=\"" + video.getFileName() + "\"")
                        .body(videoService.loadVideoFile(video)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private MediaType resolveMediaType(String contentType) {
        try {
            return contentType == null
                    ? MediaType.APPLICATION_OCTET_STREAM
                    : MediaType.parseMediaType(contentType);
        } catch (IllegalArgumentException exception) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
