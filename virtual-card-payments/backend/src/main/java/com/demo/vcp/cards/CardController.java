package com.demo.vcp.cards;

import com.demo.vcp.cards.dto.CardResponse;
import com.demo.vcp.cards.dto.CreateCardRequest;
import com.demo.vcp.cards.dto.UpdateCardStatusRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
public class CardController {

  private final CardService cardService;

  public CardController(CardService cardService) {
    this.cardService = cardService;
  }

  @GetMapping
  public List<CardResponse> list(@RequestAttribute("userId") Long userId) {
    return cardService.listForUser(userId);
  }

  @PostMapping
  public CardResponse create(@RequestAttribute("userId") Long userId, @Valid @RequestBody CreateCardRequest req) {
    return cardService.create(userId, req);
  }

  @PatchMapping("/{id}/status")
  public CardResponse updateStatus(@RequestAttribute("userId") Long userId, @PathVariable Long id,
                                   @Valid @RequestBody UpdateCardStatusRequest req) {
    return cardService.updateStatus(userId, id, req.status());
  }
}
