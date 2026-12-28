package com.polytruth.backend.repository;

import com.polytruth.backend.model.NewsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsRepository extends JpaRepository<NewsRecord, Long> {

    // Finds all records for a SPECIFIC username, sorted by newest first.
    // This allows each user to see only their own history.
    List<NewsRecord> findAllByUsernameOrderByCheckedAtDesc(String username);
}