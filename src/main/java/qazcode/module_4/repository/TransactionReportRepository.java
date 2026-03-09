package qazcode.module_4.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import qazcode.module4.dto.TransactionFilter;
import qazcode.module4.dto.TransactionReportItem;
import qazcode.module4.entity.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class TransactionReportRepository {

    @PersistenceContext
    private EntityManager em;

    public Page<TransactionReportItem> find(TransactionFilter filter, Pageable pageable) {
        CriteriaBuilder cb = em.getCriteriaBuilder();

        CriteriaQuery<Transaction> cq = cb.createQuery(Transaction.class);
        Root<Transaction> tx = cq.from(Transaction.class);

        Join<Transaction, Merchant> merchant = tx.join("merchant");
        Join<Transaction, Agent> agent = tx.join("agent");
        Join<Transaction, Product> product = tx.join("product");
        Join<Transaction, User> buyer = tx.join("buyer");
        Join<Transaction, Fee> fee = tx.join("fee", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        // Базовые фильтры
        if (filter.success != null)
            predicates.add(cb.equal(tx.get("success"), filter.success));

        if (filter.merchantCode != null)
            predicates.add(cb.equal(merchant.get("code"), filter.merchantCode));

        if (filter.agentCode != null)
            predicates.add(cb.equal(agent.get("code"), filter.agentCode));

        if (filter.productCode != null)
            predicates.add(cb.equal(product.get("code"), filter.productCode));

        if (filter.buyerEmail != null)
            predicates.add(cb.equal(buyer.get("email"), filter.buyerEmail));
        if (filter.buyerExternalId != null)
            predicates.add(cb.equal(buyer.get("externalId"), filter.buyerExternalId));

        if (filter.status != null && !filter.status.isEmpty())
            predicates.add(tx.get("status").in(filter.status));
        if (filter.resultCode != null && !filter.resultCode.isEmpty())
            predicates.add(tx.get("resultCode").in(filter.resultCode));

        if (filter.minAmount != null)
            predicates.add(cb.ge(tx.get("amount"), filter.minAmount));
        if (filter.maxAmount != null)
            predicates.add(cb.le(tx.get("amount"), filter.maxAmount));

        if (filter.currency != null)
            predicates.add(cb.equal(tx.get("currency"), filter.currency));

        if (filter.from != null)
            predicates.add(cb.greaterThanOrEqualTo(tx.get("createdAt"), filter.from));
        if (filter.to != null)
            predicates.add(cb.lessThanOrEqualTo(tx.get("createdAt"), filter.to));

        if (filter.hasFeeRule != null) {
            if (filter.hasFeeRule)
                predicates.add(cb.isNotNull(fee.get("id")));
            else
                predicates.add(cb.isNull(fee.get("id")));
        }

        // Применяем все базовые фильтры
        cq.where(predicates.toArray(new Predicate[0]));

        // Сортировка
        if (pageable.getSort().isSorted()) {
            List<Order> orders = new ArrayList<>();
            pageable.getSort().forEach(o -> {
                if (o.isAscending())
                    orders.add(cb.asc(tx.get(o.getProperty())));
                else
                    orders.add(cb.desc(tx.get(o.getProperty())));
            });
            cq.orderBy(orders);
        } else {
            cq.orderBy(cb.desc(tx.get("createdAt")));
        }

        // Получаем все транзакции (без пагинации пока)
        TypedQuery<Transaction> query = em.createQuery(cq);
        List<Transaction> allTransactions = query.getResultList();

        // Рассчитываем комиссию для каждой транзакции и фильтруем по min/maxCommission
        List<TransactionReportItem> allItems = new ArrayList<>();
        for (Transaction t : allTransactions) {
            TransactionReportItem item = mapWithCommission(t);
            allItems.add(item);
        }

        // Фильтрация по комиссии (если указана)
        List<TransactionReportItem> filteredItems = allItems;
        if (filter.minCommission != null || filter.maxCommission != null) {
            filteredItems = allItems.stream()
                    .filter(item -> {
                        BigDecimal commission = item.commissionAmount;
                        if (commission == null) {
                            commission = BigDecimal.ZERO;
                        }
                        boolean meetsMin = filter.minCommission == null ||
                                commission.compareTo(filter.minCommission) >= 0;
                        boolean meetsMax = filter.maxCommission == null ||
                                commission.compareTo(filter.maxCommission) <= 0;
                        return meetsMin && meetsMax;
                    })
                    .toList();
        }

        // Подсчет общего количества (после фильтрации)
        long total = filteredItems.size();

        // Применяем пагинацию
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredItems.size());
        List<TransactionReportItem> pagedItems = start < filteredItems.size() ?
                filteredItems.subList(start, end) : new ArrayList<>();

        return new PageImpl<>(pagedItems, pageable, total);
    }

    private TransactionReportItem mapWithCommission(Transaction tx) {
        TransactionReportItem dto = new TransactionReportItem();

        // Базовые поля
        dto.txId = tx.getTxId();
        dto.createdAt = tx.getCreatedAt();
        dto.finishedAt = tx.getFinishedAt();
        dto.status = tx.getStatus();
        dto.success = tx.getSuccess();
        dto.resultCode = tx.getResultCode();
        dto.amount = tx.getAmount();
        dto.currency = tx.getCurrency();

        // Product
        if (tx.getProduct() != null) {
            dto.productCode = tx.getProduct().getCode();
            dto.productName = tx.getProduct().getName();
            dto.productCategory = tx.getProduct().getCategory();
        }

        // Merchant
        if (tx.getMerchant() != null) {
            dto.merchantCode = tx.getMerchant().getCode();
            dto.merchantName = tx.getMerchant().getName();
            dto.merchantMcc = tx.getMerchant().getMcc();
            dto.merchantCountry = tx.getMerchant().getCountry();
        }

        // Buyer
        if (tx.getBuyer() != null) {
            dto.buyerExternalId = tx.getBuyer().getExternalId();
            dto.buyerEmail = tx.getBuyer().getEmail();
            dto.buyerFullName = tx.getBuyer().getFullName();
        }

        // Agent
        if (tx.getAgent() != null) {
            dto.agentCode = tx.getAgent().getCode();
            dto.agentName = tx.getAgent().getName();
            dto.agentType = tx.getAgent().getType();
        }

        // Fee и расчет комиссии
        Fee fee = tx.getFee();
        if (fee != null) {
            dto.feeCalcType = fee.getCalcType();
            dto.feeRuleCurrency = fee.getCurrency();
            dto.feeRate = fee.getRate();
            dto.feeFixedAmount = fee.getFixedAmount();
            dto.feeMinAmount = fee.getMinAmount();
            dto.feeMaxAmount = fee.getMaxAmount();

            dto.commissionAmount = calculateCommission(tx.getAmount(), fee);
            dto.commissionRuleStatus = "APPLIED";
        } else {
            dto.commissionAmount = BigDecimal.ZERO;
            dto.commissionRuleStatus = "NO_FEE_RULE";
        }

        return dto;
    }

    private BigDecimal calculateCommission(BigDecimal amount, Fee fee) {
        if (fee == null) return BigDecimal.ZERO;

        BigDecimal commission = BigDecimal.ZERO;

        switch (fee.getCalcType()) {
            case "PERCENT":
            case "PERCENT_WITH_CAP":
                if (fee.getRate() != null) {
                    commission = amount.multiply(fee.getRate());
                }
                break;
            case "FIXED":
                if (fee.getFixedAmount() != null) {
                    commission = fee.getFixedAmount();
                }
                break;
        }

        // Apply min/max caps
        if (fee.getMinAmount() != null && commission.compareTo(fee.getMinAmount()) < 0) {
            commission = fee.getMinAmount();
        }
        if (fee.getMaxAmount() != null && commission.compareTo(fee.getMaxAmount()) > 0) {
            commission = fee.getMaxAmount();
        }

        return commission;
    }
}