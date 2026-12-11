# Banking API examples

Use the gateway at `http://localhost:8080`. Sign in and send the response's
`accessToken` as `Authorization: Bearer <token>`. Replace sample IDs with the
IDs returned by your running application.

| Method and path | Request or behavior |
|---|---|
| POST /api/auth/register | `{"username":"alice-demo","password":"fictional-demo-phrase-42"}` |
| POST /api/auth/login | The credentials used at registration. Returns `accessToken`, `tokenType`, and `expiresIn`. |
| PUT /api/customers/me | `{"fullName":"Alice Example","email":"alice@example.test","phone":"+910000000000"}` |
| POST /api/accounts | `{"kind":"SAVINGS","currency":"INR"}`. Returns a new account ID. |
| GET /api/accounts | The caller's accounts |
| POST /api/transactions/accounts/{id}/deposit | Operator only. Set `Idempotency-Key` and send `{"amount":1000.00}`. |
| POST /api/transactions/accounts/{id}/withdraw | Set `Idempotency-Key` and send `{"amount":50.00}`. |
| GET /api/transactions/accounts/{id}/balance | Example result `{"accountId":"<id>","currency":"INR","available":950.00}` |
| POST /api/transfers | Set `Idempotency-Key` and send `{"source":"<id>","destination":"<id>","amount":125.00,"description":"Test transfer"}`. |
| GET /api/transfers/{id} | Returns the workflow status and posting ID if finalized |
| POST /api/payments | Set `Idempotency-Key` and send `{"source":"<id>","amount":25.00,"description":"Simulated bill payment"}`. |
| POST /api/loans | `{"principal":5000,"currency":"INR","termMonths":12}` |
| PATCH /api/loans/{id}/status | Operator only. `{"status":"APPROVED"}` or `REJECTED`. |
| POST /api/cards | `{"accountId":"<id>","kind":"VIRTUAL"}` |
| PATCH /api/cards/{id}/status | `{"status":"FROZEN"}` or `ACTIVE`. |
| POST /api/beneficiaries | `{"nickname":"Bob","targetAccountId":"<id>"}` |
| GET /api/notifications | The caller's Kafka-fed notification entries |
| GET /api/statements?accountId={id} | Up to 100 recent visible ledger entries |
| GET /api/platform/routes | Operator-only route inventory |

Example transfer response:

```json
{
  "id": "d7befa0e-8306-4036-9439-b22aa89cb754",
  "status": "POSTED",
  "posting": "f3187509-0b6a-4a54-be98-28c0f9d24897",
  "source": "3918866d-f027-4a8f-b62a-dbb50ac74d59",
  "destination": "3c59cfa2-38c0-4bc5-aa36-4e3564ff4470",
  "amount": 125.00,
  "description": "Test transfer",
  "createdAt": "2026-12-11T10:00:00Z"
}
```

Typical errors include 400 for invalid data, 401 for a missing or invalid token,
403 for insufficient privileges, 409 for a conflicting idempotency key, 422
for insufficient funds, and 503 for temporary downstream failure.
