package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CardBlockCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CardBlockCodeRepository extends JpaRepository<CardBlockCode, String>, JpaSpecificationExecutor<CardBlockCode> {
}
