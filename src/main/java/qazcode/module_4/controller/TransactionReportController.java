package qazcode.module_4.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import qazcode.module4.dto.TransactionFilter;
import qazcode.module4.dto.TransactionReportItem;
import qazcode.module4.service.TransactionReportService;


@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class TransactionReportController {

    private final TransactionReportService service;

    @GetMapping("/transactions")
    public Page<TransactionReportItem> report(TransactionFilter filter, Pageable pageable){
        return service.getReport(filter, pageable);
    }
}