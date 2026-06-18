package com.worldline.wcs.base.jpa.system.repository;

import com.worldline.wcs.base.jpa.system.entity.UserPosition;
import com.worldline.wcs.base.jpa.system.entity.UserPositionId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPositionRepository extends JpaRepository<UserPosition, UserPositionId> {

    long countByPositionId(String positionId);

    void deleteByUserId(String userId);

    void deleteByPositionId(String positionId);

    void deleteByPositionIdAndUserId(String positionId, String userId);

    Optional<UserPosition> findFirstByUserIdOrderByPositionId(String userId);

    List<UserPosition> findByUserIdOrderByPositionId(String userId);

    List<UserPosition> findByPositionIdOrderByUserId(String positionId);
}
