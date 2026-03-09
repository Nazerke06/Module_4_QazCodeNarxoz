package qazcode.module_4.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import qazcode.module4.dto.TransactionFilter;
import qazcode.module4.dto.TransactionReportItem;
import qazcode.module4.repository.TransactionReportRepository;

@Service
@RequiredArgsConstructor
public class TransactionReportService {

    private final TransactionReportRepository repo;

    public Page<TransactionReportItem> getReport(
            TransactionFilter filter,
            Pageable pageable
    ){
        return repo.find(filter,pageable);
    }
}