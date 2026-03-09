package qazcode.module_4.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name="transactions")
@Getter
@Setter
public class Transaction {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "CHAR(36)")
    private UUID id;

    @Column(name="tx_id", unique=true, nullable=false)
    private String txId;

    @Column(name="created_at", nullable=false)
    private Instant createdAt;

    @Column(name="finished_at")
    private Instant finishedAt;

    @Column(name="result_code")
    private String resultCode;

    @ManyToOne
    @JoinColumn(name="buyer_user_id", nullable=false)
    private User buyer;

    @ManyToOne
    @JoinColumn(name="merchant_id", nullable=false)
    private Merchant merchant;

    @ManyToOne
    @JoinColumn(name="agent_id", nullable=false)
    private Agent agent;

    @ManyToOne
    @JoinColumn(name="product_id", nullable=false)
    private Product product;

    @Column(nullable=false)
    private BigDecimal amount;

    @Column(nullable=false)
    private String currency;

    @Column(nullable=false)
    private String status;

    @Column(nullable=false)
    private Boolean success;

    @ManyToOne
    @JoinColumn(name="fee_id") // связь через LEFT JOIN
    private Fee fee;
}