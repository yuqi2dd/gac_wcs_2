package com.worldline.wcs.web.casemanager.straw;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.casemanager.straw.controller.StrawController;
import com.worldline.wcs.web.casemanager.straw.dto.StrawOptionsResponse;
import com.worldline.wcs.web.casemanager.straw.dto.StrawRequest;
import com.worldline.wcs.web.casemanager.straw.dto.StrawSubmitResponse;
import com.worldline.wcs.web.casemanager.straw.service.StrawService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class StrawControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private StrawService strawService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new StrawController(strawService)).build();
    }

    @Test
    void strawOptionsCanBeLoaded() throws Exception {
        when(strawService.strawOptions("TASK-1")).thenReturn(new StrawOptionsResponse(
                "TASK-1", "CASE-1", "CN-1", "T", "张三", "ID-1", "13800000000", "住址", "公司", "单位"));

        mockMvc.perform(get("/case-manager/collection-tasks/TASK-1/straw-options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.taskId").value("TASK-1"))
                .andExpect(jsonPath("$.data.hasStrawbuyer").value("T"));
    }

    @Test
    void saveStrawReturnsRefreshScope() throws Exception {
        when(strawService.saveStraw(org.mockito.ArgumentMatchers.eq("TASK-1"), any(StrawRequest.class)))
                .thenReturn(new StrawSubmitResponse("detail"));

        StrawRequest request = new StrawRequest();
        request.setHasStrawbuyer("F");
        mockMvc.perform(post("/case-manager/collection-tasks/TASK-1/straw")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.refreshScope").value("detail"));
    }
}
