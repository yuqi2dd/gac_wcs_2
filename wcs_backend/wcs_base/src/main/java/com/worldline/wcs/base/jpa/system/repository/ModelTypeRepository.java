package com.worldline.wcs.base.jpa.system.repository;

import com.worldline.wcs.base.jpa.system.entity.ModelType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ModelTypeRepository extends JpaRepository<ModelType, String>, JpaSpecificationExecutor<ModelType> {

    @Query("""
            select mt
            from ModelType mt
            where lower(trim(mt.modelTypeId)) = lower(trim(:modelTypeId))
            """)
    Optional<ModelType> findByIdIgnoreCase(@Param("modelTypeId") String modelTypeId);

    @Query("""
            select mt
            from ModelType mt
            order by mt.sort, mt.modelTypeId
            """)
    List<ModelType> findAllForOptions();
}
