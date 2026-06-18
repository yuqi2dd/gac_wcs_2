package com.worldline.wcs.base.jpa.writeoff;

import com.worldline.wcs.base.jpa.writeoff.WriteoffsHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WriteoffsHisRepository extends JpaRepository<WriteoffsHis, String>, JpaSpecificationExecutor<WriteoffsHis> {
}
