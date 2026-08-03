package com.worldline.wcs.web.outsource.commissioninvoice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommission;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionRepository;
import com.worldline.wcs.base.jpa.agentrate.AgentInfo;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class CommissionInvoiceServiceTest {

    @Mock
    private AgentCommissionRepository agentCommissionRepository;

    @Mock
    private AgentInfoRepository agentInfoRepository;

    @Mock
    private EnumLoader enumLoader;

    @Mock
    private CurrentRequestContextService currentRequestContextService;

    @TempDir
    Path tempDir;

    private CommissionInvoiceService service;

    @BeforeEach
    void setUp() {
        service = new CommissionInvoiceService(
                agentCommissionRepository,
                agentInfoRepository,
                enumLoader,
                currentRequestContextService,
                tempDir.toString());
    }

    @Test
    void queryReturnsPagedRowsWithCompanyNameAndDeleteFlag() {
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        AgentCommission row = buildEntity("S1", "A01", "u1");
        when(agentCommissionRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(row)));
        AgentInfo info = new AgentInfo();
        info.setAgentId("A01");
        info.setAgentName("外包公司A");
        when(agentInfoRepository.findAllById(any())).thenReturn(List.of(info));

        CommissionInvoiceQueryResponse response = service.query(null, null, null, 1, 10);

        assertThat(response.total()).isEqualTo(1);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).companyName()).isEqualTo("外包公司A");
        assertThat(response.items().get(0).canDelete()).isTrue();
    }

    @Test
    void preAddMapsAgentListEnum() {
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        EnumLoader.EnumData enumData = mock(EnumLoader.EnumData.class);
        when(enumData.getData()).thenReturn(List.of(new EnumLoader.EnumEntry("A02", "外包公司B")));
        when(enumLoader.loadByName("agentList")).thenReturn(enumData);

        CommissionInvoicePreAddResponse response = service.preAdd();

        assertThat(response.agents()).extracting(CommissionInvoiceOption::value).containsExactly("A02");
        assertThat(response.agents()).extracting(CommissionInvoiceOption::label).containsExactly("外包公司B");
    }

    @Test
    void addSavesEntityAndStoresFile() throws Exception {
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        MockMultipartFile file = new MockMultipartFile(
                "file", "invoice.pdf", "application/pdf", "hello".getBytes());

        service.add("A03", 100.5, "2026-07", file);

        ArgumentCaptor<AgentCommission> captor = ArgumentCaptor.forClass(AgentCommission.class);
        verify(agentCommissionRepository).save(captor.capture());
        AgentCommission saved = captor.getValue();
        assertThat(saved.getCompanyId()).isEqualTo("A03");
        assertThat(saved.getSettlementAmt()).isEqualTo(100.5);
        assertThat(saved.getSettlementMonth()).isEqualTo("2026-07");
        assertThat(saved.getCreateUser()).isEqualTo("u1");
        assertThat(saved.getAtmtName()).startsWith("A03_");
        assertThat(Files.exists(Path.of(saved.getAtmtLocation(), saved.getAtmtName()))).isTrue();
    }

    @Test
    void addRejectsNegativeAmount() {
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        MockMultipartFile file = new MockMultipartFile(
                "file", "invoice.pdf", "application/pdf", "hello".getBytes());

        assertThatThrownBy(() -> service.add("A03", -1D, "2026-07", file))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("大于等于");
    }

    @Test
    void deleteRejectsNonOwner() {
        when(currentRequestContextService.currentUserId()).thenReturn("u2");
        when(agentCommissionRepository.findById("S2")).thenReturn(Optional.of(buildEntity("S2", "A01", "u1")));

        assertThatThrownBy(() -> service.delete("S2"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("仅创建人");
    }

    @Test
    void deleteRemovesOwnerRecordAndFile() throws Exception {
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        AgentCommission entity = buildEntity("S3", "A01", "u1");
        Path dir = tempDir.resolve("agent").resolve("2026").resolve("8").resolve("2");
        Files.createDirectories(dir);
        Path file = dir.resolve("A01_0001.pdf");
        Files.writeString(file, "x");
        entity.setAtmtLocation(dir.toString());
        entity.setAtmtName("A01_0001.pdf");
        when(agentCommissionRepository.findById("S3")).thenReturn(Optional.of(entity));

        service.delete("S3");

        verify(agentCommissionRepository).delete(entity);
        assertThat(Files.exists(file)).isFalse();
    }

    private AgentCommission buildEntity(String seq, String companyId, String createUser) {
        AgentCommission entity = new AgentCommission();
        entity.setSeq(seq);
        entity.setCompanyId(companyId);
        entity.setSettlementAmt(12.34);
        entity.setSettlementMonth("2026-07");
        entity.setCreateDt(new Date());
        entity.setCreateUser(createUser);
        entity.setAtmtName("file.pdf");
        entity.setAtmtLocation(tempDir.toString());
        return entity;
    }
}
