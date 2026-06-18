package com.worldline.wcs.base.jpa.system.repository;

import com.worldline.wcs.base.jpa.system.entity.Position;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PositionRepository extends JpaRepository<Position, String> {

    long countByParentPositionId(String positionId);

    @Query("""
            select p
            from UserPosition up
            join Position p on p.positionId = up.positionId
            where up.userId = :userId
            order by up.positionId
            """)
    List<Position> findPositionsByUser(@Param("userId") String userId);
}
