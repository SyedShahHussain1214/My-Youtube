package com.ourgallery.adpcsshah;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ourgallery.adpcsshah.model.Video;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdpcsshahApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerUserCreateChannelAndHandleVideoFlow() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("username=alice&password=secret123"))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully!"));

        mockMvc.perform(post("/api/channels")
                        .with(user("alice").roles("USER"))
                        .param("ownerUsername", "alice")
                        .param("name", "Alice Tutorials")
                        .param("description", "Coding tutorials"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerUsername").value("alice"));

        Video video = new Video();
        video.setTitle("Spring Boot Basics");
        video.setDescription("A tutorial about building Spring Boot apps");
        video.setAuthor("alice");
        video.setUrl("https://example.com/videos/spring-boot-basics.mp4");
        video.setThumbnailUrl("https://example.com/thumbs/spring-boot-basics.jpg");
        video.setCategory("Education");

        mockMvc.perform(post("/api/videos")
                        .with(user("alice").password("secret123").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(video)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Spring Boot Basics"));

        mockMvc.perform(get("/api/videos").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Spring Boot Basics"));

        mockMvc.perform(get("/api/videos/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("alice"));

        MockMultipartFile videoFile = new MockMultipartFile(
                "file", "hello.mp4", "video/mp4", "video bytes".getBytes());

        mockMvc.perform(multipart("/api/videos/upload")
                        .file(videoFile)
                        .param("title", "Uploaded Demo")
                        .param("description", "An uploaded video")
                        .param("category", "Technology")
                        .with(user("alice").roles("USER")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Uploaded Demo"))
                .andExpect(jsonPath("$.fileName").value("hello.mp4"))
                .andExpect(jsonPath("$.fileSize").value(11));

        mockMvc.perform(get("/api/videos/2/stream"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("video bytes".getBytes()));
    }
}
