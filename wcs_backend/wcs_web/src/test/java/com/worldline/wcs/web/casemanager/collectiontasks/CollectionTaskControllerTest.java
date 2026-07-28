package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.casemanager.collectiontasks.controller.CollectionTaskController;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCategoryDto;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CarInfoImportService;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionActionService;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionTaskService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CollectionTaskControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CollectionTaskService collectionTaskService;

    @Mock
    private CollectionActionService collectionActionService;

    @Mock
    private CarInfoImportService carInfoImportService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new CollectionTaskController(
                                collectionTaskService, collectionActionService, carInfoImportService))
                .build();
    }

    @Test
    void categoriesDoesNotRequireControllerHeaderParameters() throws Exception {
        when(collectionTaskService.categories()).thenReturn(List.of(
                new CollectionTaskCategoryDto("CAT-1", "M1案件", "M1 Cases", 1, 0, 0, "USER")));

        mockMvc.perform(get("/case-manager/collection-tasks/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].taskCategoryId").value("CAT-1"));
    }
}
