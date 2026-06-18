package com.worldline.wcs.base.jpa.categoryposition;

import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPosition;
import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPositionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskCategoryPositionRepository extends JpaRepository<TaskCategoryPosition, TaskCategoryPositionId>, JpaSpecificationExecutor<TaskCategoryPosition> {
}
