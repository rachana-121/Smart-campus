package com.campus.smartcampus.repository;

import com.campus.smartcampus.model.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {
    List<WaitlistEntry> findByResourceIdOrderByCreatedAtAsc(Long resourceId);
    List<WaitlistEntry> findByUserIdOrderByCreatedAtAsc(Long userId);
}