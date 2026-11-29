package com.scholarsphere.access;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AccessGrantRepository extends JpaRepository<AccessGrant, Long> {
    List<AccessGrant> findByUsername(String username);
    List<AccessGrant> findByUsernameAndContentIdAndRevokedFalse(String username, Long contentId);
}
