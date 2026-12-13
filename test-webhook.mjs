
import crypto from "node:crypto";

const secret = "my-test-secret";

const payload = JSON.stringify({
    event_id: "manual-test-event-001",
    run_id: "manual-test-run-001",
    type: "call.queued",
    occurred_at: "2026-12-12T10:00:00Z",
    call_id: "manual-test-call-001",
    data: {
        from: "+919876543210",
        queue: "Support"
    }
});

// Generate HMAC-SHA256 signature.
const signature = crypto
    .createHmac("sha256", secret)
    .update(payload)
    .digest("hex");

const response = await fetch(
    "http://localhost:8080/webhooks/calls",
    {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-Signature": `sha256=${signature}`
        },
        body: payload
    }
);

console.log("HTTP Status:", response.status);
console.log("Response:", await response.text());
