package com.worldline.wcs.web.templatemanagement.channeltemplateauth;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.controller.ChannelTemplateAuthController;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthDetailDto;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthListItem;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthOptionDto;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthPreloadResponse;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthQueryResponse;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthSaveRequest;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.service.ChannelTemplateAuthService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ChannelTemplateAuthControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ChannelTemplateAuthService channelTemplateAuthService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ChannelTemplateAuthController(channelTemplateAuthService))
                .build();
    }

    @Test
    void queryReturnsPagedItems() throws Exception {
        when(channelTemplateAuthService.query(1, 10)).thenReturn(new ChannelTemplateAuthQueryResponse(
                List.of(new ChannelTemplateAuthListItem("1", "T01", "电催队列", "1001", "信函", "TMP01", "首催模板")),
                1,
                1,
                10,
                1,
                true,
                true));

        mockMvc.perform(get("/template-management/channel-template-auth/query")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].taskCategoryName").value("电催队列"));
    }

    @Test
    void preUpdateReturnsOptionsAndRecord() throws Exception {
        when(channelTemplateAuthService.preUpdate("1")).thenReturn(new ChannelTemplateAuthPreloadResponse(
                List.of(new ChannelTemplateAuthOptionDto("T01", "电催队列", null)),
                List.of(new ChannelTemplateAuthOptionDto("1001", "信函", null)),
                List.of(new ChannelTemplateAuthOptionDto("TMP01", "首催模板", Map.of("contentTypeId", "1001"))),
                new ChannelTemplateAuthDetailDto("1", "T01", "电催队列", "1001", "信函", "TMP01", "首催模板")));

        mockMvc.perform(get("/template-management/channel-template-auth/preupdate")
                        .param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.record.id").value("1"))
                .andExpect(jsonPath("$.data.contentTemplateOptions[0].extra.contentTypeId").value("1001"));
    }

    @Test
    void addAcceptsPayload() throws Exception {
        mockMvc.perform(post("/template-management/channel-template-auth/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChannelTemplateAuthSaveRequest(null, "T01", "1001", "TMP01"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void viewDetailReturnsRecord() throws Exception {
        when(channelTemplateAuthService.detail("1"))
                .thenReturn(new ChannelTemplateAuthDetailDto("1", "T01", "电催队列", "1001", "信函", "TMP01", "首催模板"));

        mockMvc.perform(get("/template-management/channel-template-auth/viewdetail")
                        .param("id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contentTemplateName").value("首催模板"));
    }

    @Test
    void removeReturnsSuccess() throws Exception {
        mockMvc.perform(delete("/template-management/channel-template-auth/remove/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
