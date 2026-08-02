package com.worldline.wcs.web.casemanager.straw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyer;
import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyerRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.straw.dto.StrawOptionsResponse;
import com.worldline.wcs.web.casemanager.straw.dto.StrawRequest;
import com.worldline.wcs.web.casemanager.straw.dto.StrawSubmitResponse;
import com.worldline.wcs.web.casemanager.straw.service.StrawService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.context.CurrentRequestContextSnapshot;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StrawServiceTest {

    @Mock
    private CurrentRequestContextService currentRequestContextService;
    @Mock
    private RuTaskRepository ruTaskRepository;
    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private StrawBuyerRepository strawBuyerRepository;

    private StrawService strawService;

    @BeforeEach
    void setUp() {
        strawService = new StrawService(
                currentRequestContextService,
                ruTaskRepository,
                caseSumNewRepository,
                strawBuyerRepository);
        when(currentRequestContextService.current()).thenReturn(new CurrentRequestContextSnapshot("U1", "P1"));
    }

    @Test
    void strawOptionsDefaultsToFWhenNoRecord() {
        when(ruTaskRepository.findById("TASK-1")).thenReturn(Optional.of(task("TASK-1", "CASE-1")));
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum("CASE-1")));
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());

        StrawOptionsResponse response = strawService.strawOptions("TASK-1");

        assertEquals("F", response.hasStrawbuyer());
        assertEquals("CASE-1", response.caseId());
    }

    @Test
    void saveStrawClearsDetailsWhenFlagIsF() {
        CaseSumNew caseSum = caseSum("CASE-2");
        StrawBuyer straw = new StrawBuyer();
        straw.setStrawbuyerId("SB-1");
        straw.setCaseId("CASE-2");
        straw.setHasStrawbuyer("T");
        straw.setStrawbuyerName("旧值");
        when(ruTaskRepository.findById("TASK-2")).thenReturn(Optional.of(task("TASK-2", "CASE-2")));
        when(caseSumNewRepository.findById("CASE-2")).thenReturn(Optional.of(caseSum));
        when(strawBuyerRepository.findFirstByCaseId("CASE-2")).thenReturn(Optional.of(straw));

        StrawRequest request = new StrawRequest();
        request.setHasStrawbuyer("F");
        request.setStrawbuyerName("应被清空");

        StrawSubmitResponse response = strawService.saveStraw("TASK-2", request);

        ArgumentCaptor<StrawBuyer> strawCaptor = ArgumentCaptor.forClass(StrawBuyer.class);
        verify(strawBuyerRepository).save(strawCaptor.capture());
        verify(caseSumNewRepository).save(caseSum);

        assertEquals("detail", response.refreshScope());
        assertEquals("F", caseSum.getStrawbuyerFlag());
        assertEquals("F", strawCaptor.getValue().getHasStrawbuyer());
        assertNull(strawCaptor.getValue().getStrawbuyerName());
        assertNull(strawCaptor.getValue().getStrawbuyerIdNumber());
    }

    @Test
    void saveStrawRejectsInvalidFlag() {
        when(ruTaskRepository.findById("TASK-3")).thenReturn(Optional.of(task("TASK-3", "CASE-3")));
        when(caseSumNewRepository.findById("CASE-3")).thenReturn(Optional.of(caseSum("CASE-3")));
        when(strawBuyerRepository.findFirstByCaseId("CASE-3")).thenReturn(Optional.empty());

        StrawRequest request = new StrawRequest();
        request.setHasStrawbuyer("Y");

        WcsException ex = assertThrows(WcsException.class, () -> strawService.saveStraw("TASK-3", request));
        assertEquals("STRAW_BAD_REQUEST", ex.getCode());
    }

    @Test
    void saveStrawRejectsFullWidthIdNumber() {
        when(ruTaskRepository.findById("TASK-4")).thenReturn(Optional.of(task("TASK-4", "CASE-4")));
        when(caseSumNewRepository.findById("CASE-4")).thenReturn(Optional.of(caseSum("CASE-4")));
        when(strawBuyerRepository.findFirstByCaseId("CASE-4")).thenReturn(Optional.empty());

        StrawRequest request = new StrawRequest();
        request.setHasStrawbuyer("T");
        request.setStrawbuyerIdNumber("１２３");

        WcsException ex = assertThrows(WcsException.class, () -> strawService.saveStraw("TASK-4", request));
        assertEquals("STRAW_VALIDATION", ex.getCode());
    }

    private RuTask task(String taskId, String caseId) {
        RuTask task = new RuTask();
        task.setTaskId(taskId);
        task.setCaseId(caseId);
        return task;
    }

    private CaseSumNew caseSum(String caseId) {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId(caseId);
        caseSum.setContractNo("CN-1");
        return caseSum;
    }
}
