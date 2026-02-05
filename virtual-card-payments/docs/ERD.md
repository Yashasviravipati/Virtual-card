# ERD (Simplified)

Tables:
- users(id, email, password_hash, role, kyc_status, created_at)
- virtual_cards(id, user_id, card_token, last4, expiry_month, expiry_year, status, limit_daily, limit_monthly, merchant_lock, created_at)
- merchants(id, name, mcc, risk_score)
- transactions(id, user_id, card_id, merchant_id, type, amount, currency, status, decline_reason, correlation_id, created_at)
- audit_logs(id, actor_user_id, action, entity_type, entity_id, request_id, metadata_json, created_at)

Indexes:
- users(email) UNIQUE
- transactions(user_id, created_at)
- transactions(card_id, created_at)
- virtual_cards(user_id, status)
