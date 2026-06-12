package com.worldline.wcs.web.system.repository;

import com.worldline.wcs.web.system.entity.LogonHis;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogonHisRepository extends JpaRepository<LogonHis, Integer> {
    List<LogonHis> findByUserIdAndLogoutTimeIsNullAndLogoutTypeIsNull(String userId);
    Optional<LogonHis> findTopByUserIdAndLogoutTimeIsNullAndLogoutTypeIsNullOrderByLoginTimeDesc(String userId);
}
