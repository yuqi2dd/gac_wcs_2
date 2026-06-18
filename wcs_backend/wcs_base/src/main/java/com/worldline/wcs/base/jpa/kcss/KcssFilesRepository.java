package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssFiles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssFilesRepository extends JpaRepository<KcssFiles, String>, JpaSpecificationExecutor<KcssFiles> {
}
