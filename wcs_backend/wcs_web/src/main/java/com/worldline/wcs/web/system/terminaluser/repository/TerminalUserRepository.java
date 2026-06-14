package com.worldline.wcs.web.system.terminaluser.repository;

import com.worldline.wcs.web.system.terminaluser.entity.TerminalUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TerminalUserRepository extends JpaRepository<TerminalUser, String>, JpaSpecificationExecutor<TerminalUser> {

    @Query("""
            select count(t)
            from TerminalUser t
            where t.userId = :userId
              and t.terminalId = :terminalId
              and (:excludeId is null or t.id <> :excludeId)
            """)
    long countDuplicate(
            @Param("userId") String userId,
            @Param("terminalId") String terminalId,
            @Param("excludeId") String excludeId);
}
