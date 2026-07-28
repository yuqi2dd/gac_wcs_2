package com.worldline.wcs.base.jpa.task;

import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RuTaskRepository extends JpaRepository<RuTask, String>, JpaSpecificationExecutor<RuTask> {

    List<RuTask> findByCaseIdOrderByCreateTimeDesc(String caseId);

    /**
     * 直接将未关闭任务标记为已处理；appointDate 为空时保留原值。
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update RuTask t
               set t.status = :status,
                   t.lastUpdateTime = :updateTime,
                   t.handler = :handler,
                   t.appointDate = coalesce(:appointDate, t.appointDate)
             where t.taskId = :taskId
               and t.closedTime is null
            """)
    int markHandled(
            @Param("taskId") String taskId,
            @Param("status") String status,
            @Param("updateTime") Date updateTime,
            @Param("handler") String handler,
            @Param("appointDate") Date appointDate);

    /** 直接关闭未关闭任务。 */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update RuTask t
               set t.closedTime = :closedTime,
                   t.closeBy = :closeBy
             where t.taskId = :taskId
               and t.closedTime is null
            """)
    int closeOpenTask(
            @Param("taskId") String taskId,
            @Param("closedTime") Date closedTime,
            @Param("closeBy") String closeBy);

    /** 直接变更未关闭任务的队列。 */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update RuTask t
               set t.taskCategoryId = :taskCategoryId,
                   t.lastUpdateTime = :updateTime,
                   t.handler = :handler
             where t.taskId = :taskId
               and t.closedTime is null
            """)
    int transferCategory(
            @Param("taskId") String taskId,
            @Param("taskCategoryId") String taskCategoryId,
            @Param("updateTime") Date updateTime,
            @Param("handler") String handler);
}
