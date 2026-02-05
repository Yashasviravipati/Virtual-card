package com.demo.vcp.repo;

import com.demo.vcp.model.VirtualCard;
import com.demo.vcp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VirtualCardRepository extends JpaRepository<VirtualCard, Long> {
  List<VirtualCard> findByUser(User user);
  Optional<VirtualCard> findByIdAndUser(Long id, User user);
  Optional<VirtualCard> findByCardToken(String cardToken);
}
