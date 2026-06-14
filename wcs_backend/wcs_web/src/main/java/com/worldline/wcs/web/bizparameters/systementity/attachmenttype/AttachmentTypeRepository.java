package com.worldline.wcs.web.bizparameters.systementity.attachmenttype;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AttachmentTypeRepository extends JpaRepository<AttachmentType, String>, JpaSpecificationExecutor<AttachmentType> {
}
