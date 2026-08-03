package com.worldline.wcs.web.outsource.commissionrate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentcommission.CommissionRate;
import com.worldline.wcs.base.jpa.agentcommission.CommissionRateRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class CommissionRateServiceTest {

    @Mock
    private CommissionRateRepository commissionRateRepository;

    @Mock
    private EnumLoader enumLoader;

    @Mock
    private SystemBusinessDateService businessDateService;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private EnumLoader.EnumData agentEnumData;

    @Mock
    private EnumLoader.EnumData placTypeEnumData;

    @InjectMocks
    private CommissionRateService commissionRateService;

    @BeforeEach
    void setUpEnums() {
        lenient().when(enumLoader.loadByName("agentList")).thenReturn(agentEnumData);
        lenient().when(enumLoader.loadByName("outTypeList")).thenReturn(placTypeEnumData);
        lenient()
                .when(agentEnumData.getDataMap())
                .thenReturn(Map.of("A01", "外包公司A"));
        lenient()
                .when(agentEnumData.getData())
                .thenReturn(List.of(new EnumLoader.EnumEntry("A01", "外包公司A")));
        lenient()
                .when(placTypeEnumData.getDataMap())
                .thenReturn(Map.of("A", "外包收全款", "C", "外包收车", "O", "外包收逾期款"));
        lenient()
                .when(placTypeEnumData.getData())
                .thenReturn(List.of(
                        new EnumLoader.EnumEntry("A", "外包收全款"),
                        new EnumLoader.EnumEntry("C", "外包收车"),
                        new EnumLoader.EnumEntry("O", "外包收逾期款")));
    }

    @Test
    void queryReturnsPagedRowsWithLabels() {
        CommissionRate rate = buildRate("id-1", "A01", "C");
        when(commissionRateRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(rate)));

        CommissionRateQueryResponse response = commissionRateService.query("A01", "C", 1, 10);

        assertThat(response.total()).isEqualTo(1);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).agentName()).isEqualTo("外包公司A");
        assertThat(response.items().get(0).placTypeLabel()).isEqualTo("外包收车");
    }

    @Test
    void preAddReturnsAgentsAndPlacTypes() {
        CommissionRatePreAddResponse response = commissionRateService.preAdd();

        assertThat(response.agents()).extracting(CommissionRateOption::value).containsExactly("A01");
        assertThat(response.placTypes()).extracting(CommissionRateOption::value).containsExactly("A", "C", "O");
    }

    @Test
    void addSavesNewEntity() {
        commissionRateService.add(buildSaveRequest(null, "A01", "C", 1, 10, 1, 5, 12.5));

        ArgumentCaptor<CommissionRate> captor = ArgumentCaptor.forClass(CommissionRate.class);
        verify(commissionRateRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isNotBlank();
        assertThat(captor.getValue().getAgentId()).isEqualTo("A01");
        assertThat(captor.getValue().getCommissionRate()).isEqualTo(12.5);
        assertThat(captor.getValue().getInsertDt()).isNotNull();
    }

    @Test
    void addRejectsInvalidDayRange() {
        assertThatThrownBy(() -> commissionRateService.add(buildSaveRequest(null, "A01", "C", 10, 1, 1, 5, 12.5)))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("逾期天数范围无效");
    }

    @Test
    void updateRejectsMissingId() {
        assertThatThrownBy(() -> commissionRateService.update(buildSaveRequest(null, "A01", "C", 1, 10, 1, 5, 12.5)))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("主键不能为空");
    }

    @Test
    void deleteById() {
        when(commissionRateRepository.existsById("id-2")).thenReturn(true);

        commissionRateService.delete(new CommissionRateDeleteRequest("id-2"));

        verify(commissionRateRepository).deleteById("id-2");
    }

    @Test
    void viewReturnsDetail() {
        CommissionRate rate = buildRate("id-3", "A01", "A");
        when(commissionRateRepository.findById("id-3")).thenReturn(Optional.of(rate));

        CommissionRateViewResponse response = commissionRateService.view("id-3");

        assertThat(response.record().agentName()).isEqualTo("外包公司A");
        assertThat(response.record().placTypeLabel()).isEqualTo("外包收全款");
    }

    @Test
    void importTempArchivesAndReplacesAllRows() throws Exception {
        when(businessDateService.businessDateTime(anyString())).thenReturn(LocalDateTime.of(2026, 8, 2, 14, 30, 0));
        byte[] excelBytes = buildValidImportExcel();
        MockMultipartFile file = new MockMultipartFile(
                "file", "CommissionRate.xls", "application/vnd.ms-excel", excelBytes);

        CommissionRateImportResult result = commissionRateService.importTemp(file);

        assertThat(result.success()).isTrue();
        verify(jdbcTemplate).update(anyString(), org.mockito.ArgumentMatchers.eq("20260802143000"));
        verify(commissionRateRepository).deleteAllInBatch();
        verify(commissionRateRepository).saveAll(any());
    }

    @Test
    void importTempRejectsMismatchedAgentName() throws Exception {
        byte[] excelBytes;
        try (HSSFWorkbook workbook = new HSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("服务费计算基数");
            Row header = sheet.createRow(0);
            for (int i = 0; i < 9; i++) {
                header.createCell(i).setCellValue("h" + i);
            }
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue("错误名称");
            row.createCell(1).setCellValue("A01");
            row.createCell(2).setCellValue("外包收车");
            row.createCell(3).setCellValue("C");
            row.createCell(4).setCellValue("1");
            row.createCell(5).setCellValue("10");
            row.createCell(6).setCellValue("1");
            row.createCell(7).setCellValue("5");
            row.createCell(8).setCellValue("12");
            excelBytes = workbookToBytes(workbook);
        }
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "CommissionRate.xls",
                "application/vnd.ms-excel",
                excelBytes);

        CommissionRateImportResult result = commissionRateService.importTemp(file);

        assertThat(result.success()).isFalse();
        assertThat(result.messages().get(0)).contains("外包公司代码和外包公司名称不一致");
    }

    private byte[] buildValidImportExcel() throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("服务费计算基数");
            Row header = sheet.createRow(0);
            for (int i = 0; i < 9; i++) {
                header.createCell(i).setCellValue("h" + i);
            }
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue("外包公司A");
            row.createCell(1).setCellValue("A01");
            row.createCell(2).setCellValue("外包收车");
            row.createCell(3).setCellValue("C");
            row.createCell(4).setCellValue("1");
            row.createCell(5).setCellValue("10");
            row.createCell(6).setCellValue("1");
            row.createCell(7).setCellValue("5");
            row.createCell(8).setCellValue("12.5");
            return workbookToBytes(workbook);
        }
    }

    private byte[] workbookToBytes(HSSFWorkbook workbook) throws Exception {
        try (var output = new java.io.ByteArrayOutputStream()) {
            workbook.write(output);
            return output.toByteArray();
        }
    }

    private CommissionRate buildRate(String id, String agentId, String placType) {
        CommissionRate rate = new CommissionRate();
        rate.setId(id);
        rate.setAgentId(agentId);
        rate.setPlacType(placType);
        rate.setOverdueMin(1);
        rate.setOverdueMax(30);
        rate.setRepossMin(1);
        rate.setRepossMax(10);
        rate.setCommissionRate(8.5);
        return rate;
    }

    private CommissionRateSaveRequest buildSaveRequest(
            String id,
            String agentId,
            String placType,
            Integer overdueMin,
            Integer overdueMax,
            Integer repossMin,
            Integer repossMax,
            Double commissionRate) {
        return new CommissionRateSaveRequest(
                id, agentId, placType, overdueMin, overdueMax, repossMin, repossMax, commissionRate);
    }
}
