# Architecture baseline

## Logical components

1. API entry point / Spring Security boundary (added in the security phase)
2. Transaction Service
3. Kafka event backbone (added in the messaging phase)
4. Fraud Detection Service
5. Alert and Notification workflow (initially part of fraud workflow)
6. AI Investigation Service
7. PostgreSQL + pgvector and S3 document storage (added in persistence/RAG phases)
8. AWS runtime: ECS, ECR, RDS, S3, CloudWatch, IAM and Secrets Manager

## Initial synchronous/asynchronous flow

Client -> Transaction Service -> validate -> persist transaction -> return ACCEPTED.

After reliable event publication is implemented:
Transaction Service outbox -> Kafka `transaction.created` -> Fraud Detection Service -> evaluate rules -> persist alert -> publish `fraud.alert.created` -> notification workflow.

AI investigation:
Investigator -> AI Investigation Service -> authorized transaction/alert lookup + RAG policy retrieval -> LLM generates evidence-grounded explanation.

## Service boundaries

- Transaction Service owns transaction creation, validation, idempotency and transaction records.
- Fraud Detection Service owns rule evaluation, risk score calculation and fraud decision evidence.
- AI Investigation Service owns investigator-facing AI orchestration, retrieval and MCP tool exposure.
- Each service must own its database schema/tables. A shared PostgreSQL server is acceptable for local development, but services should not share tables or directly access another service's schema.

## Important design constraints

- `ACCEPTED` means accepted for processing, not proven safe.
- The deterministic fraud rules calculate risk; the LLM explains evidence and must not invent risk scores.
- Start with read-only MCP tools. Any write tool requires authorization, validation, audit logging and appropriate human approval.
- Use synthetic data only.
