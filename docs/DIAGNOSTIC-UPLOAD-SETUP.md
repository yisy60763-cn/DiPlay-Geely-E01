# DiPlay E01 dual-channel diagnostic upload

The driver can explicitly send one generated report to both:
- the **private** GitHub repository `yisy60763-cn/DiPlay-E01-Diagnostics`;
- the configured diagnostics mailbox.

The Android app contains only public Supabase client credentials. GitHub and Resend credentials remain in Supabase Edge Function secrets.

## Server secrets

The Supabase project already has these custom Edge Function secrets configured:

- `GITHUB_TOKEN` — fine-grained token restricted to the diagnostics repository, Contents: Read and write.
- `GITHUB_OWNER` — `yisy60763-cn`
- `GITHUB_REPO` — `DiPlay-E01-Diagnostics`
- `GITHUB_BRANCH` — `main`
- `RESEND_API_KEY` — Resend API key.
- `DIAGNOSTICS_FROM` — `DiPlay E01 <onboarding@resend.dev>` for Resend test mode.
- `DIAGNOSTICS_TO` — `yisy60763@gmail.com`

Do not place any of these secret values in the APK, source repository, or chat.

## Supabase client credentials

The Android experimental build needs two different values:

- `diplay.supabase.url` — `https://qcurqseyionspzhtdgun.supabase.co`
- `diplay.supabase.key` — the project's current **publishable** key (starts with `sb_publishable_`); this is sent in the `apikey` header.
- `diplay.supabase.anonJwt` — the project's legacy **anon** JWT (three dot-separated sections); this is sent as `Authorization: Bearer ...` because the Supabase Edge gateway's JWT verification remains enabled.

Put these values in the developer's local `local.properties` only. Do not commit that file. The legacy anon JWT is public-client access, not a service-role credential, but it is still not a server secret. Never use the `sb_secret_` key or service-role key in the app.

If the dashboard only shows the new publishable/secret keys, open the legacy API keys view and copy the legacy anon key for `diplay.supabase.anonJwt`. Do not paste it into chat.

## Deploy the Edge Function

Deploy `supabase/functions/diagnostic-upload/index.ts` under the function name `diagnostic-upload` using the Supabase CLI:

```sh
supabase login
supabase link --project-ref qcurqseyionspzhtdgun
supabase functions deploy diagnostic-upload
```

Keep **Verify JWT with legacy secret** enabled (the default gateway verification). Do not disable JWT verification to work around a client-key mismatch. The Android request sends the publishable key in `apikey` and the legacy anon JWT in `Authorization`.

The function accepts one JSON report up to 5 MiB. It writes the report to the configured private GitHub repository and sends the same report as an email attachment. It returns independent status fields for both destinations; HTTP 207 means at least one destination failed.

## Resend test-mode limitation

The `onboarding@resend.dev` sender is for testing. Resend test mode restricts recipients to the email address associated with the Resend account. Confirm that the account email is `yisy60763@gmail.com`; otherwise the email channel may be rejected until the account recipient is verified or a sender domain is verified. A custom domain is not needed for GitHub uploads.

## Android behavior and data handling

- Upload runs only after the driver explicitly presses the report-upload button.
- The app writes a temporary local report copy before sending. It deletes that copy only when both channels succeed; on a partial or total failure, the local file is retained under the app's private `files/diagnostic-reports` directory.
- The server chooses the repository and recipient. The client cannot supply or override either destination.
- The Edge Function has a 5 MiB report cap. Oversized reports remain locally available and are not sent.
- Do not include call audio, microphone recordings, contacts, message contents, passwords, or access tokens in diagnostic reports.

## Security boundary

Supabase gateway JWT verification confirms the request carries this project's public anon client JWT; it does **not** identify the owner of a particular APK. Anyone who extracts the public client credentials could attempt to call the function. Keep the function's JWT verification enabled, keep the GitHub and Resend credentials server-side, monitor invocation usage, and configure available provider-side rate limits. Do not describe the public anon key as a private user authentication mechanism.

## Current integration status

The Android client now targets the Edge Function and reports GitHub/email outcomes separately. The function and client changes still need a successful CI build, deployment to Supabase, and an actual end-to-end test. A successful GitHub Actions build does not prove that the car's network, Resend test recipient, or deployed function works on the vehicle.
