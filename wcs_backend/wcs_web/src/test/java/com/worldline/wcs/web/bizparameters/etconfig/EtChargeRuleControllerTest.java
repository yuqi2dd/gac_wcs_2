package com.worldline.wcs.web.bizparameters.etconfig;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EtChargeRuleController.class)
@AutoConfigureMockMvc(addFilters = false)
class EtChargeRuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EtChargeRuleService etChargeRuleService;

    @Test
    void queryEndpointReturnsOk() throws Exception {
        when(etChargeRuleService.query()).thenReturn(List.of(
                new EtChargeRuleDto(
                        "RULE-1",
                        "1",
                        "补偿金",
                        1,
                        2,
                        3,
                        new BigDecimal("4.50"),
                        new BigDecimal("5.50"),
                        10,
                        20,
                        "正常",
                        "产品A",
                        new BigDecimal("12.34"),
                        "备注")));

        mockMvc.perform(post("/wcs/bizparameters/et-charge-rule/query"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value("RULE-1"))
                .andExpect(jsonPath("$.data[0].etConfigTypeLabel").value("补偿金"));
    }

    @Test
    void updateEndpointAcceptsPayload() throws Exception {
        EtChargeRuleUpdateRequest request = new EtChargeRuleUpdateRequest(
                "RULE-1",
                "1",
                1,
                1,
                2,
                new BigDecimal("1.00"),
                new BigDecimal("2.00"),
                3,
                4,
                "正常",
                "产品A",
                new BigDecimal("5.50"),
                "备注");

        mockMvc.perform(put("/wcs/bizparameters/et-charge-rule/update/RULE-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void deleteEndpointReturnsOk() throws Exception {
        mockMvc.perform(delete("/wcs/bizparameters/et-charge-rule/delete/RULE-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
