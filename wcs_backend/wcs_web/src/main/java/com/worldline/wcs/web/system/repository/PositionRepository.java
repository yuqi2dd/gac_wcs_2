package com.worldline.wcs.web.system.repository;

import com.worldline.wcs.web.system.entity.Position;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PositionRepository extends JpaRepository<Position, String> {

    @Query(value = """
            select count(1)
            from SM_POSITION p
            where trim(p.PARENT_POSITION_ID) = trim(:positionId)
            """, nativeQuery = true)
    long countChildren(@Param("positionId") String positionId);

    @Query(value = """
            select count(1)
            from SM_USER_POSITION up
            where trim(up.POSITION_ID) = trim(:positionId)
            """, nativeQuery = true)
    long countAssignedUsers(@Param("positionId") String positionId);

    @Query(value = """
            select count(1)
            from SM_ROLE_POSITION rp
            where trim(rp.POSITION_ID) = trim(:positionId)
            """, nativeQuery = true)
    long countAssignedRoles(@Param("positionId") String positionId);

    @Query(value = """
            select p.*
            from SM_USER_POSITION up
            join SM_POSITION p on p.POSITION_ID = up.POSITION_ID
            where trim(up.USER_ID) = trim(:userId)
            order by up.POSITION_ID
            """, nativeQuery = true)
    List<Position> findPositionsByUser(@Param("userId") String userId);

    @Query(value = """
            select trim(up.POSITION_ID)
            from SM_USER_POSITION up
            where trim(up.USER_ID) = trim(:userId)
            order by up.POSITION_ID
            fetch first 1 rows only
            """, nativeQuery = true)
    Optional<String> findFirstPositionIdByUser(@Param("userId") String userId);
}
