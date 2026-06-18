package com.worldline.wcs.base.jpa.userpwd;

import com.worldline.wcs.base.jpa.userpwd.UserPassword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserPasswordRepository extends JpaRepository<UserPassword, String>, JpaSpecificationExecutor<UserPassword> {
}
