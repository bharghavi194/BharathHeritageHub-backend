package com.bharat.heritagehub.repository;

import com.bharat.heritagehub.entity.Article;
import com.bharat.heritagehub.entity.ArticleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.status = :status ORDER BY a.createdAt DESC")
    List<Article> findByStatusOrderByCreatedAtDesc(@Param("status") ArticleStatus status);
}
