package com.worldline.wcs.base.jpa.legacycss;

import com.worldline.wcs.base.jpa.legacycss.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AttachmentRepository extends JpaRepository<Attachment, String>, JpaSpecificationExecutor<Attachment> {
}
