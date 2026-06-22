package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.casemanager.collectiontasks.tabs.collectionhistory.CollectionHistoryTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.collectionhistory.CollectionHistoryTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.collectionhistory.CollectionHistoryTabService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CollectionHistoryTabControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CollectionHistoryTabService collectionHistoryTabService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CollectionHistoryTabController(collectionHistoryTabService)).build();
    }

    @Test
    void detailDoesNotRequireControllerHeaderParameters() throws Exception {
        when(collectionHistoryTabService.detail(
                eq("CASE-1"),
                eq("U001"),
                eq("AC01"),
                eq("memo"),
                eq("2026-06-01"),
                eq("2026-06-30")))
                .thenReturn(new CollectionHistoryTabDto(
                        new CollectionHistoryTabDto.CollectionHistoryFilter(
                                "CASE-1", "U001", "AC01", "memo", "2026-06-01", "2026-06-30"),
                        null,
                        false,
                        List.of(),
                        List.of(),
                        List.of()));

        mockMvc.perform(get("/case-manager/tabs/collection-history")
                        .param("caseId", "CASE-1")
                        .param("userIdKeyword", "U001")
                        .param("actionCodeKeyword", "AC01")
                        .param("memoKeyword", "memo")
                        .param("collectionDateFrom", "2026-06-01")
                        .param("collectionDateTo", "2026-06-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.filter.caseId").value("CASE-1"));
    }
}
