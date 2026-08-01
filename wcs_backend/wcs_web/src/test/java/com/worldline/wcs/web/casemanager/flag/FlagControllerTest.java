package com.worldline.wcs.web.casemanager.flag;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.casemanager.flag.controller.FlagController;
import com.worldline.wcs.web.casemanager.flag.dto.FlagOptionsResponse;
import com.worldline.wcs.web.casemanager.flag.dto.FlagRequest;
import com.worldline.wcs.web.casemanager.flag.dto.FlagSubmitResponse;
import com.worldline.wcs.web.casemanager.flag.service.FlagService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class FlagControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private FlagService flagService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FlagController(flagService)).build();
    }

    @Test
    void flagOptionsCanBeLoaded() throws Exception {
        when(flagService.flagOptions("TASK-1")).thenReturn(new FlagOptionsResponse(
                "TASK-1",
                "CASE-1",
                "CN-1",
                "SEQ-1",
                true,
                false,
                true,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                false,
                null,
                false,
                null,
                false,
                null,
                false,
                null,
                false,
                null,
                false,
                null,
                false,
                null,
                false,
                null,
                false,
                null,
                false,
                false,
                List.of(),
                false,
                null,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                false));

        mockMvc.perform(get("/case-manager/collection-tasks/TASK-1/flag-options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.taskId").value("TASK-1"));
    }

    @Test
    void saveFlagReturnsRefreshScope() throws Exception {
        when(flagService.saveFlag(org.mockito.ArgumentMatchers.eq("TASK-1"), org.mockito.ArgumentMatchers.any(FlagRequest.class)))
                .thenReturn(new FlagSubmitResponse("taskList"));

        String payload = objectMapper.writeValueAsString(new FlagRequest());
        mockMvc.perform(post("/case-manager/collection-tasks/TASK-1/flag")
                        .contentType("application/json")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.refreshScope").value("taskList"));
    }
}
