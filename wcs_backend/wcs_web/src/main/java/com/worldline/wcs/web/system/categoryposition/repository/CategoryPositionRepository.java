package com.worldline.wcs.web.system.categoryposition.repository;

import com.worldline.wcs.web.bizparameters.operationlink.entity.TaskCategoryPosition;
import com.worldline.wcs.web.bizparameters.operationlink.entity.TaskCategoryPositionId;
import com.worldline.wcs.web.system.entity.Position;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryPositionRepository extends JpaRepository<TaskCategoryPosition, TaskCategoryPositionId> {

    List<TaskCategoryPosition> findByTaskCategoryIdOrderByPositionId(String taskCategoryId);

    Optional<TaskCategoryPosition> findByTaskCategoryIdAndPositionId(String taskCategoryId, String positionId);

    boolean existsByTaskCategoryIdAndPositionId(String taskCategoryId, String positionId);

    void deleteByTaskCategoryIdAndPositionId(String taskCategoryId, String positionId);

    @Query("""
            select p
            from Position p
            where not exists (
                select 1
                from TaskCategoryPosition tcp
                where tcp.taskCategoryId = :taskCategoryId
                  and tcp.positionId = p.positionId
            )
            order by p.positionId
            """)
    List<Position> findCandidatePositions(@Param("taskCategoryId") String taskCategoryId);
}
