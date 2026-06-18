package com.worldline.wcs.web.system.sensitiveoperation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.sensitiveoperation.dto.SensitiveOperationFilterDto;
import com.worldline.wcs.base.jpa.system.entity.AppSensitiveHis;
import com.worldline.wcs.base.jpa.system.repository.AppSensitiveHisRepository;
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
class SensitiveOperationServiceTest {

    @Mock
    private AppSensitiveHisRepository appSensitiveHisRepository;

    @InjectMocks
    private SensitiveOperationService sensitiveOperationService;

    @Test
    void queryUsesDefaultPagingAndMapsResult() {
        AppSensitiveHis entity = new AppSensitiveHis();
        entity.setId("1");
        entity.setModelType("CASE");
        entity.setOperateType("UPDATE");
        entity.setOperator("tester");
        entity.setOperateTime(dateOf("2026-06-13 10:20:30"));
        entity.setContent("updated record");

        when(appSensitiveHisRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));

        var page = sensitiveOperationService.query(null);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(appSensitiveHisRepository).findAll(any(Specification.class), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();

        assertThat(page.pageIndex()).isEqualTo(1);
        assertThat(page.pageSize()).isEqualTo(10);
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).operateTime()).isEqualTo("2026-06-13 10:20:30");
        assertThat(pageable.getPageNumber()).isEqualTo(0);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getSort().toString()).isEqualTo("operateTime: DESC,id: DESC");
    }

    @Test
    void queryTreatsZeroPageSizeAsBatchQuery() {
        SearchCommonVO<SensitiveOperationFilterDto> req = new SearchCommonVO<>();
        req.setPageIndex(2);
        req.setPageSize(0);

        when(appSensitiveHisRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(Page.empty());

        sensitiveOperationService.query(req);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(appSensitiveHisRepository).findAll(any(Specification.class), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(1000);
    }

    @Test
    void buildSpecAppliesAllFilters() {
        Date start = dateOf("2026-06-01 00:00:00");
        Date end = dateOf("2026-06-13 23:59:59");
        Specification<AppSensitiveHis> spec = sensitiveOperationService.buildSpec("CASE", "UPDATE", "tester", start, end);

        @SuppressWarnings("unchecked")
        Root<AppSensitiveHis> root = (Root<AppSensitiveHis>) org.mockito.Mockito.mock(Root.class);
        @SuppressWarnings("unchecked")
        Path<String> modelTypePath = (Path<String>) org.mockito.Mockito.mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<String> operateTypePath = (Path<String>) org.mockito.Mockito.mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<String> operatorPath = (Path<String>) org.mockito.Mockito.mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<Date> operateTimePath = (Path<Date>) org.mockito.Mockito.mock(Path.class);
        @SuppressWarnings("unchecked")
        jakarta.persistence.criteria.CriteriaQuery<AppSensitiveHis> query =
                (jakarta.persistence.criteria.CriteriaQuery<AppSensitiveHis>) org.mockito.Mockito.mock(jakarta.persistence.criteria.CriteriaQuery.class);
        CriteriaBuilder cb = org.mockito.Mockito.mock(CriteriaBuilder.class);
        Predicate predicate = org.mockito.Mockito.mock(Predicate.class);

        when(root.<String>get("modelType")).thenReturn(modelTypePath);
        when(root.<String>get("operateType")).thenReturn(operateTypePath);
        when(root.<String>get("operator")).thenReturn(operatorPath);
        when(root.<Date>get("operateTime")).thenReturn(operateTimePath);
        when(cb.conjunction()).thenReturn(predicate);
        when(cb.equal(modelTypePath, "CASE")).thenReturn(predicate);
        when(cb.equal(operateTypePath, "UPDATE")).thenReturn(predicate);
        when(cb.equal(operatorPath, "tester")).thenReturn(predicate);
        when(cb.greaterThanOrEqualTo(operateTimePath, start)).thenReturn(predicate);
        when(cb.lessThanOrEqualTo(operateTimePath, end)).thenReturn(predicate);
        when(cb.and(predicate, predicate)).thenReturn(predicate);

        Predicate result = spec.toPredicate(root, query, cb);

        assertThat(result).isSameAs(predicate);
        verify(cb).equal(modelTypePath, "CASE");
        verify(cb).equal(operateTypePath, "UPDATE");
        verify(cb).equal(operatorPath, "tester");
        verify(cb).greaterThanOrEqualTo(operateTimePath, start);
        verify(cb).lessThanOrEqualTo(operateTimePath, end);
    }

    private Date dateOf(String value) {
        LocalDateTime localDateTime = LocalDateTime.parse(value, SensitiveOperationService.DATE_TIME_FORMAT);
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
