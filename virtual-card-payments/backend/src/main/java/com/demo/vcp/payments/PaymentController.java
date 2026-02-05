package com.demo.vcp.payments;

import com.demo.vcp.model.Transaction;
import com.demo.vcp.payments.dto.AuthorizeRequest;
import com.demo.vcp.payments.dto.PaymentResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

  private final PaymentService paymentService;

  public PaymentController(PaymentService paymentService) {
    this.paymentService = paymentService;
  }

  @PostMapping("/authorize")
  public PaymentResponse authorize(@RequestAttribute("userId") Long userId, @Valid @RequestBody AuthorizeRequest req) {
    return paymentService.authorize(userId, req);
  }

  @PostMapping("/capture/{authId}")
  public PaymentResponse capture(@RequestAttribute("userId") Long userId, @PathVariable Long authId) {
    return paymentService.capture(userId, authId);
  }

  @PostMapping("/refund/{txnId}")
  public PaymentResponse refund(@RequestAttribute("userId") Long userId, @PathVariable Long txnId) {
    return paymentService.refund(userId, txnId);
  }

  @GetMapping("/transactions")
  public Page<Transaction> transactions(@RequestAttribute("userId") Long userId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
    return paymentService.list(userId, page, size);
  }
}
