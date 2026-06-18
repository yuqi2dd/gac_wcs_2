package com.worldline.wcs.web.system.maintainhistory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.maintainhistory.dto.MaintainHistoryFilterDto;
import com.worldline.wcs.base.jpa.maintainhistory.entity.MaintainHistory;
import com.worldline.wcs.base.jpa.maintainhistory.repository.MaintainHistoryRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class MaintainHistoryServiceTest {

    @Mock
    private MaintainHistoryRepository maintainHistoryRepository;

    @InjectMocks
    private MaintainHistoryService maintainHistoryService;

    @Test
    void queryUsesDefaultPagingAndMapsResult() {
        MaintainHistory entity = new MaintainHistory();
        entity.setLogId("1");
        entity.setModleType("用户管理");
        entity.setOperateType("新增");
        entity.setOperator("tester");
        entity.setOperateTime(dateOf("2026-06-14 10:20:30"));
        entity.setContent("新增记录.user1.");

        when(maintainHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));

        var page = maintainHistoryService.query(null);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(maintainHistoryRepository).findAll(any(Specification.class), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();

        assertThat(page.pageIndex()).isEqualTo(1);
        assertThat(page.pageSize()).isEqualTo(10);
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).operateTime()).isEqualTo("2026-06-14 10:20:30");
        assertThat(pageable.getSort().toString()).isEqualTo("operateTime: DESC,logId: DESC");
    }

    @Test
    void queryTreatsZeroPageSizeAsBatchQuery() {
        SearchCommonVO<MaintainHistoryFilterDto> req = new SearchCommonVO<>();
        req.setPageIndex(2);
        req.setPageSize(0);

        when(maintainHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(Page.empty());

        maintainHistoryService.query(req);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(maintainHistoryRepository).findAll(any(Specification.class), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(1000);
    }

    @Test
    void buildSpecAppliesLikeFilters() {
        Specification<MaintainHistory> spec = maintainHistoryService.buildSpec("用户", "新增", "admin");

        @SuppressWarnings("unchecked")
        Root<MaintainHistory> root = (Root<MaintainHistory>) org.mockito.Mockito.mock(Root.class);
        @SuppressWarnings("unchecked")
        Path<String> modelTypePath = (Path<String>) org.mockito.Mockito.mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<String> operateTypePath = (Path<String>) org.mockito.Mockito.mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<String> operatorPath = (Path<String>) org.mockito.Mockito.mock(Path.class);
        @SuppressWarnings("unchecked")
        jakarta.persistence.criteria.CriteriaQuery<MaintainHistory> query =
                (jakarta.persistence.criteria.CriteriaQuery<MaintainHistory>) org.mockito.Mockito.mock(jakarta.persistence.criteria.CriteriaQuery.class);
        CriteriaBuilder cb = org.mockito.Mockito.mock(CriteriaBuilder.class);
        Predicate predicate = org.mockito.Mockito.mock(Predicate.class);

        when(root.<String>get("modleType")).thenReturn(modelTypePath);
        when(root.<String>get("operateType")).thenReturn(operateTypePath);
        when(root.<String>get("operator")).thenReturn(operatorPath);
        when(cb.conjunction()).thenReturn(predicate);
        when(cb.like(modelTypePath, "%用户%")).thenReturn(predicate);
        when(cb.like(operateTypePath, "%新增%")).thenReturn(predicate);
        when(cb.like(operatorPath, "%admin%")).thenReturn(predicate);
        when(cb.and(predicate, predicate)).thenReturn(predicate);

        Predicate result = spec.toPredicate(root, query, cb);

        assertThat(result).isSameAs(predicate);
        verify(cb).like(modelTypePath, "%用户%");
        verify(cb).like(operateTypePath, "%新增%");
        verify(cb).like(operatorPath, "%admin%");
    }

    private Date dateOf(String value) {
        LocalDateTime localDateTime = LocalDateTime.parse(value, MaintainHistoryService.DATE_TIME_FORMAT);
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
