# Olivia Video & Commerce Upgrade

Use for Olivia Galery Kediri video, Shopee Video, affiliate promo, digital-product promo, Kerajaan Pecah Belah, Horor Jawa Modern, and podcast upgrades. This skill integrates audited patterns only; it does not install or run third-party code by itself.

## Non-negotiable Olivia rules

- Real catalog photo, product name, price, stock and promo only. Never invent price, discount, sales, testimonial or commission.
- Minimum order outside Shopee: 100 pcs. Shopee: 12 pcs. Never mix them.
- Subtitles at the bottom only, readable on a phone, clear of face and product.
- Socials in video: icon + nickname only, no burned-in links, no Muse account email.
- Kerajaan Pecah Belah: Facebook Reels + YouTube Shorts only. Character is the locked Gaya 2 rainy-night "nomor 2 misteri" design; mouth very small and natural at its original position, still without narration; never a dark open oval / wide-smile alternation and never a mouth patch anywhere else. Zoom-check a face crop from every face shot.
- Horor Jawa Modern: YouTube + Facebook Muhammad Wahid Nurkhusnaini only, no souvenir promo, no Kediri/Wates naming, use "suatu daerah di Jawa Timur", original non-gore stories.
- Digital-product promo: Facebook + YouTube Shorts only. TikTok and Instagram are always skipped unless Olivia explicitly asks.
- Promo diskon mulai 25RB min. 100 pcs berlaku kelipatan and podcast samples: do not post until Olivia approves the changed/final version.
- Secrets only via secure card/server secret, never chat or frontend. No paid plan, top-up, credits or GUI purchase without Olivia approval. Midtrans is Olivia's alone.

## Upgrade pipeline (adopted pattern)

1. **Brief lock** — one star product/story, audience, platform, duration, hook in first 3 seconds, exact price/min-order source.
2. **Shot recipe** — 2–4 second shots, one clear motion per shot, product/character anchor frame first; promo shots: hook → product hero → detail/texture → use/context → price/min-order → CTA.
3. **Motion** — small continuous natural movement (blink, hair sway, parallax layers, gentle push-in). Never let AI motion warp product shape, colour, logo, face, eyes or mouth.
4. **Voice/subtitle** — script is source of truth for numbers/prices; word-timed bottom subtitles max 2 lines; check start/middle/end drift; silence trimming must keep first word and intentional Horor pauses.
5. **Audio** — denoise lightly, loudness-normalise, original/licensed music only, never bury voice.
6. **QA gate** — run `short-video-delivery-qa` checker on the exact upload file, inspect one frame per shot plus face crops, watch motion at phone size.
7. **A/B before adoption** — same material, old vs new 5–10 seconds, rubric below; integrate only if ≥80, beats old version, and Olivia likes it. Otherwise fix once or roll back.

## Rubric 100

Hook 3s 15 · character/product consistency, face/eyes natural 20 · mouth small/original position or no face artefact 20 · small continuous natural motion 15 · bottom subtitle phone-readable 10 · clean audio/original music 10 · real product/price/min-order/promo 5 · cover readable, icon+nickname 5. Fix below 80; do not upload failures.

## Candidate registry (audit status 2026-12-16)

Patterns may be used now; code installation still needs file-level audit, checksum, dependency and asset-licence check, then A/B.

| Candidate | Use | Status |
|---|---|---|
| Rhubarb Lip Sync | small mouth cues, still in silence | pattern adopted; binary not installed |
| WhisperX + Auto-Editor | word subtitles, tight hook | pattern adopted; token/model not installed |
| Vincentwei1021/video-shotcraft | editable product-promo shot recipes | pattern adopted; Remotion/asset licence check before code |
| iart-ai/motion-skills | motion/e-commerce technique library | selected techniques only, no mass install |
| tutorialunfaed3/Shopee-Affiliate-Reels-skill | Shopee caption/loop QA pattern | pattern only; new repo + third-party service, no reliance |
| doorlessai/stickman-video-director | faceless script→shorts structure | structure only; asset/API costs unverified |
| fahniazz/claude-shorts-skills | local shorts/caption pattern | reserve; 3D style must not replace locked character |
| OpenMontage / Remotion | full system / programmatic foundation | held: AGPL complexity / special licence |
| falconafk31/affiliate-video-maker | affiliate video app | held: licence file + API cost unverified |

## Rejection rules for GitHub candidates

Reject or hold: no clear licence; scraping, bypass, cloaking, multi-account, engagement manipulation; face/voice cloning without rights; watermark removal/downloader abuse; auto-posting without human approval; income promises; archived/empty repos; paid API/GUI presented as free; assets/music/SFX without per-file licence; anything that changes real product/price or mixes Shopee 12 pcs with outside-Shopee 100 pcs.

## Affiliate pattern

Official links only, clear disclosure, AI label when platform requires, human approval before posting, no cloaking, no invented discount/commission, price checked at source on posting day. Promo Hari Ini refresh stays official-source only.

## Rollback

Snapshot before change: 386 skills, name-list SHA-256 `d97fa34ff7c108a1b3f6b7fb082f96d3aef141e3a58a310a6169015537250d49`. This skill is additive; deleting this folder restores the prior state. Never delete old skills without Olivia approval.
