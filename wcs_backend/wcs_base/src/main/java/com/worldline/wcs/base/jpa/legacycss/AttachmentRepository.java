package com.worldline.wcs.base.jpa.legacycss;

import com.worldline.wcs.base.jpa.legacycss.Attachment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AttachmentRepository extends JpaRepository<Attachment, String>, JpaSpecificationExecutor<Attachment> {
    List<Attachment> findByCaseIdOrderByUploadTimeDesc(String caseId);
}
