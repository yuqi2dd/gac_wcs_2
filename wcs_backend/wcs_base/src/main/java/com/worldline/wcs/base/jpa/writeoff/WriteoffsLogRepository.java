package com.worldline.wcs.base.jpa.writeoff;

import com.worldline.wcs.base.jpa.writeoff.WriteoffsLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WriteoffsLogRepository extends JpaRepository<WriteoffsLog, String>, JpaSpecificationExecutor<WriteoffsLog> {
}
