package com.worldline.wcs.web.casemanager.flag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.caseflag.CaseFlag;
import com.worldline.wcs.base.jpa.caseflag.CaseFlagRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.litiga.BDLitigaRecordRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.casemanager.flag.dto.FlagRequest;
import com.worldline.wcs.web.casemanager.flag.dto.FlagSubmitResponse;
import com.worldline.wcs.web.casemanager.flag.service.FlagService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class FlagServiceTest {

    @Mock
    private CurrentRequestContextService currentRequestContextService;
    @Mock
    private RuTaskRepository ruTaskRepository;
    @Mock
    private CaseFlagRepository caseFlagRepository;
    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private WriteoffsRepository writeoffsRepository;
    @Mock
    private BDLitigaRecordRepository bdLitigaRecordRepository;
    @Mock
    private TaskCategoryRepository taskCategoryRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private SystemBusinessDateService businessDateService;

    private FlagService flagService;

    @BeforeEach
    void setUp() {
        flagService = new FlagService(
                currentRequestContextService,
                ruTaskRepository,
                caseFlagRepository,
                caseSumNewRepository,
                writeoffsRepository,
                bdLitigaRecordRepository,
                taskCategoryRepository,
                jdbcTemplate,
                businessDateService);
    }

    @Test
    void saveFlagReturnsTaskListWhenOutsourceLitigaChanged() {
        when(currentRequestContextService.currentUserIdOrSystem()).thenReturn("U1");
        when(ruTaskRepository.findById("TASK-1")).thenReturn(Optional.of(task("TASK-1", "CASE-1")));
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum("CASE-1", "N", "Y")));
        when(caseFlagRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.of(new CaseFlag()));
        when(writeoffsRepository.findFirstByCaseIdAndWriteOffFlag("CASE-1", "Y")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForList(contains("TH_RU_TASK"), any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class)))
                .thenReturn(List.of());

        FlagRequest request = new FlagRequest();
        request.setOutsourceLitigaFlag(true);
        request.setOdLBFlag(false);

        FlagSubmitResponse response = flagService.saveFlag("TASK-1", request);

        assertEquals("taskList", response.refreshScope());
        verify(caseSumNewRepository).save(any(CaseSumNew.class));
        verify(caseFlagRepository).save(any(CaseFlag.class));
    }

    @Test
    void saveFlagReturnsDetailWhenOutsourceLitigaUnchanged() {
        when(currentRequestContextService.currentUserIdOrSystem()).thenReturn("U1");
        when(ruTaskRepository.findById("TASK-2")).thenReturn(Optional.of(task("TASK-2", "CASE-2")));
        when(caseSumNewRepository.findById("CASE-2")).thenReturn(Optional.of(caseSum("CASE-2", "N", "Y")));
        when(caseFlagRepository.findFirstByCaseId("CASE-2")).thenReturn(Optional.of(new CaseFlag()));
        when(writeoffsRepository.findFirstByCaseIdAndWriteOffFlag("CASE-2", "Y")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForList(contains("TH_RU_TASK"), any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class)))
                .thenReturn(List.of());

        FlagRequest request = new FlagRequest();
        request.setOutsourceLitigaFlag(false);
        request.setOdLBFlag(false);

        FlagSubmitResponse response = flagService.saveFlag("TASK-2", request);
        assertEquals("detail", response.refreshScope());
    }

    @Test
    void saveFlagWritesLitigaRecordAndMiddleTableWhenOdLBBecomesW() {
        when(currentRequestContextService.currentUserIdOrSystem()).thenReturn("U1");
        when(ruTaskRepository.findById("TASK-3")).thenReturn(Optional.of(task("TASK-3", "CASE-3")));
        when(caseSumNewRepository.findById("CASE-3")).thenReturn(Optional.of(caseSum("CASE-3", "N", "N")));
        when(caseFlagRepository.findFirstByCaseId("CASE-3")).thenReturn(Optional.empty());
        when(writeoffsRepository.findFirstByCaseIdAndWriteOffFlag("CASE-3", "Y")).thenReturn(Optional.empty());
        when(businessDateService.businessDate(anyString())).thenReturn(LocalDate.of(2026, 8, 1));
        when(jdbcTemplate.queryForObject(
                        contains("SEQ_MIDDLELITEGATION.NEXTVAL"),
                        any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class),
                        org.mockito.ArgumentMatchers.eq(Long.class)))
                .thenReturn(100L);
        when(jdbcTemplate.queryForList(
                        contains("pm_litiga_detail"),
                        any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class)))
                .thenReturn(List.of(Map.of()));
        when(jdbcTemplate.queryForList(
                        contains("TH_RU_TASK"),
                        any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class)))
                .thenReturn(List.of());

        FlagRequest request = new FlagRequest();
        request.setOutsourceLitigaFlag(false);
        request.setOdLBFlag(true);

        flagService.saveFlag("TASK-3", request);

        verify(bdLitigaRecordRepository).save(any());
        verify(jdbcTemplate).update(
                contains("insert into BD_MIDDLELITEGATION"),
                any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class));
        verify(jdbcTemplate, never()).update(
                contains("delete from BD_MIDDLELITEGATION"),
                any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class));
    }

    private RuTask task(String taskId, String caseId) {
        RuTask task = new RuTask();
        task.setTaskId(taskId);
        task.setCaseId(caseId);
        return task;
    }

    private CaseSumNew caseSum(String caseId, String outsourceLitigaFlag, String odLBFlag) {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId(caseId);
        caseSum.setOutsourceLitigaFlag(outsourceLitigaFlag);
        caseSum.setOdLBFlag(odLBFlag);
        caseSum.setContractNo("CN-1");
        caseSum.setContractId(1001L);
        caseSum.setResidueTotalAmt(new BigDecimal("123.45"));
        caseSum.setRegionCde("4401");
        return caseSum;
    }
}
