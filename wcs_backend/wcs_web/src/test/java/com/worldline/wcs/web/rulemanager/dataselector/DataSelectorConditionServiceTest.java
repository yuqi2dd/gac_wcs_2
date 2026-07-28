package com.worldline.wcs.web.rulemanager.dataselector;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.dataselector.DataSelectorColumn;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorColumnRepository;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorRow;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorRowRepository;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorTable;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorTableRepository;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplateRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplateRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ConditionColumnInput;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorSaveRequest;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ResultOptionDto;
import com.worldline.wcs.web.rulemanager.dataselector.service.DataSelectorConditionService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DataSelectorConditionServiceTest {

    @Mock private DataSelectorTableRepository tableRepository;
    @Mock private DataSelectorRowRepository rowRepository;
    @Mock private DataSelectorColumnRepository columnRepository;
    @Mock private ContentTemplateRepository contentTemplateRepository;
    @Mock private FormatTemplateRepository formatTemplateRepository;
    @Mock private DataSelectorWhereSqlBuilder whereSqlBuilder;

    private DataSelectorConditionService service;

    @BeforeEach
    void setUp() {
        service =
                new DataSelectorConditionService(
                        tableRepository,
                        rowRepository,
                        columnRepository,
                        contentTemplateRepository,
                        formatTemplateRepository,
                        whereSqlBuilder);
    }

    @Test
    void createPersistsRowAndColumns() {
        DataSelectorTable table = new DataSelectorTable();
        table.setTableId("TAB_001");
        table.setTableName("短信规则");
        table.setTableType("1003");
        when(tableRepository.findById("TAB_001")).thenReturn(Optional.of(table));
        when(whereSqlBuilder.toPredicate(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(
                        inv ->
                                inv.getArgument(0).toString().replaceAll("\\d$", "")
                                        + " "
                                        + inv.getArgument(2)
                                        + " "
                                        + inv.getArgument(3));
        when(whereSqlBuilder.joinAndValidate(any())).thenReturn("RISK_LEVEL = '1' and OVERDUE_DD >= 5");

        service.create(
                "TAB_001",
                new DataSelectorSaveRequest(
                        "TMP00001",
                        "首催短信",
                        List.of(
                                new ConditionColumnInput("RISK_LEVEL", "=", "1"),
                                new ConditionColumnInput("OVERDUE_DD1", ">=", "5"),
                                new ConditionColumnInput("OVERDUE_DD2", "<=", "30"),
                                new ConditionColumnInput("LOW_RISK_FLAG", "", ""))));

        ArgumentCaptor<DataSelectorRow> rowCaptor = ArgumentCaptor.forClass(DataSelectorRow.class);
        verify(rowRepository).save(rowCaptor.capture());
        DataSelectorRow saved = rowCaptor.getValue();
        assertThat(saved.getRowResult()).isEqualTo("TMP00001");
        assertThat(saved.getRowResultName()).isEqualTo("首催短信");
        assertThat(saved.getObType()).isEqualTo("1003");
        assertThat(saved.getWhereSql()).contains("RISK_LEVEL");

        ArgumentCaptor<DataSelectorColumn> colCaptor =
                ArgumentCaptor.forClass(DataSelectorColumn.class);
        verify(columnRepository, org.mockito.Mockito.atLeast(3)).save(colCaptor.capture());
        assertThat(colCaptor.getAllValues())
                .extracting(DataSelectorColumn::getColumnName)
                .containsExactly("RISK_LEVEL", "OVERDUE_DD1", "OVERDUE_DD2");
    }

    @Test
    void createRequiresOverdueDays() {
        DataSelectorTable table = new DataSelectorTable();
        table.setTableId("TAB_001");
        table.setTableType("1003");
        when(tableRepository.findById("TAB_001")).thenReturn(Optional.of(table));

        assertThatThrownBy(
                        () ->
                                service.create(
                                        "TAB_001",
                                        new DataSelectorSaveRequest(
                                                "TMP00001",
                                                "首催短信",
                                                List.of(
                                                        new ConditionColumnInput(
                                                                "RISK_LEVEL", "=", "1")))))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("逾期天数");
    }

    @Test
    void resultOptionsForSms() {
        DataSelectorTable table = new DataSelectorTable();
        table.setTableId("TAB_001");
        table.setTableType("1003");
        when(tableRepository.findById("TAB_001")).thenReturn(Optional.of(table));
        ContentTemplate t = new ContentTemplate();
        t.setContentTemplateId("TMP00001");
        t.setContentTemplateName("首催短信");
        when(contentTemplateRepository.findByContentTypeOrderByContentTemplateIdAsc("1003"))
                .thenReturn(List.of(t));

        List<ResultOptionDto> options = service.resultOptions("TAB_001");
        assertThat(options).containsExactly(new ResultOptionDto("TMP00001", "首催短信"));
    }
}
