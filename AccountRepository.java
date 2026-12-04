package com.bank.account.repository;

import com.bank.account.model.Account;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    // JPQL query that uses the idx_holder_name index
    @Query("SELECT a FROM Account a WHERE LOWER(a.holderName) LIKE LOWER(CONCAT(:name, '%')) ORDER BY a.balance DESC")
    List<Account> searchByHolder(@Param("name") String name);

    @Query("SELECT a FROM Account a WHERE a.balance >= :min")
    List<Account> findRichAccounts(@Param("min") BigDecimal min);

    // Calls the PostgreSQL stored function defined in schema.sql
    @Query(value = "SELECT * FROM account_summary()", nativeQuery = true)
    List<AccountSummary> getSummary();
}
