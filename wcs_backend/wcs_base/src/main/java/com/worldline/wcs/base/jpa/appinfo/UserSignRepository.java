package com.worldline.wcs.base.jpa.appinfo;

import com.worldline.wcs.base.jpa.appinfo.UserSign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserSignRepository extends JpaRepository<UserSign, String>, JpaSpecificationExecutor<UserSign> {
}
