package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.Position;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PositionRepository extends JpaRepository<Position, String>, JpaSpecificationExecutor<Position> {

    long countByParentPositionId(String positionId);

    List<Position> findByParentPositionIdAndPositionIdNot(String parentPositionId, String positionId);

    List<Position> findByParentPositionId(String parentPositionId);

    @Query("""
            select p
            from UserPosition up
            join Position p on p.positionId = up.positionId
            where up.userId = :userId
            order by up.positionId
            """)
    List<Position> findPositionsByUser(@Param("userId") String userId);
}
