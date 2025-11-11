package cory.sakti.common.repository;

import cory.sakti.common.entity.LoggingTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoggingTransactionRepository extends JpaRepository<LoggingTransaction, String> {
}
