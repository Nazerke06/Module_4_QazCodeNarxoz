package qazcode.module_4.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class TransactionFilter {

    public Instant from;
    public Instant to;

    public String merchantCode;
    public String agentCode;
    public String productCode;

    public String buyerEmail;
    public String buyerExternalId;

    public Boolean success;
    public List<String> status;
    public List<String> resultCode;

    public BigDecimal minAmount;
    public BigDecimal maxAmount;

    public String currency;
    public BigDecimal minCommission;
    public BigDecimal maxCommission;

    public Boolean hasFeeRule;
}