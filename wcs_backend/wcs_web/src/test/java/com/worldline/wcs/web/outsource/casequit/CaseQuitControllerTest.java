package com.worldline.wcs.web.outsource.casequit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.outsource.casequit.controller.CaseQuitController;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.InitResponse;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.OptionItem;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QuitRequest;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QuitResult;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.Row;
import com.worldline.wcs.web.outsource.casequit.service.CaseQuitService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Controller 契约测试：使用 standalone MockMvc，避免拉起完整 Security 上下文。
 */
@ExtendWith(MockitoExtension.class)
class CaseQuitControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    @Mock
    private CaseQuitService caseQuitService;

    @InjectMocks
    private CaseQuitController caseQuitController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(caseQuitController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void initReturnsOptions() throws Exception {
        when(caseQuitService.init()).thenReturn(new InitResponse(
                "u01",
                "p01",
                List.of(new OptionItem("A1", "外包A")),
                List.of(new OptionItem("T1", "队列1")),
                List.of(new OptionItem("R1", "区域1"))));

        mockMvc.perform(get("/outsource/case-quit/init"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.userId").value("u01"))
                .andExpect(jsonPath("$.data.agents[0].label").value("外包A"));
    }

    @Test
    void queryReturnsPage() throws Exception {
        when(caseQuitService.query(any())).thenReturn(PageInfo.of(
                1,
                10,
                1,
                List.of(new Row(
                        "T1", "C1", "区域", "城市", "省份", "当事人", "CN1",
                        10, BigDecimal.TEN, "外包", "1", "2026-01-01", "2026-02-01",
                        BigDecimal.ONE, "队列"))));

        mockMvc.perform(post("/outsource/case-quit/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pageIndex":1,"pageSize":10,"filters":{"regionCde":"R1"}}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].taskId").value("T1"));
    }

    @Test
    void quitReturnsCount() throws Exception {
        when(caseQuitService.quit(any())).thenReturn(new QuitResult(2));
        QuitRequest body = new QuitRequest(
                List.of("T1", "T2"),
                "PAGE",
                new QueryRequest(
                        null, null, null, null, null, null, null, null,
                        null, null, null, null, null, null, null, null,
                        null, null, null, null, "R1", null, null, null));

        mockMvc.perform(post("/outsource/case-quit/quit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quitCount").value(2));
    }
}
