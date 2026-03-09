package qazcode.module_4.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import qazcode.module4.dto.TransactionFilter;
import qazcode.module4.dto.TransactionReportItem;
import qazcode.module4.repository.TransactionReportRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionReportServiceTest {

    @Mock
    private TransactionReportRepository repo;

    @InjectMocks
    private TransactionReportService service;

    @Test
    void testGetReport_ReturnsPage() {
        // Подготовка данных
        TransactionReportItem item = new TransactionReportItem();
        item.setTxId("TX123");
        item.setAmount(new BigDecimal("100.0"));
        Page<TransactionReportItem> page = new PageImpl<>(List.of(item));

        TransactionFilter filter = new TransactionFilter();
        Pageable pageable = Pageable.unpaged();

        // Мок репозитория
        when(repo.find(filter, pageable)).thenReturn(page);

        Page<TransactionReportItem> result = service.getReport(filter, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("TX123", result.getContent().get(0).getTxId());
        assertEquals(new BigDecimal("100.0"), result.getContent().get(0).getAmount());

        verify(repo, times(1)).find(filter, pageable);
    }
}