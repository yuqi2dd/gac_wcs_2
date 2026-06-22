package com.worldline.wcs.web.context;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserPrincipal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class CurrentRequestContextServiceTest {

    private final CurrentRequestContextService service = new CurrentRequestContextService();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void currentReturnsUserAndPositionFromContext() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new UserPrincipal("U001", "tester", List.of("ADMIN")),
                null,
                List.of()));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CurrentRequestContext.POSITION_ID_HEADER, "P001");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        CurrentRequestContextSnapshot context = service.current();

        assertThat(context.userId()).isEqualTo("U001");
        assertThat(context.positionId()).isEqualTo("P001");
    }

    @Test
    void currentPositionIdThrowsWhenMissing() {
        assertThatThrownBy(service::currentPositionId)
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("X-Position-Id");
    }
}
