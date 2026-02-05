package com.demo.vcp.cards;

import com.demo.vcp.cards.dto.CardResponse;
import com.demo.vcp.cards.dto.CreateCardRequest;
import com.demo.vcp.common.ApiException;
import com.demo.vcp.model.User;
import com.demo.vcp.model.VirtualCard;
import com.demo.vcp.repo.UserRepository;
import com.demo.vcp.repo.VirtualCardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Year;
import java.util.List;

@Service
public class CardService {
  private static final Logger log = LoggerFactory.getLogger(CardService.class);
  private final VirtualCardRepository cardRepo;
  private final UserRepository userRepo;
  private final SecureRandom rng = new SecureRandom();

  public CardService(VirtualCardRepository cardRepo, UserRepository userRepo) {
    this.cardRepo = cardRepo;
    this.userRepo = userRepo;
  }

  public List<CardResponse> listForUser(Long userId) {
    User u = userRepo.findById(userId).orElseThrow(() -> new ApiException("NOT_FOUND", "User not found"));
    return cardRepo.findByUser(u).stream().map(this::toResp).toList();
  }

  public CardResponse create(Long userId, CreateCardRequest req) {
    User u = userRepo.findById(userId).orElseThrow(() -> new ApiException("NOT_FOUND", "User not found"));

    String token = "tok_" + randomAlphaNum(24);
    String last4 = String.format("%04d", rng.nextInt(10000));
    int expMonth = 12;
    int expYear = Year.now().getValue() + 5;

    VirtualCard c = new VirtualCard();
    c.setUser(u);
    c.setCardToken(token);
    c.setLast4(last4);
    c.setExpiryMonth(expMonth);
    c.setExpiryYear(expYear);
    c.setStatus("ACTIVE");
    c.setLimitDaily(req.limitDaily());
    c.setLimitMonthly(req.limitMonthly());
    c.setMerchantLock(req.merchantLock());

    cardRepo.save(c);
    log.info("card_created userId={} cardId={}", userId, c.getId());
    return toResp(c);
  }

  public CardResponse updateStatus(Long userId, Long cardId, String status) {
    User u = userRepo.findById(userId).orElseThrow(() -> new ApiException("NOT_FOUND", "User not found"));
    VirtualCard c = cardRepo.findByIdAndUser(cardId, u).orElseThrow(() -> new ApiException("NOT_FOUND", "Card not found"));
    if (!status.equals("ACTIVE") && !status.equals("FROZEN") && !status.equals("CLOSED")) {
      throw new ApiException("INVALID_STATUS", "Status must be ACTIVE, FROZEN, or CLOSED");
    }
    c.setStatus(status);
    cardRepo.save(c);
    log.info("card_status_updated userId={} cardId={} status={}", userId, cardId, status);
    return toResp(c);
  }

  private CardResponse toResp(VirtualCard c) {
    return new CardResponse(
        c.getId(), c.getCardToken(), c.getLast4(), c.getExpiryMonth(), c.getExpiryYear(),
        c.getStatus(), c.getLimitDaily(), c.getLimitMonthly(), c.getMerchantLock()
    );
  }

  private String randomAlphaNum(int len) {
    String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    StringBuilder sb = new StringBuilder(len);
    for (int i = 0; i < len; i++) sb.append(chars.charAt(rng.nextInt(chars.length())));
    return sb.toString();
  }
}
