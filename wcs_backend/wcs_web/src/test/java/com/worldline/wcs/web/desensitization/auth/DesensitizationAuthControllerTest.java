package com.worldline.wcs.web.desensitization.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.desensitization.auth.controller.DesensitizationAuthController;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.BatchApplyResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.EnabledResponse;
import com.worldline.wcs.web.desensitization.auth.service.DesensitizationAuthService;
import com.worldline.wcs.web.security.JwtService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DesensitizationAuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class DesensitizationAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DesensitizationAuthService desensitizationAuthService;

    @MockBean
    private JwtService jwtService;

    @Test
    void enabledReturnsOpenFlag() throws Exception {
        when(desensitizationAuthService.checkEnabled()).thenReturn(new EnabledResponse(true, "Y"));

        mockMvc.perform(get("/desensitization/auth/enabled"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.open").value(true))
                .andExpect(jsonPath("$.data.result").value("Y"));
    }

    @Test
    void batchApplyReturnsCounts() throws Exception {
        when(desensitizationAuthService.batchApply(any())).thenReturn(new BatchApplyResponse(1, 0, List.of()));

        mockMvc.perform(post("/desensitization/auth/batch-apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("contractNos", List.of("CN001")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.successCount").value(1))
                .andExpect(jsonPath("$.data.failCount").value(0));
    }
}
