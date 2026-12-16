package com.smartbanking.fraud.repository;

import com.smartbanking.fraud.entity.BankTransaction;
import com.smartbanking.fraud.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    Optional<BankTransaction> findByTransactionCode(String transactionCode);

    List<BankTransaction> findAllByOrderByTransactionTimestampDesc();

    List<BankTransaction> findTop10ByStatusOrderByTransactionTimestampDesc(TransactionStatus status);

    long countByStatus(TransactionStatus status);

    long countByBlockchainVerifiedTrue();

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM BankTransaction t")
    BigDecimal sumTotalAmount();
}
