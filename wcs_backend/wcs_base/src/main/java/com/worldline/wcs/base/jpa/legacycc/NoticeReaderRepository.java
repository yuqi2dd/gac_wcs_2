package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.NoticeReader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NoticeReaderRepository extends JpaRepository<NoticeReader, String>, JpaSpecificationExecutor<NoticeReader> {
}
