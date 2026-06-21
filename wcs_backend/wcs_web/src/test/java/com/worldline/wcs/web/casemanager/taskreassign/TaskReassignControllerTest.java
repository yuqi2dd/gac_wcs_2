package com.worldline.wcs.web.casemanager.taskreassign;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.casemanager.taskreassign.controller.TaskReassignController;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignAssigneeOption;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignBatchRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignBatchResult;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignCancelRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignQueryRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignRow;
import com.worldline.wcs.web.casemanager.taskreassign.service.TaskReassignService;
import com.worldline.wcs.web.security.JwtService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskReassignController.class)
@AutoConfigureMockMvc(addFilters = false)
class TaskReassignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskReassignService taskReassignService;

    @MockBean
    private JwtService jwtService;

    @Test
    void queryReturnsPagedRows() throws Exception {
        when(taskReassignService.query(any())).thenReturn(PageInfo.of(
                1,
                10,
                1,
                List.of(new TaskReassignRow(
                        "TASK-1",
                        "张三",
                        15,
                        "1200.00",
                        "CN001",
                        "M1",
                        "上海",
                        "上海",
                        "浦东",
                        "王敏",
                        "PTP",
                        "专员A"))));

        SearchCommonVO<TaskReassignQueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new TaskReassignQueryRequest(
                "OUTSR_COLL", null, null, null, null, null, null,
                null, null, null, null, null, null));

        mockMvc.perform(post("/case-manager/task-reassign/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].taskId").value("TASK-1"));
    }

    @Test
    void assigneesReturnsOptions() throws Exception {
        when(taskReassignService.assignees("OUTSR_COLL"))
                .thenReturn(List.of(new TaskReassignAssigneeOption("U1", "专员A")));

        mockMvc.perform(get("/case-manager/task-reassign/assignees").param("caseType", "OUTSR_COLL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].value").value("U1"))
                .andExpect(jsonPath("$.data[0].label").value("专员A"));
    }

    @Test
    void reassignReturnsUpdatedCount() throws Exception {
        when(taskReassignService.reassign(eq("u1"), any(TaskReassignBatchRequest.class)))
                .thenReturn(new TaskReassignBatchResult(2));

        mockMvc.perform(post("/case-manager/task-reassign/reassign")
                        .header("X-User-Id", "u1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskReassignBatchRequest(
                                List.of("TASK-1", "TASK-2"),
                                "PAGE",
                                null,
                                "PS-01"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(2));
    }

    @Test
    void cancelReturnsUpdatedCount() throws Exception {
        when(taskReassignService.cancel(eq("u1"), any(TaskReassignCancelRequest.class)))
                .thenReturn(new TaskReassignBatchResult(1));

        mockMvc.perform(post("/case-manager/task-reassign/cancel")
                        .header("X-User-Id", "u1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskReassignCancelRequest(
                                List.of("TASK-1"),
                                "PAGE",
                                null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(1));
    }
}
