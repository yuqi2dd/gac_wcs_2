package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.LogonHis;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LogonHisRepository extends JpaRepository<LogonHis, Integer>, JpaSpecificationExecutor<LogonHis> {
    List<LogonHis> findByUserIdAndLogoutTimeIsNullAndLogoutTypeIsNull(String userId);
    Optional<LogonHis> findTopByUserIdAndLogoutTimeIsNullAndLogoutTypeIsNullOrderByLoginTimeDesc(String userId);

    @Query("""
            select l from LogonHis l
            where (:userId is null or l.userId = :userId)
              and (:clientIp is null or l.clientIp = :clientIp)
              and (:loginTimeStart is null or l.loginTime >= :loginTimeStart)
              and (:loginTimeEnd is null or l.loginTime <= :loginTimeEnd)
            """)
    Page<LogonHis> query(
            @Param("userId") String userId,
            @Param("clientIp") String clientIp,
            @Param("loginTimeStart") LocalDateTime loginTimeStart,
            @Param("loginTimeEnd") LocalDateTime loginTimeEnd,
            Pageable pageable);
}
