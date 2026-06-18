package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NoticeRepository extends JpaRepository<Notice, Integer>, JpaSpecificationExecutor<Notice> {
}
