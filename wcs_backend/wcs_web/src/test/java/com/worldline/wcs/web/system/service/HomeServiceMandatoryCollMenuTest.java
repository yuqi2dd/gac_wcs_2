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

class HomeServiceMandatoryCollMenuTest {

    @Test
    void mapMenuUrlSupportsMandatoryCollMenus() throws Exception {
        HomeService service = new HomeService(
                Mockito.mock(PositionRepository.class),
                Mockito.mock(RolePositionRepository.class),
                Mockito.mock(RoleModelRepository.class),
                Mockito.mock(ModelRepository.class),
                Mockito.mock(ModelTypeRepository.class));
        Method method = HomeService.class.getDeclaredMethod("mapMenuUrl", String.class);
        method.setAccessible(true);

        String createRoute = (String) method.invoke(service,
                "base/mandatoryColl/contractquery.jsp?objectName=ContractQueryMC&objectEvent=View&queryType=McContract");
        String manageRoute = (String) method.invoke(service,
                "base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query");

        assertThat(createRoute).isEqualTo("/default/case-manager/mandatory-coll/create");
        assertThat(manageRoute).isEqualTo("/default/case-manager/mandatory-coll/manage");
    }
}

