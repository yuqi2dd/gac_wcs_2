package com.worldline.wcs.web.casemanager.fieldexport;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.casemanager.fieldexport.controller.FieldExportController;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportOptionDto;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportOptionsResponse;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportRequest;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportSubmitResponse;
import com.worldline.wcs.web.casemanager.fieldexport.service.FieldExportService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class FieldExportControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private FieldExportService fieldExportService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FieldExportController(fieldExportService)).build();
    }

    @Test
    void fieldExportOptionsCanBeLoaded() throws Exception {
        when(fieldExportService.fieldExportOptions("TASK-1")).thenReturn(new FieldExportOptionsResponse(
                "TASK-1",
                "CASE-1",
                "CN-1",
                false,
                List.of(new FieldExportOptionDto("SUA_0001", "补充协议")),
                "SUA_0001"));

        mockMvc.perform(get("/case-manager/collection-tasks/TASK-1/field-export-options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.taskId").value("TASK-1"))
                .andExpect(jsonPath("$.data.templates[0].value").value("SUA_0001"));
    }

    @Test
    void fieldExportSubmitReturnsRelativePath() throws Exception {
        when(fieldExportService.export(org.mockito.ArgumentMatchers.eq("TASK-1"), any(FieldExportRequest.class)))
                .thenReturn(new FieldExportSubmitResponse("CN-1_SUA_0001_20260801213000.docx", "20260801/SUA_0001/a.docx"));

        FieldExportRequest request = new FieldExportRequest();
        request.setTemplateId("SUA_0001");

        mockMvc.perform(post("/case-manager/collection-tasks/TASK-1/field-export")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.relativePath").value("20260801/SUA_0001/a.docx"));
    }

    @Test
    void fieldExportDownloadDelegatesToService() throws Exception {
        Resource resource = new ByteArrayResource("ok".getBytes());
        when(fieldExportService.download("TASK-1", "20260801/SUA_0001/a.docx"))
                .thenReturn(ResponseEntity.ok(resource));

        mockMvc.perform(get("/case-manager/collection-tasks/TASK-1/field-export/download")
                        .param("file", "20260801/SUA_0001/a.docx"))
                .andExpect(status().isOk());
    }
}
