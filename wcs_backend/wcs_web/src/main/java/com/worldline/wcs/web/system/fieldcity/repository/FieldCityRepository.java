package com.worldline.wcs.web.system.fieldcity.repository;

import com.worldline.wcs.web.system.fieldcity.entity.FieldCity;
import com.worldline.wcs.web.system.fieldcity.entity.FieldCityId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FieldCityRepository extends JpaRepository<FieldCity, FieldCityId> {

    Page<FieldCity> findByIsControllerOrderByCityCdeAscPositionIdAsc(String isController, Pageable pageable);

    List<FieldCity> findByIsControllerAndCityCdeOrderByPositionIdAsc(String isController, String cityCde);

    Optional<FieldCity> findByCityCdeAndPositionId(String cityCde, String positionId);

    void deleteByCityCdeAndPositionId(String cityCde, String positionId);
}
