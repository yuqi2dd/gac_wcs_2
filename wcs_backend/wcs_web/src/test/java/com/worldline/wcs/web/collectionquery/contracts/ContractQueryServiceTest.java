package com.worldline.wcs.web.collectionquery.contracts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryRequest;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryResponse;
import com.worldline.wcs.web.collectionquery.contracts.service.ContractQueryService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ContractQueryServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private SystemBusinessDateService businessDateService;

    @InjectMocks
    private ContractQueryService contractQueryService;

    @Test
    void queryMapsInOperatorAndAbsFlagFilter() {
        ContractQueryRequest request = new ContractQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setProposalNbr("P001,P002");
        request.setProposalNbrOperator("in");
        request.setAbsFlag("N");

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "CONTRACTID", "1",
                        "CONTRACTNO", "CN001",
                        "BUSINESSPARTNERNAME", "张三",
                        "REQUESTSTATUSDESC", "正常",
                        "FINANCIALPRODUCTNAME", "Retail",
                        "OUTSOURCEFLAG", "N",
                        "ABSFLAG", "N",
                        "WRITEOFFFLAG", "N")));

        ContractQueryResponse response = contractQueryService.query(request);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MapSqlParameterSource> paramsCaptor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(sqlCaptor.capture(), paramsCaptor.capture(), eq(Long.class));
        assertThat(sqlCaptor.getValue()).contains("upper(contract.ABS_PROJECT) <> 'ABS'");
        assertThat(paramsCaptor.getValue().getValue("proposalNbr")).asList().containsExactly("P001", "P002");
        assertThat(response.list()).hasSize(1);
        assertThat(response.list().get(0).contractNo()).isEqualTo("CN001");
    }

    @Test
    void exportUsesConfiguredHeaderOrder() {
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "CONTRACTID", "1",
                        "CONTRACTNO", "CN001",
                        "BUSINESSPARTNERNAME", "张三",
                        "REQUESTSTATUSDESC", "正常",
                        "FINANCIALPRODUCTNAME", "Retail",
                        "OUTSOURCEFLAG", "Y",
                        "ABSFLAG", "N",
                        "WRITEOFFFLAG", "N")));

        String csv = new String(contractQueryService.export(new ContractQueryRequest()), StandardCharsets.UTF_8);

        assertThat(csv).startsWith("合同号,当事人,合同状态,金融产品名称,外包标识,ABS标识,核销标识");
        assertThat(csv).contains("CN001,张三,正常,Retail,Y,N,N");
    }

    @Test
    void detailThrowsWhenContractDoesNotExist() {
        when(businessDateService.businessDate()).thenReturn(LocalDate.of(2026, 7, 13));
        when(jdbcTemplate.queryForList(contains("from CONTRACT"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        assertThatThrownBy(() -> contractQueryService.detail(1L))
                .isInstanceOf(WcsException.class)
                .hasMessage("合同不存在");
    }
}
