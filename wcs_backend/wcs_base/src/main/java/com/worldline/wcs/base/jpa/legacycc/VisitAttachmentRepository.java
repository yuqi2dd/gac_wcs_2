package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.VisitAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VisitAttachmentRepository extends JpaRepository<VisitAttachment, Long>, JpaSpecificationExecutor<VisitAttachment> {
}
