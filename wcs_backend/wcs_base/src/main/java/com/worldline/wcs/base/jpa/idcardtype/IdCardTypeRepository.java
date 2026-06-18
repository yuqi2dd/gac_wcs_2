package com.worldline.wcs.base.jpa.idcardtype;

import com.worldline.wcs.base.jpa.idcardtype.IdCardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IdCardTypeRepository extends JpaRepository<IdCardType, String>, JpaSpecificationExecutor<IdCardType> {
}
