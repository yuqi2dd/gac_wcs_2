package com.worldline.wcs.base.jpa.attache;

import com.worldline.wcs.base.jpa.attache.ImageAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ImageAttachmentRepository extends JpaRepository<ImageAttachment, String>, JpaSpecificationExecutor<ImageAttachment> {
}
