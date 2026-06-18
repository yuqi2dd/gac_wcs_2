package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.UserPasswordHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserPasswordHistoryRepository extends JpaRepository<UserPasswordHistory, String>, JpaSpecificationExecutor<UserPasswordHistory> {
    List<UserPasswordHistory> findTop10ByUserIdOrderByCreateTimeDesc(String userId);
    void deleteByUserId(String userId);
    long countByUserId(String userId);
}
