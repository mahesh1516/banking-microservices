"""End-to-end API test against running PostgreSQL, Kafka, and all 12 services."""
from concurrent.futures import ThreadPoolExecutor
from decimal import Decimal
import json
import os
import secrets
import time
from urllib.error import HTTPError
from urllib.request import Request, urlopen

BASE = os.getenv("BANK_API_URL", "http://localhost:8080")
PASSWORD = secrets.token_urlsafe(24)
ADMIN_PASSWORD = os.environ.get("BANK_ADMIN_PASSWORD")


def call(path, method="GET", body=None, token=None, key=None, expect=(200,)):
    data = None if body is None else json.dumps(body).encode()
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    if key:
        headers["Idempotency-Key"] = key
    request = Request(BASE + path, data=data, headers=headers, method=method)
    try:
        response = urlopen(request, timeout=20)
    except HTTPError as error:
        response = error
    with response:
        payload = response.read()
        if response.status not in expect:
            raise AssertionError(f"{method} {path}: expected {expect}, got {response.status}")
        return json.loads(payload) if payload and payload.startswith((b"{", b"[")) else None


def login(username, password):
    return call("/api/auth/login", "POST", {"username": username, "password": password})["accessToken"]


def customer(label):
    suffix = secrets.token_hex(6)
    username = label.lower() + "-" + suffix
    call("/api/auth/register", "POST", {"username": username, "password": PASSWORD}, expect=(201,))
    token = login(username, PASSWORD)
    call("/api/customers/me", "PUT", {
        "fullName": f"{label} Example",
        "email": f"{username}@example.test",
        "phone": "+910000000000"
    }, token)
    account = call("/api/accounts", "POST", {"kind": "SAVINGS", "currency": "INR"}, token, expect=(201,))
    return account["id"], token


def balance(account, token):
    value = call(f"/api/transactions/accounts/{account}/balance", token=token)["available"]
    return Decimal(str(value))


def main():
    if not ADMIN_PASSWORD:
        raise SystemExit("Export BANK_ADMIN_PASSWORD before running this test.")
    assert call("/actuator/health")["status"] == "UP"
    call("/api/accounts", expect=(401,))
    admin = login("bank-admin", ADMIN_PASSWORD)
    assert len(call("/api/platform/routes", token=admin)) == 11
    alice, token = customer("Alice")
    bob, bob_token = customer("Bob")
    call(f"/api/accounts/{bob}", token=token, expect=(403,))
    call(f"/api/transactions/accounts/{alice}/deposit", "POST", {"amount": 1000},
         token, "customer-deposit", (403,))
    call(f"/api/transactions/accounts/{alice}/deposit", "POST", {"amount": 1000},
         admin, "deposit-" + secrets.token_hex(6))
    assert balance(alice, token) == Decimal("1000")
    assert balance(bob, bob_token) == Decimal("0")
    call("/api/beneficiaries", "POST", {"targetAccountId": bob, "nickname": "Bob"}, token, expect=(201,))
    card = call("/api/cards", "POST", {"accountId": alice, "kind": "VIRTUAL"}, token, expect=(201,))
    assert call(f"/api/cards/{card['id']}/status", "PATCH", {"status": "FROZEN"}, token)["status"] == "FROZEN"
    loan = call("/api/loans", "POST", {"principal": 5000, "currency": "INR", "termMonths": 12},
                token, expect=(201,))
    assert call(f"/api/loans/{loan['id']}/status", "PATCH", {"status": "APPROVED"}, admin)["status"] == "APPROVED"

    transfer = {"source": alice, "destination": bob, "amount": 125, "description": "Test transfer"}
    with ThreadPoolExecutor(max_workers=2) as pool:
        futures = [pool.submit(call, "/api/transfers", "POST", transfer, token, "same-transfer") for _ in range(2)]
        first, second = [future.result() for future in futures]
    assert first["posting"] == second["posting"] and first["status"] == "POSTED"
    call("/api/transfers", "POST", {**transfer, "amount": 126}, token, "same-transfer", (409,))
    call("/api/payments", "POST",
         {"source": alice, "amount": 25, "description": "Electricity bill simulation"}, token, "payment-1")
    call(f"/api/transactions/accounts/{alice}/withdraw", "POST", {"amount": 900},
         token, "overdraft-check", (422,))
    assert balance(alice, token) == Decimal("850")
    assert balance(bob, bob_token) == Decimal("125")

    deadline = time.monotonic() + 40
    while time.monotonic() < deadline:
        statements = call(f"/api/statements?accountId={alice}", token=token)
        notifications = call("/api/notifications", token=bob_token)
        recipient = [n for n in notifications if n["postingId"] == first["posting"]]
        if len(statements) == 3 and len(recipient) == 1:
            print("PASS: all 12 services, JWT/RBAC, Feign calls, concurrent transfer idempotency, "
                  "balances, Kafka statements and notifications")
            return
        time.sleep(2)
    raise AssertionError("Expected ledger events did not reach both projections in time")


if __name__ == "__main__":
    main()
