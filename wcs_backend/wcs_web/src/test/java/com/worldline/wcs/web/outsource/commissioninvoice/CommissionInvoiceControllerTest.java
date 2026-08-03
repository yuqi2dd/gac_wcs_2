package com.worldline.wcs.web.outsource.commissioninvoice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CommissionInvoiceController.class)
@AutoConfigureMockMvc(addFilters = false)
class CommissionInvoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CommissionInvoiceService commissionInvoiceService;

    @Test
    void queryEndpointReturnsOk() throws Exception {
        CommissionInvoiceDto row = new CommissionInvoiceDto(
                "S1",
                "A01",
                "外包公司A",
                100D,
                "2026-07",
                "2026-08-01 12:00:00",
                "u1",
                "A01_0001.pdf",
                true);
        when(commissionInvoiceService.query(isNull(), isNull(), isNull(), eq(1), eq(10)))
                .thenReturn(new CommissionInvoiceQueryResponse(List.of(row), 1, 1, 10, 1, true, true));

        mockMvc.perform(get("/outsource/commission-invoice/query")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].companyId").value("A01"));
    }

    @Test
    void preAddEndpointReturnsAgents() throws Exception {
        when(commissionInvoiceService.preAdd())
                .thenReturn(new CommissionInvoicePreAddResponse(
                        List.of(new CommissionInvoiceOption("A01", "外包公司A"))));

        mockMvc.perform(get("/outsource/commission-invoice/preadd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.agents[0].value").value("A01"));
    }

    @Test
    void addEndpointAcceptsMultipart() throws Exception {
        doNothing().when(commissionInvoiceService).add(eq("A01"), eq(12.5), eq("2026-07"), any());
        MockMultipartFile file = new MockMultipartFile(
                "file", "invoice.pdf", MediaType.APPLICATION_PDF_VALUE, "data".getBytes());

        mockMvc.perform(multipart("/outsource/commission-invoice/add")
                        .file(file)
                        .param("companyId", "A01")
                        .param("settlementAmt", "12.5")
                        .param("settlementMonth", "2026-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(commissionInvoiceService).add(eq("A01"), eq(12.5), eq("2026-07"), any());
    }

    @Test
    void deleteEndpointReturnsOk() throws Exception {
        doNothing().when(commissionInvoiceService).delete("S1");

        mockMvc.perform(delete("/outsource/commission-invoice/S1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
