package com.worldline.wcs.base.jpa.wcsapp;

import com.worldline.wcs.base.jpa.wcsapp.AppSos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppSosRepository extends JpaRepository<AppSos, String>, JpaSpecificationExecutor<AppSos> {
}
