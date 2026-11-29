package com.scholarsphere.usage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UsageEventRepository extends JpaRepository<UsageEvent, Long> {
    List<UsageEvent> findByUsernameOrderByOccurredAtDesc(String username);
    long countByContentId(Long contentId);

    @Query("select count(distinct e.username) from UsageEvent e where e.contentId = :id")
    long countUniqueReaders(@Param("id") Long id);

    @Query("select coalesce(sum(e.durationSeconds), 0) from UsageEvent e where e.contentId = :id")
    long totalSeconds(@Param("id") Long id);
}
