package com.worldline.wcs.base.jpa.writeoffamt;

import com.worldline.wcs.base.jpa.writeoffamt.WriteoffAmt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WriteoffAmtRepository extends JpaRepository<WriteoffAmt, String>, JpaSpecificationExecutor<WriteoffAmt> {
}
