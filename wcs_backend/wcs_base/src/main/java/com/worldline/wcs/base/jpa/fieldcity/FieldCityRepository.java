package com.worldline.wcs.base.jpa.fieldcity;

import com.worldline.wcs.base.jpa.fieldcity.FieldCity;
import com.worldline.wcs.base.jpa.fieldcity.FieldCityId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FieldCityRepository extends JpaRepository<FieldCity, FieldCityId>, JpaSpecificationExecutor<FieldCity> {

    Page<FieldCity> findByIsControllerOrderByCityCdeAscPositionIdAsc(String isController, Pageable pageable);

    List<FieldCity> findByIsControllerAndCityCdeOrderByPositionIdAsc(String isController, String cityCde);

    Optional<FieldCity> findByCityCdeAndPositionId(String cityCde, String positionId);

    void deleteByCityCdeAndPositionId(String cityCde, String positionId);
}
