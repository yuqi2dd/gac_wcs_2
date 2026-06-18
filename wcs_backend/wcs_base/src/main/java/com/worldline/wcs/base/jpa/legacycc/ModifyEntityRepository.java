package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.ModifyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ModifyEntityRepository extends JpaRepository<ModifyEntity, String>, JpaSpecificationExecutor<ModifyEntity> {
}
