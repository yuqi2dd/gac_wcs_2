package com.worldline.wcs.base.jpa.taskreminder;

import com.worldline.wcs.base.jpa.taskreminder.RemindInfo;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RemindInfoRepository extends JpaRepository<RemindInfo, String>, JpaSpecificationExecutor<RemindInfo> {

    long countByRemindIdIn(Collection<String> remindIds);
}
