package com.bharat.heritagehub.controller;

import com.bharat.heritagehub.dto.ApiDtos;
import com.bharat.heritagehub.entity.Article;
import com.bharat.heritagehub.entity.ArticleStatus;
import com.bharat.heritagehub.entity.User;
import com.bharat.heritagehub.repository.ArticleRepository;
import com.bharat.heritagehub.repository.UserRepository;
import com.bharat.heritagehub.service.AuthContextService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final AuthContextService authContextService;

    public ArticleController(ArticleRepository articleRepository, UserRepository userRepository, AuthContextService authContextService) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.authContextService = authContextService;
    }

    @GetMapping
    public List<Map<String, Object>> getArticles() {
        return articleRepository.findByStatusOrderByCreatedAtDesc(ArticleStatus.APPROVED).stream()
                .map(article -> Map.<String, Object>of(
                        "id", article.getId(),
                        "title", article.getTitle(),
                        "content", article.getContent(),
                        "author_name", article.getAuthor().getName(),
                        "status", article.getStatus().toFrontendValue(),
                        "created_at", article.getCreatedAt().toString()
                ))
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> createArticle(@Valid @RequestBody ApiDtos.ArticleRequest request,
                                           Authentication authentication) {
        Long userId = authContextService.getUserId(authentication);
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Article article = new Article();
        article.setTitle(request.title());
        article.setContent(request.content());
        article.setAuthor(author);
        article.setStatus(ArticleStatus.PENDING);

        articleRepository.save(article);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
