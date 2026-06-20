package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseflag.CaseFlagTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseflag.CaseFlagTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseflag.CaseFlagTabService;
import com.worldline.wcs.web.config.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CaseFlagTabControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CaseFlagTabService caseFlagTabService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CaseFlagTabController(caseFlagTabService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void detailReturnsApiResponse() throws Exception {
        when(caseFlagTabService.detail(eq("CASE-1"), eq("TASK-1"), eq("CAT-1"), eq("POS-1")))
                .thenReturn(new CaseFlagTabDto(
                        new CaseFlagTabDto.CaseFlagAddressSection("Home A", "Home B", "Home C"),
                        new CaseFlagTabDto.CaseFlagAddressSection("Work A", "Work B", "Work C"),
                        "Fraud One",
                        "VIP Group",
                        "Straw Buyer",
                        "Field Visit",
                        "Vehicle Flag",
                        "Y",
                        "N",
                        "Y",
                        "Y",
                        "N",
                        "W",
                        "Y"));

        mockMvc.perform(get("/case-manager/collection-tasks/tabs/case-flag")
                        .header("X-Position-Id", "POS-1")
                        .param("caseId", "CASE-1")
                        .param("taskId", "TASK-1")
                        .param("taskCategoryId", "CAT-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.homeAddress.borrower").value("Home A"))
                .andExpect(jsonPath("$.data.litigaFlag").value("W"));
    }

    @Test
    void detailReturnsBusinessErrorWhenCaseIdMissing() throws Exception {
        when(caseFlagTabService.detail(eq(""), eq(null), eq(null), eq(null)))
                .thenThrow(new WcsException("CASE_FLAG_BAD_REQUEST", "caseId 不能为空"));

        mockMvc.perform(get("/case-manager/collection-tasks/tabs/case-flag")
                        .param("caseId", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("caseId 不能为空"));
    }
}
