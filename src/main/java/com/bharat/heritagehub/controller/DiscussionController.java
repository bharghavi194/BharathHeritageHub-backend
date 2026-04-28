package com.bharat.heritagehub.controller;

import com.bharat.heritagehub.dto.ApiDtos;
import com.bharat.heritagehub.entity.Discussion;
import com.bharat.heritagehub.entity.User;
import com.bharat.heritagehub.repository.DiscussionRepository;
import com.bharat.heritagehub.repository.UserRepository;
import com.bharat.heritagehub.service.AuthContextService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/discussions")
public class DiscussionController {

    private final DiscussionRepository discussionRepository;
    private final UserRepository userRepository;
    private final AuthContextService authContextService;

    public DiscussionController(DiscussionRepository discussionRepository, UserRepository userRepository,
                                AuthContextService authContextService) {
        this.discussionRepository = discussionRepository;
        this.userRepository = userRepository;
        this.authContextService = authContextService;
    }

    @GetMapping
    public List<Map<String, Object>> getDiscussions() {
        return discussionRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(d -> Map.<String, Object>of(
                        "id", d.getId(),
                        "user_name", d.getUser().getName(),
                        "topic", d.getTopic(),
                        "content", d.getContent(),
                        "created_at", d.getCreatedAt().toString()
                ))
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> createDiscussion(@Valid @RequestBody ApiDtos.DiscussionRequest request,
                                              Authentication authentication) {
        Long userId = authContextService.getUserId(authentication);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Discussion discussion = new Discussion();
        discussion.setUser(user);
        discussion.setTopic(request.topic());
        discussion.setContent(request.content());
        discussionRepository.save(discussion);

        return ResponseEntity.ok(Map.of("success", true));
    }
}
