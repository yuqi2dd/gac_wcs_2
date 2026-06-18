package com.worldline.wcs.web.system.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.worldline.wcs.base.jpa.system.ModelRepository;
import com.worldline.wcs.base.jpa.system.ModelTypeRepository;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.RoleModelRepository;
import com.worldline.wcs.base.jpa.system.RolePositionRepository;
import java.lang.reflect.Method;

import com.worldline.wcs.web.system.base.service.HomeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class HomeServiceCsUserAreaMenuTest {

    @Test
    void mapMenuUrlSupportsCsUserAreaMenu() throws Exception {
        HomeService service = new HomeService(
                Mockito.mock(PositionRepository.class),
                Mockito.mock(RolePositionRepository.class),
                Mockito.mock(RoleModelRepository.class),
                Mockito.mock(ModelRepository.class),
                Mockito.mock(ModelTypeRepository.class));
        Method method = HomeService.class.getDeclaredMethod("mapMenuUrl", String.class);
        method.setAccessible(true);

        String route = (String) method.invoke(service, "base/csuserarea/csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser");

        assertThat(route).isEqualTo("/default/biz-parameters/cs-user-area");
    }
}
