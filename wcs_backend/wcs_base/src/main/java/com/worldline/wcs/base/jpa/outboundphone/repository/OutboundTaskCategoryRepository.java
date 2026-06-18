package com.worldline.wcs.base.jpa.outboundphone.repository;

import com.worldline.wcs.base.jpa.taskcategory.entity.TaskCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OutboundTaskCategoryRepository extends JpaRepository<TaskCategory, String> {

    @Query("""
            select tc
            from TaskCategory tc
            where tc.caseTypeId = 'PHONE_COLL'
            order by tc.taskCategoryId asc
            """)
    List<TaskCategory> findPhoneCollTaskCategories();
}
