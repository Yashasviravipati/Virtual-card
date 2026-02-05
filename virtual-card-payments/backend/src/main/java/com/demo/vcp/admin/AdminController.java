package com.demo.vcp.admin;

import com.demo.vcp.model.Transaction;
import com.demo.vcp.model.User;
import com.demo.vcp.model.VirtualCard;
import com.demo.vcp.repo.TransactionRepository;
import com.demo.vcp.repo.UserRepository;
import com.demo.vcp.repo.VirtualCardRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

  private final UserRepository userRepo;
  private final VirtualCardRepository cardRepo;
  private final TransactionRepository txRepo;

  public AdminController(UserRepository userRepo, VirtualCardRepository cardRepo, TransactionRepository txRepo) {
    this.userRepo = userRepo;
    this.cardRepo = cardRepo;
    this.txRepo = txRepo;
  }

  @GetMapping("/users")
  public Page<User> users(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    return userRepo.findAll(PageRequest.of(page, Math.min(Math.max(size, 1), 50)));
  }

  @GetMapping("/transactions")
  public Page<Transaction> transactions(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    return txRepo.findAll(PageRequest.of(page, Math.min(Math.max(size, 1), 50)));
  }

  @PatchMapping("/cards/{id}/freeze")
  public VirtualCard freeze(@PathVariable Long id) {
    VirtualCard c = cardRepo.findById(id).orElseThrow();
    c.setStatus("FROZEN");
    return cardRepo.save(c);
  }
}
