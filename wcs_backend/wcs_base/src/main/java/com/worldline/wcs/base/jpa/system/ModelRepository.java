package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.dto.ModelDto;
import com.worldline.wcs.base.jpa.system.Model;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ModelRepository extends JpaRepository<Model, String>, JpaSpecificationExecutor<Model> {

    long countByModelTypeId(String modelTypeId);

    @Query("""
            select count(m)
            from Model m
            where lower(trim(m.modelTypeId)) = lower(trim(:modelTypeId))
            """)
    long countByModelTypeIdIgnoreCase(@Param("modelTypeId") String modelTypeId);

    @Query("""
            select m
            from Model m
            where lower(trim(m.modelId)) = lower(trim(:modelId))
            """)
    Optional<Model> findByIdIgnoreCase(@Param("modelId") String modelId);

    List<Model> findByModelIdIn(Collection<String> modelIds);

    @Query("""
            select new com.worldline.wcs.base.jpa.system.dto.ModelDto(
                m.modelId,
                m.modelTypeId,
                mt.modeltypeName,
                mt.modeltypeNameEn,
                coalesce(mt.modeltypeName, mt.modeltypeNameEn),
                m.modelName,
                m.modelNameEng,
                m.modelUrl,
                m.modelKey,
                m.icon)
            from Model m
            left join ModelType mt on mt.modelTypeId = m.modelTypeId
            where lower(trim(m.modelId)) = lower(trim(:modelId))
            """)
    Optional<ModelDto> findDtoByModelId(@Param("modelId") String modelId);

    @Query("""
            select new com.worldline.wcs.base.jpa.system.dto.ModelDto(
                m.modelId,
                m.modelTypeId,
                mt.modeltypeName,
                mt.modeltypeNameEn,
                coalesce(mt.modeltypeName, mt.modeltypeNameEn),
                m.modelName,
                m.modelNameEng,
                m.modelUrl,
                m.modelKey,
                m.icon)
            from Model m
            left join ModelType mt on mt.modelTypeId = m.modelTypeId
            where (:modelId is null or lower(m.modelId) like lower(concat('%', :modelId, '%')))
              and (:modelName is null or lower(m.modelName) like lower(concat('%', :modelName, '%'))
                   or lower(m.modelNameEng) like lower(concat('%', :modelName, '%')))
              and (:modelTypeName is null or lower(mt.modeltypeName) like lower(concat('%', :modelTypeName, '%'))
                   or lower(mt.modeltypeNameEn) like lower(concat('%', :modelTypeName, '%')))
            order by mt.sort, m.modelTypeId, m.modelId
            """)
    Page<ModelDto> query(
            @Param("modelId") String modelId,
            @Param("modelName") String modelName,
            @Param("modelTypeName") String modelTypeName,
            Pageable pageable);
}
