package com.worldline.wcs.web.templatemanagement.smstemplate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.templatemanagement.smstemplate.controller.SmsTemplateController;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateDetailDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateListItem;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateOptionDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplatePreloadResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import com.worldline.wcs.web.templatemanagement.smstemplate.service.SmsTemplateService;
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
class SmsTemplateControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private SmsTemplateService smsTemplateService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new SmsTemplateController(smsTemplateService))
                .build();
    }

    @Test
    void queryReturnsPagedItems() throws Exception {
        when(smsTemplateService.query(1, 10, new com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter("TMP", "首催")))
                .thenReturn(new SmsTemplateQueryResponse(
                        List.of(new SmsTemplateListItem("TMP00001", "首催短信", "1003", "短信", "N")),
                        1,
                        1,
                        10,
                        1,
                        true,
                        true));

        mockMvc.perform(get("/template-management/sms-template/query")
                        .param("page", "1")
                        .param("size", "10")
                        .param("contentTemplateId", "TMP")
                        .param("contentTemplateName", "首催"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].contentTemplateId").value("TMP00001"));
    }

    @Test
    void preAddReturnsOptions() throws Exception {
        when(smsTemplateService.preAdd()).thenReturn(new SmsTemplatePreloadResponse(
                "1003",
                "短信",
                "N",
                List.of(new SmsTemplateOptionDto("Y", "Y"), new SmsTemplateOptionDto("N", "N")),
                List.of(new SmsTemplateOptionDto("caseId", "caseId = 案件ID")),
                null));

        mockMvc.perform(get("/template-management/sms-template/preadd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contentTypeId").value("1003"))
                .andExpect(jsonPath("$.data.placeholderOptions[0].value").value("caseId"));
    }

    @Test
    void viewDetailReturnsRecord() throws Exception {
        when(smsTemplateService.detail("TMP00001"))
                .thenReturn(new SmsTemplateDetailDto("TMP00001", "首催短信", "1003", "短信", "模板内容", "N"));

        mockMvc.perform(get("/template-management/sms-template/viewdetail")
                        .param("id", "TMP00001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contentTemplateName").value("首催短信"));
    }

    @Test
    void addAcceptsPayload() throws Exception {
        mockMvc.perform(post("/template-management/sms-template/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new SmsTemplateSaveRequest(null, "TMP00001", "首催短信", "模板内容", "N"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void removeReturnsSuccess() throws Exception {
        mockMvc.perform(delete("/template-management/sms-template/remove/TMP00001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
