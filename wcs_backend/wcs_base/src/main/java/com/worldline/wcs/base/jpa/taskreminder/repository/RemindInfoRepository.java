package com.worldline.wcs.base.jpa.taskreminder.repository;

import com.worldline.wcs.base.jpa.taskreminder.entity.RemindInfo;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemindInfoRepository extends JpaRepository<RemindInfo, String> {

    long countByRemindIdIn(Collection<String> remindIds);
}
