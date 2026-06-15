package com.worldline.wcs.web.bizparameters.portfoliofreq;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PortfolioFreqController.class)
@AutoConfigureMockMvc(addFilters = false)
class PortfolioFreqControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PortfolioFreqService portfolioFreqService;

    @Test
    void queryEndpointReturnsOk() throws Exception {
        when(portfolioFreqService.query(1, 10)).thenReturn(
                new PortfolioFreqQueryResponse(
                        List.of(new PortfolioFreqDto("FIELD_COLL", "实地阶段", "Field Stage", "实地阶段", 5, "u1", "张三", "Tom", "张三", "2026-06-15 08:00:00")),
                        1,
                        1,
                        10,
                        1,
                        true,
                        true));

        mockMvc.perform(get("/wcs/portfolio/freq/query").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    void updateEndpointAcceptsPayload() throws Exception {
        mockMvc.perform(post("/wcs/portfolio/freq/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PortfolioFreqUpdateRequest("FIELD_COLL", 7))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
