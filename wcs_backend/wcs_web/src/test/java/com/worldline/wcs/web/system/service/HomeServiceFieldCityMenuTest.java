package com.worldline.wcs.web.system.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.worldline.wcs.base.jpa.system.repository.ModelRepository;
import com.worldline.wcs.base.jpa.system.repository.ModelTypeRepository;
import com.worldline.wcs.base.jpa.system.repository.PositionRepository;
import com.worldline.wcs.base.jpa.system.repository.RoleModelRepository;
import com.worldline.wcs.base.jpa.system.repository.RolePositionRepository;
import java.lang.reflect.Method;

import com.worldline.wcs.web.system.base.service.HomeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class HomeServiceFieldCityMenuTest {

    @Test
    void mapMenuUrlSupportsFieldAndControllerCityMenus() throws Exception {
        HomeService service = new HomeService(
                Mockito.mock(PositionRepository.class),
                Mockito.mock(RolePositionRepository.class),
                Mockito.mock(RoleModelRepository.class),
                Mockito.mock(ModelRepository.class),
                Mockito.mock(ModelTypeRepository.class));
        Method method = HomeService.class.getDeclaredMethod("mapMenuUrl", String.class);
        method.setAccessible(true);

        String fieldRoute = (String) method.invoke(service, "base/fieldcity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity");
        String controllerRoute = (String) method.invoke(service, "base/controllercity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity");

        assertThat(fieldRoute).isEqualTo("/default/system/field-city");
        assertThat(controllerRoute).isEqualTo("/default/system/controller-city");
    }
}
