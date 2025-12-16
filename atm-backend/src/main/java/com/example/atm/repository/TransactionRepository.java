package com.example.atm.repository;

import com.example.atm.model.TransactionRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionRecord, Long> {
    @Query("select t from TransactionRecord t where (t.fromAccount.id = :accountId or t.toAccount.id = :accountId) order by t.createdAt desc")
    List<TransactionRecord> findRecentByAccount(@Param("accountId") Long accountId, Pageable pageable);
}
