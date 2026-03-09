package qazcode.module_4.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import qazcode.module_4.dto.TransactionFilter;
import qazcode.module_4.dto.TransactionReportItem;
import qazcode.module_4.service.TransactionReportService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionReportController.class)
@AutoConfigureMockMvc(addFilters = false)
class TransactionReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private TransactionReportService service;

    @Test
    void testReport_ReturnsPageOfTransactionReportItem() throws Exception {
        TransactionReportItem item = new TransactionReportItem();
        item.setId(1L);
        item.setAmount(100.0);
        Page<TransactionReportItem> page = new PageImpl<>(List.of(item));

        when(service.getReport(any(TransactionFilter.class), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/reports/transactions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].amount").value(100.0));

        verify(service, times(1)).getReport(any(TransactionFilter.class), any(Pageable.class));
    }
}