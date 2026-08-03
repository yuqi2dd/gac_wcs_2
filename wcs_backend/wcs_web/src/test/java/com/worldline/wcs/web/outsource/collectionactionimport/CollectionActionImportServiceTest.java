package com.worldline.wcs.web.outsource.collectionactionimport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCode;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCodeRepository;
import com.worldline.wcs.base.jpa.collectioncode.CustCollection;
import com.worldline.wcs.base.jpa.collectioncode.CustCollectionRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.outsource.collectionactionimport.dto.CollectionActionImportResultDto;
import com.worldline.wcs.web.outsource.collectionactionimport.service.CollectionActionImportService;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

/**
 * 外部催收行动导入服务单元测试。
 */
@ExtendWith(MockitoExtension.class)
class CollectionActionImportServiceTest {

    @Mock
    private CollectionCodeRepository collectionCodeRepository;

    @Mock
    private ContractSumRepository contractSumRepository;

    @Mock
    private CustCollectionRepository custCollectionRepository;

    @Mock
    private EnumLoader enumLoader;

    private CollectionActionImportService service;

    @BeforeEach
    void setUp() {
        service = new CollectionActionImportService(
                collectionCodeRepository,
                contractSumRepository,
                custCollectionRepository,
                enumLoader);
    }

    @Test
    void importRejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "a.xls", "application/vnd.ms-excel", new byte[0]);

        assertThatThrownBy(() -> service.importCollection(file))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("请选择文件");
    }

    @Test
    void importRejectsInvalidExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "a.txt", "text/plain", "x".getBytes());

        assertThatThrownBy(() -> service.importCollection(file))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("文件格式不符合");
    }

    @Test
    void importSavesValidRow() throws Exception {
        byte[] excel = buildWorkbook(
                "C001",
                "PTP",
                "行动备注",
                "100.50",
                "2024-01-02",
                "2024-01-01",
                "借款人",
                "手机",
                "2024-01-03",
                "agent01",
                "备注内容");

        CollectionCode code = new CollectionCode();
        code.setCollectionCodeId("CODE01");
        code.setCollectionCodeName("PTP");
        code.setCollectionCodeComment("承诺还款");

        ContractSum contractSum = new ContractSum();
        contractSum.setCaseId("CASE01");
        contractSum.setContractNo("C001");

        EnumLoader.EnumData personData = mock(EnumLoader.EnumData.class);
        when(personData.getData()).thenReturn(List.of(new EnumLoader.EnumEntry("UN", "借款人")));
        EnumLoader.EnumData typeData = mock(EnumLoader.EnumData.class);
        when(typeData.getData()).thenReturn(List.of(new EnumLoader.EnumEntry("00003", "手机")));
        when(enumLoader.loadByName("DefaultContactPerson")).thenReturn(personData);
        when(enumLoader.loadByName("DefaultContactType")).thenReturn(typeData);
        when(collectionCodeRepository.findAll()).thenReturn(List.of(code));
        when(contractSumRepository.findFirstByContractNo("C001")).thenReturn(Optional.of(contractSum));
        when(custCollectionRepository.nextId()).thenReturn("90001");

        MockMultipartFile file = new MockMultipartFile(
                "file", "import.xls", "application/vnd.ms-excel", excel);

        CollectionActionImportResultDto result = service.importCollection(file);

        assertThat(result.success()).isTrue();
        assertThat(result.message()).isEqualTo("导入成功！");

        ArgumentCaptor<CustCollection> captor = ArgumentCaptor.forClass(CustCollection.class);
        verify(custCollectionRepository).save(captor.capture());
        CustCollection saved = captor.getValue();
        assertThat(saved.getCollectionId()).isEqualTo("90001");
        assertThat(saved.getCaseId()).isEqualTo("CASE01");
        assertThat(saved.getContractNo()).isEqualTo("C001");
        assertThat(saved.getCollectionCodeId()).isEqualTo("CODE01");
        assertThat(saved.getCollectionUser()).isEqualTo("agent01");
        assertThat(saved.getCollectionComment()).isEqualTo("备注内容");
        assertThat(saved.getContactPerson()).isEqualTo("UN");
        assertThat(saved.getContactType()).isEqualTo("00003");
        assertThat(saved.getCommitAmount()).isEqualByComparingTo(new BigDecimal("100.50"));
        assertThat(saved.getIsfinished()).isEqualTo("Y");
        assertThat(saved.getCreateDatetime()).isInstanceOf(Date.class);
    }

    @Test
    void importReportsFailedContractWhenCodeMissing() throws Exception {
        byte[] excel = buildWorkbook(
                "C002",
                "UNKNOWN",
                null,
                null,
                null,
                "2024-01-01",
                null,
                null,
                null,
                "agent01",
                null);

        EnumLoader.EnumData emptyData = mock(EnumLoader.EnumData.class);
        when(emptyData.getData()).thenReturn(List.of());
        when(enumLoader.loadByName("DefaultContactPerson")).thenReturn(emptyData);
        when(enumLoader.loadByName("DefaultContactType")).thenReturn(emptyData);
        when(collectionCodeRepository.findAll()).thenReturn(List.of());
        when(contractSumRepository.findFirstByContractNo("C002")).thenReturn(Optional.empty());

        MockMultipartFile file = new MockMultipartFile(
                "file", "import.xls", "application/vnd.ms-excel", excel);

        CollectionActionImportResultDto result = service.importCollection(file);

        assertThat(result.success()).isFalse();
        assertThat(result.message()).contains("C002");
        verify(custCollectionRepository, never()).save(any());
    }

    private byte[] buildWorkbook(
            String contractNo,
            String code,
            String actionComment,
            String amount,
            String promiseDt,
            String actDt,
            String connectUser,
            String connectType,
            String notifyDt,
            String opUser,
            String comment) throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet();
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("合同号");
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue(contractNo);
            row.createCell(1).setCellValue(code);
            if (actionComment != null) {
                row.createCell(2).setCellValue(actionComment);
            }
            if (amount != null) {
                row.createCell(3).setCellValue(Double.parseDouble(amount));
            }
            if (promiseDt != null) {
                row.createCell(4).setCellValue(promiseDt);
            }
            if (actDt != null) {
                row.createCell(5).setCellValue(actDt);
            }
            if (connectUser != null) {
                row.createCell(6).setCellValue(connectUser);
            }
            if (connectType != null) {
                row.createCell(7).setCellValue(connectType);
            }
            if (notifyDt != null) {
                row.createCell(8).setCellValue(notifyDt);
            }
            if (opUser != null) {
                row.createCell(9).setCellValue(opUser);
            }
            if (comment != null) {
                row.createCell(10).setCellValue(comment);
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }
}
