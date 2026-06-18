package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.EditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EditEntityRepository extends JpaRepository<EditEntity, String>, JpaSpecificationExecutor<EditEntity> {
}
