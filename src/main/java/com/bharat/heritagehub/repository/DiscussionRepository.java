package com.bharat.heritagehub.repository;

import com.bharat.heritagehub.entity.Discussion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DiscussionRepository extends JpaRepository<Discussion, Long> {
    @Query("SELECT d FROM Discussion d JOIN FETCH d.user ORDER BY d.createdAt DESC")
    List<Discussion> findAllByOrderByCreatedAtDesc();
}
