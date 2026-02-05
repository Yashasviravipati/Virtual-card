package com.demo.vcp.payments;

import com.demo.vcp.common.ApiException;
import com.demo.vcp.model.Merchant;
import com.demo.vcp.model.Transaction;
import com.demo.vcp.model.User;
import com.demo.vcp.model.VirtualCard;
import com.demo.vcp.payments.dto.AuthorizeRequest;
import com.demo.vcp.payments.dto.PaymentResponse;
import com.demo.vcp.repo.MerchantRepository;
import com.demo.vcp.repo.TransactionRepository;
import com.demo.vcp.repo.UserRepository;
import com.demo.vcp.repo.VirtualCardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentService {
  private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

  private final UserRepository userRepo;
  private final VirtualCardRepository cardRepo;
  private final MerchantRepository merchantRepo;
  private final TransactionRepository txRepo;

  public PaymentService(UserRepository userRepo, VirtualCardRepository cardRepo,
                        MerchantRepository merchantRepo, TransactionRepository txRepo) {
    this.userRepo = userRepo;
    this.cardRepo = cardRepo;
    this.merchantRepo = merchantRepo;
    this.txRepo = txRepo;
  }

  public PaymentResponse authorize(Long userId, AuthorizeRequest req) {
    User u = userRepo.findById(userId).orElseThrow(() -> new ApiException("NOT_FOUND", "User not found"));
    VirtualCard card = cardRepo.findByCardToken(req.cardToken())
        .orElseThrow(() -> new ApiException("NOT_FOUND", "Card not found"));

    if (!card.getUser().getId().equals(u.getId())) {
      throw new ApiException("FORBIDDEN", "Card does not belong to user");
    }
    if (!"ACTIVE".equals(card.getStatus())) {
      return decline("CARD_NOT_ACTIVE", "Card is not active", req.amount(), req.currency());
    }
    Merchant m = merchantRepo.findById(req.merchantId()).orElseThrow(() -> new ApiException("NOT_FOUND", "Merchant not found"));

    if (card.getMerchantLock() != null && !card.getMerchantLock().isBlank()) {
      if (!m.getName().equalsIgnoreCase(card.getMerchantLock())) {
        return decline("MERCHANT_LOCK", "Merchant not allowed for this card", req.amount(), req.currency());
      }
    }

    // Basic risk demo: deny if merchant risk score high and amount large
    if (m.getRiskScore() >= 5 && req.amount().compareTo(new BigDecimal("200.00")) > 0) {
      return decline("RISK_DECLINE", "Risk rules declined this transaction", req.amount(), req.currency());
    }

    // Basic limits demo: deny if amount > daily limit
    if (req.amount().compareTo(card.getLimitDaily()) > 0) {
      return decline("LIMIT_DAILY", "Amount exceeds daily limit", req.amount(), req.currency());
    }

    Transaction tx = new Transaction();
    tx.setUser(u);
    tx.setCard(card);
    tx.setMerchant(m);
    tx.setType("AUTH");
    tx.setAmount(req.amount());
    tx.setCurrency(req.currency() == null || req.currency().isBlank() ? "USD" : req.currency());
    tx.setStatus("APPROVED");
    tx.setCorrelationId(MDC.get("requestId"));
    txRepo.save(tx);

    log.info("payment_authorized userId={} cardId={} merchantId={} amount={} status={}", userId, card.getId(), m.getId(), tx.getAmount(), tx.getStatus());

    return new PaymentResponse(tx.getId(), tx.getType(), tx.getStatus(), null, tx.getAmount(), tx.getCurrency());
  }

  public PaymentResponse capture(Long userId, Long authTxId) {
    Transaction auth = txRepo.findById(authTxId).orElseThrow(() -> new ApiException("NOT_FOUND", "Auth transaction not found"));
    if (!auth.getUser().getId().equals(userId)) throw new ApiException("FORBIDDEN", "Not your transaction");
    if (!"AUTH".equals(auth.getType()) || !"APPROVED".equals(auth.getStatus())) {
      throw new ApiException("INVALID_CAPTURE", "Only approved AUTH can be captured");
    }

    Transaction cap = new Transaction();
    cap.setUser(auth.getUser());
    cap.setCard(auth.getCard());
    cap.setMerchant(auth.getMerchant());
    cap.setType("CAPTURE");
    cap.setAmount(auth.getAmount());
    cap.setCurrency(auth.getCurrency());
    cap.setStatus("APPROVED");
    cap.setCorrelationId(MDC.get("requestId"));
    txRepo.save(cap);

    log.info("payment_captured userId={} authTxId={} captureTxId={}", userId, authTxId, cap.getId());
    return new PaymentResponse(cap.getId(), cap.getType(), cap.getStatus(), null, cap.getAmount(), cap.getCurrency());
  }

  public PaymentResponse refund(Long userId, Long txnId) {
    Transaction orig = txRepo.findById(txnId).orElseThrow(() -> new ApiException("NOT_FOUND", "Transaction not found"));
    if (!orig.getUser().getId().equals(userId)) throw new ApiException("FORBIDDEN", "Not your transaction");
    if (!"CAPTURE".equals(orig.getType()) || !"APPROVED".equals(orig.getStatus())) {
      throw new ApiException("INVALID_REFUND", "Only approved CAPTURE can be refunded");
    }

    Transaction ref = new Transaction();
    ref.setUser(orig.getUser());
    ref.setCard(orig.getCard());
    ref.setMerchant(orig.getMerchant());
    ref.setType("REFUND");
    ref.setAmount(orig.getAmount());
    ref.setCurrency(orig.getCurrency());
    ref.setStatus("APPROVED");
    ref.setCorrelationId(MDC.get("requestId"));
    txRepo.save(ref);

    log.info("payment_refunded userId={} origTxId={} refundTxId={}", userId, txnId, ref.getId());
    return new PaymentResponse(ref.getId(), ref.getType(), ref.getStatus(), null, ref.getAmount(), ref.getCurrency());
  }

  public Page<Transaction> list(Long userId, int page, int size) {
    User u = userRepo.findById(userId).orElseThrow(() -> new ApiException("NOT_FOUND", "User not found"));
    return txRepo.findByUser(u, PageRequest.of(Math.max(page,0), Math.min(Math.max(size,1), 50)));
  }

  private PaymentResponse decline(String code, String msg, BigDecimal amt, String currency) {
    // For demo, we still create a declined AUTH transaction? Keeping it simple: no write.
    log.info("payment_declined code={} msg={}", code, msg);
    return new PaymentResponse(null, "AUTH", "DECLINED", msg, amt, (currency == null || currency.isBlank()) ? "USD" : currency);
  }
}
