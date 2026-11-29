# DiPlay E01 dual-channel diagnostic upload

This service receives a report from the car head unit and sends it to both:
- a **private** GitHub diagnostics repository;
- the configured diagnostics mailbox.

The Android APK must contain only the Supabase project URL and its public/anon client key. Never put a GitHub token, Resend API key, service-role key, or SMTP password in the APK or in `local.properties`.

## Provisioning

1. The private diagnostics repository has been created: `yisy60763-cn/DiPlay-E01-Diagnostics` (default branch: `main`). Keep it private. It is currently empty.
2. Create a fine-grained GitHub token restricted to that repository, with **Contents: Read and write** only. Store it as a Supabase Edge Function secret named `GITHUB_TOKEN`.
3. Verify a sender domain with Resend. Store the API key as `RESEND_API_KEY` and a verified sender address as `DIAGNOSTICS_FROM`.
4. Set these Supabase Edge Function secrets:
   - `GITHUB_OWNER` — `yisy60763-cn`
   - `GITHUB_REPO` — `DiPlay-E01-Diagnostics`
   - `GITHUB_BRANCH` — optional, defaults to `main`
   - `DIAGNOSTICS_TO` — the driver's chosen recipient address
   - `GITHUB_TOKEN`, `RESEND_API_KEY`, `DIAGNOSTICS_FROM`
5. Deploy `supabase/functions/diagnostic-upload/index.ts` as the function `diagnostic-upload`.
6. Keep Supabase JWT verification enabled. The Android client must call the function with the project's public API key and a valid Supabase anon JWT in the Authorization header. Do not disable gateway verification just to make a publishable key work.
7. Configure provider-side rate limits and monitor function invocations. The function caps report size at 5 MiB and never accepts a destination address or repository name from the client.

## Data handling

- Reports are sent only after the driver explicitly taps upload.
- The destination email is configured on the server, not supplied by the APK.
- GitHub reports are stored only in the private diagnostics repository.
- The function returns separate GitHub and email statuses. A partial result is not reported as full success.
- Do not include call audio, microphone recordings, contacts, message contents, passwords, or access tokens in diagnostic reports.

## Current integration status

This directory contains the server-side receiver. It is not live until the private repository, provider secrets, and Supabase function deployment are configured. The Android app must be wired to this endpoint in a follow-up change after the project's Supabase client-key type is confirmed.
