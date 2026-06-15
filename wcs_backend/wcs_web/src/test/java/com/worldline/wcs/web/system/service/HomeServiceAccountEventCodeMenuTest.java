package com.worldline.wcs.web.system.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.worldline.wcs.web.system.repository.ModelRepository;
import com.worldline.wcs.web.system.repository.ModelTypeRepository;
import com.worldline.wcs.web.system.repository.PositionRepository;
import com.worldline.wcs.web.system.repository.RoleModelRepository;
import com.worldline.wcs.web.system.repository.RolePositionRepository;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class HomeServiceAccountEventCodeMenuTest {

    @Test
    void mapMenuUrlSupportsAccountEventCodeMenu() throws Exception {
        HomeService service = new HomeService(
                Mockito.mock(PositionRepository.class),
                Mockito.mock(RolePositionRepository.class),
                Mockito.mock(RoleModelRepository.class),
                Mockito.mock(ModelRepository.class),
                Mockito.mock(ModelTypeRepository.class));
        Method method = HomeService.class.getDeclaredMethod("mapMenuUrl", String.class);
        method.setAccessible(true);

        String route = (String) method.invoke(service, "base/acoountEventCode/accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList");

        assertThat(route).isEqualTo("/default/biz-parameters/account-event-code");
    }
}
