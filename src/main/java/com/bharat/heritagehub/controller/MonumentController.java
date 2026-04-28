package com.bharat.heritagehub.controller;

import com.bharat.heritagehub.repository.MonumentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/monuments")
public class MonumentController {

    private final MonumentRepository monumentRepository;

    public MonumentController(MonumentRepository monumentRepository) {
        this.monumentRepository = monumentRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getMonuments() {
        return monumentRepository.findByVerifiedTrue().stream()
                .map(m -> Map.<String, Object>of(
                        "id", m.getId(),
                        "name", m.getName(),
                        "location", m.getLocation(),
                        "description", m.getDescription() == null ? "" : m.getDescription(),
                        "travel_info", m.getTravelInfo() == null ? "" : m.getTravelInfo(),
                        "image_url", m.getImageUrl() == null ? "" : m.getImageUrl(),
                        "video_url", m.getVideoUrl() == null ? "" : m.getVideoUrl(),
                        "verified", m.getVerified()
                ))
                .toList();
    }
}
