package com.bharat.heritagehub.repository;

import com.bharat.heritagehub.entity.Monument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MonumentRepository extends JpaRepository<Monument, Long> {
    List<Monument> findByVerifiedTrue();
}
