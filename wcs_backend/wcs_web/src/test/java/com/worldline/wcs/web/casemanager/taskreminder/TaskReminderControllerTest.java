package com.worldline.wcs.web.casemanager.taskreminder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.casemanager.taskreminder.controller.TaskReminderController;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderDeleteRequest;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderDetailDto;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderListItem;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderOpenRequest;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderQueryResponse;
import com.worldline.wcs.web.casemanager.taskreminder.service.TaskReminderService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskReminderController.class)
@AutoConfigureMockMvc(addFilters = false)
class TaskReminderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskReminderService taskReminderService;

    @Test
    void queryReturnsPagedItems() throws Exception {
        when(taskReminderService.query("u1", "p1", 1, 10)).thenReturn(
                new TaskReminderQueryResponse(
                        List.of(new TaskReminderListItem(
                                "R1", "C001", "张三", "12", "1000", "电话催收", "电催岗", "2026-06-18 10:00:00", "N")),
                        1,
                        1,
                        10));

        mockMvc.perform(get("/wcs/case-manager/task-reminder/query")
                        .header("X-User-Id", "u1")
                        .header("X-Position-Id", "p1")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].remindId").value("R1"));
    }

    @Test
    void openReturnsReminderDetail() throws Exception {
        when(taskReminderService.open(eq("u1"), eq("p1"), any(TaskReminderOpenRequest.class)))
                .thenReturn(new TaskReminderDetailDto("R1", "提醒内容", "Y"));

        mockMvc.perform(post("/wcs/case-manager/task-reminder/open")
                        .header("X-User-Id", "u1")
                        .header("X-Position-Id", "p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskReminderOpenRequest("R1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.remindId").value("R1"))
                .andExpect(jsonPath("$.data.status").value("Y"));
    }

    @Test
    void deleteAcceptsPayload() throws Exception {
        mockMvc.perform(post("/wcs/case-manager/task-reminder/delete")
                        .header("X-User-Id", "u1")
                        .header("X-Position-Id", "p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskReminderDeleteRequest(List.of("R1", "R2")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
