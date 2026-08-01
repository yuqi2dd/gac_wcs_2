package com.worldline.wcs.web.casemanager.fieldexport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplate;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplateRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.fieldexport.config.FieldExportPathProperties;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportOptionsResponse;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportRequest;
import com.worldline.wcs.web.casemanager.fieldexport.dto.FieldExportSubmitResponse;
import com.worldline.wcs.web.casemanager.fieldexport.service.FieldExportService;
import com.worldline.wcs.web.casemanager.letter.support.WordPlaceholderReplacer;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.context.CurrentRequestContextSnapshot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class FieldExportServiceTest {

    @Mock
    private CurrentRequestContextService currentRequestContextService;
    @Mock
    private RuTaskRepository ruTaskRepository;
    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private FormatTemplateRepository formatTemplateRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private WordPlaceholderReplacer wordPlaceholderReplacer;

    @TempDir
    Path tempDir;

    private FieldExportPathProperties pathProperties;
    private FieldExportService fieldExportService;

    @BeforeEach
    void setUp() {
        pathProperties = new FieldExportPathProperties();
        pathProperties.setOutputPath(tempDir.toString());
        fieldExportService = new FieldExportService(
                currentRequestContextService,
                ruTaskRepository,
                caseSumNewRepository,
                formatTemplateRepository,
                jdbcTemplate,
                pathProperties,
                wordPlaceholderReplacer);
        when(currentRequestContextService.current()).thenReturn(new CurrentRequestContextSnapshot("U1", "P1"));
    }

    @Test
    void fieldExportOptionsReturnsNoTemplateWhenTemplateMissing() {
        when(ruTaskRepository.findById("TASK-1")).thenReturn(Optional.of(task("TASK-1", "CASE-1")));
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum("CASE-1")));
        when(formatTemplateRepository.findById("SUA_0001")).thenReturn(Optional.empty());

        FieldExportOptionsResponse response = fieldExportService.fieldExportOptions("TASK-1");

        assertTrue(response.noTemplate());
        assertTrue(response.templates().isEmpty());
    }

    @Test
    void exportGeneratesDocxAndReturnsRelativePath() throws Exception {
        when(ruTaskRepository.findById("TASK-1")).thenReturn(Optional.of(task("TASK-1", "CASE-1")));
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum("CASE-1")));
        when(formatTemplateRepository.findById("SUA_0001")).thenReturn(Optional.of(template("SUA_0001")));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());
        doAnswer(invocation -> {
                    Path destFile = invocation.getArgument(2);
                    Files.createDirectories(destFile.getParent());
                    Files.write(destFile, "ok".getBytes());
                    return null;
                })
                .when(wordPlaceholderReplacer)
                .replace(any(java.io.InputStream.class), any(java.util.Map.class), any(Path.class));

        FieldExportRequest request = new FieldExportRequest();
        request.setTemplateId("SUA_0001");
        FieldExportSubmitResponse response = fieldExportService.export("TASK-1", request);

        assertTrue(response.fileName().endsWith(".docx"));
        assertTrue(response.relativePath().contains("/SUA_0001/"));
        assertTrue(Files.exists(tempDir.resolve(response.relativePath())));
    }

    @Test
    void downloadRejectsPathTraversal() {
        when(ruTaskRepository.findById("TASK-1")).thenReturn(Optional.of(task("TASK-1", "CASE-1")));

        WcsException ex = assertThrows(
                WcsException.class,
                () -> fieldExportService.download("TASK-1", "../hack.docx"));
        assertEquals("FIELD_EXPORT_PATH_INVALID", ex.getCode());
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
        caseSum.setContractId(1001L);
        caseSum.setContractNo("CN-1");
        caseSum.setVehicleRegNbr("粤A12345");
        caseSum.setBusinessPartnerName("张三");
        return caseSum;
    }

    private FormatTemplate template(String code) {
        FormatTemplate template = new FormatTemplate();
        template.setTemplateCode(code);
        template.setTemplateName("补充协议");
        template.setTemplatePath("CollectionLetter Master_Template.docx");
        return template;
    }
}
