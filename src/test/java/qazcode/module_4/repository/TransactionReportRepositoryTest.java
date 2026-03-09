package qazcode.module_4.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import qazcode.module4.dto.TransactionFilter;
import qazcode.module4.dto.TransactionReportItem;
import qazcode.module4.entity.*;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class TransactionReportRepositoryTest {

    @Autowired
    private TransactionReportRepository repo;

    @Autowired
    private EntityManager em;

    @Test
    void testFind_WithCommissionAndFilters() {
        // Создаём сущности
        Merchant merchant = new Merchant();
        merchant.setCode("M001");
        merchant.setName("Merchant1");
        em.persist(merchant);

        Agent agent = new Agent();
        agent.setCode("A001");
        agent.setName("Agent1");
        em.persist(agent);

        Product product = new Product();
        product.setCode("P001");
        product.setName("Product1");
        product.setCategory("Cat1");
        em.persist(product);

        User buyer = new User();
        buyer.setEmail("test@example.com");
        buyer.setExternalId("EXT123");
        em.persist(buyer);

        Fee fee = new Fee();
        fee.setCalcType("PERCENT");
        fee.setRate(new BigDecimal("0.1"));
        em.persist(fee);

        Transaction tx = new Transaction();
        tx.setTxId("TX123");
        tx.setMerchant(merchant);
        tx.setAgent(agent);
        tx.setProduct(product);
        tx.setBuyer(buyer);
        tx.setAmount(new BigDecimal("1000"));
        tx.setCurrency("USD");
        tx.setSuccess(true);
        tx.setFee(fee);
        tx.setCreatedAt(Instant.now());
        em.persist(tx);

        em.flush();

        TransactionFilter filter = new TransactionFilter();
        filter.success = true;
        filter.merchantCode = "M001";
        filter.minAmount = new BigDecimal("500");

        Page<TransactionReportItem> result = repo.find(filter, PageRequest.of(0, 10));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        TransactionReportItem item = result.getContent().get(0);
        assertEquals("TX123", item.txId);
        assertEquals(new BigDecimal("100.0"), item.commissionAmount); // 10% от 1000
        assertEquals("APPLIED", item.commissionRuleStatus);
    }
}