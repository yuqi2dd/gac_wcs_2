package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserPositionRepository extends JpaRepository<UserPosition, UserPositionId>, JpaSpecificationExecutor<UserPosition> {

    long countByPositionId(String positionId);

    void deleteByUserId(String userId);

    void deleteByPositionId(String positionId);

    void deleteByPositionIdAndUserId(String positionId, String userId);

    Optional<UserPosition> findFirstByUserIdOrderByPositionId(String userId);

    List<UserPosition> findByUserIdOrderByPositionId(String userId);

    List<UserPosition> findByPositionIdOrderByUserId(String positionId);
}
