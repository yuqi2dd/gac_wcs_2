package com.worldline.wcs.web.system.categoryposition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.operationlink.entity.TaskCategoryPosition;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import com.worldline.wcs.web.bizparameters.taskcategory.repository.TaskCategoryRepository;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionCreateRequest;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionPreAddResponse;
import com.worldline.wcs.web.system.categoryposition.dto.CategoryPositionUpdateRequest;
import com.worldline.wcs.web.system.categoryposition.repository.CategoryPositionRepository;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.repository.PositionRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryPositionServiceTest {

    @Mock
    private CategoryPositionRepository categoryPositionRepository;

    @Mock
    private TaskCategoryRepository taskCategoryRepository;

    @Mock
    private PositionRepository positionRepository;

    @InjectMocks
    private CategoryPositionService categoryPositionService;

    @Test
    void createSavesNewMapping() {
        TaskCategory category = taskCategory("D1", "电催队列", "Dialer Queue");
        Position position = position("POS001", "催收一组");
        CategoryPositionCreateRequest request = new CategoryPositionCreateRequest();
        request.setTaskCategoryId(" D1 ");
        request.setPositionId(" POS001 ");
        request.setPower(12);

        when(taskCategoryRepository.findById("D1")).thenReturn(Optional.of(category));
        when(positionRepository.findById("POS001")).thenReturn(Optional.of(position));
        when(categoryPositionRepository.existsByTaskCategoryIdAndPositionId("D1", "POS001")).thenReturn(false);

        categoryPositionService.create(request);

        ArgumentCaptor<TaskCategoryPosition> captor = ArgumentCaptor.forClass(TaskCategoryPosition.class);
        verify(categoryPositionRepository).save(captor.capture());
        assertThat(captor.getValue().getTaskCategoryId()).isEqualTo("D1");
        assertThat(captor.getValue().getPositionId()).isEqualTo("POS001");
        assertThat(captor.getValue().getPower()).isEqualTo(12);
    }

    @Test
    void createRejectsDuplicateMapping() {
        TaskCategory category = taskCategory("D1", "电催队列", "Dialer Queue");
        Position position = position("POS001", "催收一组");
        CategoryPositionCreateRequest request = new CategoryPositionCreateRequest();
        request.setTaskCategoryId("D1");
        request.setPositionId("POS001");
        request.setPower(5);

        when(taskCategoryRepository.findById("D1")).thenReturn(Optional.of(category));
        when(positionRepository.findById("POS001")).thenReturn(Optional.of(position));
        when(categoryPositionRepository.existsByTaskCategoryIdAndPositionId("D1", "POS001")).thenReturn(true);

        assertThatThrownBy(() -> categoryPositionService.create(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("already exists");
        verify(categoryPositionRepository, never()).save(any(TaskCategoryPosition.class));
    }

    @Test
    void preAddReturnsOnlyUnboundCandidates() {
        TaskCategory category = taskCategory("D1", "电催队列", "Dialer Queue");
        Position available = position("POS002", "催收二组");

        when(taskCategoryRepository.findById("D1")).thenReturn(Optional.of(category));
        when(categoryPositionRepository.findCandidatePositions("D1")).thenReturn(List.of(available));

        CategoryPositionPreAddResponse response = categoryPositionService.preAdd("D1");

        assertThat(response.taskCategoryId()).isEqualTo("D1");
        assertThat(response.taskCategoryName()).isEqualTo("电催队列");
        assertThat(response.candidates()).hasSize(1);
        assertThat(response.candidates().get(0).positionId()).isEqualTo("POS002");
    }

    @Test
    void updateRejectsOutOfRangePower() {
        TaskCategoryPosition mapping = new TaskCategoryPosition();
        mapping.setTaskCategoryId("D1");
        mapping.setPositionId("POS001");
        mapping.setPower(10);
        CategoryPositionUpdateRequest request = new CategoryPositionUpdateRequest();
        request.setPower(1000);

        when(categoryPositionRepository.findByTaskCategoryIdAndPositionId("D1", "POS001")).thenReturn(Optional.of(mapping));

        assertThatThrownBy(() -> categoryPositionService.update("D1", "POS001", request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("between 0 and 999");
        verify(categoryPositionRepository, never()).save(any(TaskCategoryPosition.class));
    }

    private TaskCategory taskCategory(String id, String nameCn, String nameEn) {
        TaskCategory taskCategory = new TaskCategory();
        taskCategory.setTaskCategoryId(id);
        taskCategory.setTaskCategoryNameCn(nameCn);
        taskCategory.setTaskCategoryNameEn(nameEn);
        return taskCategory;
    }

    private Position position(String id, String name) {
        Position position = new Position();
        position.setPositionId(id);
        position.setPositionName(name);
        return position;
    }
}
