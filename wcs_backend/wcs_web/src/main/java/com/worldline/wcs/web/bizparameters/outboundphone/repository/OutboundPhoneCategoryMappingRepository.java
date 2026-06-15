package com.worldline.wcs.web.bizparameters.outboundphone.repository;

import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingRow;
import com.worldline.wcs.web.bizparameters.outboundphone.entity.OutboundPhoneCategoryMapping;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OutboundPhoneCategoryMappingRepository extends JpaRepository<OutboundPhoneCategoryMapping, String> {

    boolean existsByPhoneNoAndTaskCategoryId(String phoneNo, String taskCategoryId);

    @Query("""
            select new com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingRow(
                m.id,
                m.taskCategoryId,
                tc.taskCategoryNameCn,
                tc.taskCategoryNameEn,
                m.phoneNo
            )
            from OutboundPhoneCategoryMapping m
            left join TaskCategory tc on tc.taskCategoryId = m.taskCategoryId
            order by m.taskCategoryId asc, m.phoneNo asc
            """)
    List<OutboundPhoneCategoryMappingRow> findMappingRows();
}
