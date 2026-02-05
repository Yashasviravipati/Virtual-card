# Architecture Notes

## Components
- **Spring Boot API**: Authentication, Card lifecycle, Payment simulation (auth/capture/refund), Admin endpoints
- **MySQL**: users, virtual_cards, merchants, transactions, audit_logs
- **React UI**: customer pages (login, cards, make payment, transactions)
- **Angular UI**: admin console (users, cards, transactions)

## Security
- Spring Security + JWT
- BCrypt password hashing
- Role-based access: ROLE_USER, ROLE_ADMIN
- Validation via DTOs + @Valid
- No real card PAN/CVV stored

## Observability
- Correlation ID filter (MDC)
- Structured logs (key=value style)
- Audit logs for key actions

