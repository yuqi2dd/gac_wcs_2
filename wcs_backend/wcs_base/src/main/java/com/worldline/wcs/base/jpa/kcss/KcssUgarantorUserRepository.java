package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssUgarantorUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssUgarantorUserRepository extends JpaRepository<KcssUgarantorUser, KcssUgarantorUserId>, JpaSpecificationExecutor<KcssUgarantorUser> {
}
