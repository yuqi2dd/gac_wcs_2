package com.worldline.wcs.web.templatemanagement.scriptmanagement;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.templatemanagement.scriptmanagement.controller.ScriptManagementController;
import com.worldline.wcs.web.templatemanagement.scriptmanagement.service.ScriptManagementService;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateDetailDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateListItem;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateOptionDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplatePreloadResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ScriptManagementControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ScriptManagementService scriptManagementService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ScriptManagementController(scriptManagementService))
                .build();
    }

    @Test
    void queryReturnsPagedItems() throws Exception {
        when(scriptManagementService.query(1, 10, new SmsTemplateQueryFilter("SCR", "首催")))
                .thenReturn(new SmsTemplateQueryResponse(
                        List.of(new SmsTemplateListItem("SCR00001", "首催话术", "1004", "话术", null)),
                        1,
                        1,
                        10,
                        1,
                        true,
                        true));

        mockMvc.perform(get("/template-management/script-management/query")
                        .param("page", "1")
                        .param("size", "10")
                        .param("contentTemplateId", "SCR")
                        .param("contentTemplateName", "首催"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].contentTemplateId").value("SCR00001"));
    }

    @Test
    void preAddReturnsOptions() throws Exception {
        when(scriptManagementService.preAdd()).thenReturn(new SmsTemplatePreloadResponse(
                "1004",
                "话术",
                "N",
                List.of(),
                List.of(new SmsTemplateOptionDto("caseId", "caseId = 案件ID")),
                null));

        mockMvc.perform(get("/template-management/script-management/preadd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contentTypeId").value("1004"))
                .andExpect(jsonPath("$.data.disableFlagOptions").isArray())
                .andExpect(jsonPath("$.data.placeholderOptions[0].value").value("caseId"));
    }

    @Test
    void viewDetailReturnsRecord() throws Exception {
        when(scriptManagementService.detail("SCR00001"))
                .thenReturn(new SmsTemplateDetailDto("SCR00001", "首催话术", "1004", "话术", "模板内容", null));

        mockMvc.perform(get("/template-management/script-management/viewdetail")
                        .param("id", "SCR00001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contentTemplateName").value("首催话术"));
    }

    @Test
    void addAcceptsPayload() throws Exception {
        mockMvc.perform(post("/template-management/script-management/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new SmsTemplateSaveRequest(null, "SCR00001", "首催话术", "模板内容", "Y"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void removeReturnsSuccess() throws Exception {
        mockMvc.perform(delete("/template-management/script-management/remove/SCR00001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
