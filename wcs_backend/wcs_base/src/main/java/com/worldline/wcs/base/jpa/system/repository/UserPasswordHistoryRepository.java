package com.worldline.wcs.base.jpa.system.repository;

import com.worldline.wcs.base.jpa.system.entity.UserPasswordHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPasswordHistoryRepository extends JpaRepository<UserPasswordHistory, String> {
    List<UserPasswordHistory> findTop10ByUserIdOrderByCreateTimeDesc(String userId);
    void deleteByUserId(String userId);
    long countByUserId(String userId);
}
