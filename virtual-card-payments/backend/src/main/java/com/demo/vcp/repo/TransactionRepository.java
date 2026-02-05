package com.demo.vcp.repo;

import com.demo.vcp.model.Transaction;
import com.demo.vcp.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  Page<Transaction> findByUser(User user, Pageable pageable);
}
