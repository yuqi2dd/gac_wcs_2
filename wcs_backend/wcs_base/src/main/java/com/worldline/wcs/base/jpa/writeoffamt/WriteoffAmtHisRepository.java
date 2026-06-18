package com.worldline.wcs.base.jpa.writeoffamt;

import com.worldline.wcs.base.jpa.writeoffamt.WriteoffAmtHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WriteoffAmtHisRepository extends JpaRepository<WriteoffAmtHis, String>, JpaSpecificationExecutor<WriteoffAmtHis> {
}
