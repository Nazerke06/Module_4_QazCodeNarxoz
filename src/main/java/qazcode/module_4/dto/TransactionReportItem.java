package qazcode.module_4.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class TransactionReportItem {

    public String txId;
    public Instant createdAt;
    public Instant finishedAt;
    public String status;
    public Boolean success;
    public String resultCode;

    public BigDecimal amount;
    public String currency;

    public String productCode;
    public String productName;
    public String productCategory;

    public String merchantCode;
    public String merchantName;
    public String merchantMcc;
    public String merchantCountry;

    public String buyerExternalId;
    public String buyerEmail;
    public String buyerFullName;

    public String agentCode;
    public String agentName;
    public String agentType;

    public String feeCalcType;
    public String feeRuleCurrency;
    public BigDecimal feeRate;
    public BigDecimal feeFixedAmount;
    public BigDecimal feeMinAmount;
    public BigDecimal feeMaxAmount;

    public BigDecimal commissionAmount;
    public String commissionRuleStatus;
}