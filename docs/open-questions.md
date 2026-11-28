# Open questions

Unresolved questions, especially fiscal ones. Seeded from CLAUDE.md sections 7.2 and 12 on 2026-11-28. When one is answered, write the answer and its source under it and note any resulting decision in `docs/decisions.md`. `TODO(fiscal-spec)` comments in code point here.

## Fiscal spec gaps (CLAUDE.md 7.2)

- **Receipt content:** coupon fields and layout, numbering rules, how `NUIKF` (seen on certified receipts) is built.
- **Security:** signing method, certificates and keys.
- **QR code:** payload format and verification URL.
- **Transmission:** protocol, endpoints, auth and responses.
- **Corrections:** corrective document, refund and storno rules.
- **Where issuing happens:** we issue centrally on one hub per venue (CLAUDE.md section 6.2); confirm it is allowed and how the hub is registered. Also whether uncertified POS software may drive a venue's certified **hardware fiscal printer**, and when the hardware transition period ends.
- **Wording:** required text on pro-forma, non-fiscal and order tickets.
- **Offline deadlines:** exact deadlines under 01/2026.

## Business, product and regulation (CLAUDE.md 12)

1. Partner SEF or own SEF first? Which certified vendors offer an API, SDK or white-label?
2. Everything in CLAUDE.md section 7.2, especially: is **central issuing on one hub per venue** allowed, and how is that hub registered (and at what fee)? Where do we get the **EFS Implementation Specifications**?
3. Which VAT rate applies to café/restaurant food and drinks? (Ask an accountant.)
4. Do waiters in our pilot venues carry their own cash and settle at shift end? How do they hand over today?
5. What do venues already run? The counter PC (Windows version, age, screen size, touch), the receipt and station printers (models, LAN/USB/Bluetooth), the fiscal printer (model, connection) and the current POS software. Can we reuse them? Which models should we buy for the HW milestone so they match what pilots use?
6. Which card terminals do venues use? Integration or "card" as a recorded method only?
7. Dealer partnership terms: revenue share, who does first-line support, who installs?
8. Pricing per tier within ~€25–60/month, plus setup and hardware bundle prices.
9. Company setup: a Kosovo company with a local partner, given Olt studies in Hungary on a student permit (check permit rules first).
10. Owner alerts: is web push enough, or do owners need alerts on Viber/WhatsApp (and do those offer a usable business API at our price point)?
11. Monitoring individual waiters (per-waiter sales, voids, cash held): anything in Kosovo labour or data-protection law we must tell staff or respect?
12. Hardware fiscal printer path: may our (uncertified) software drive a venue's certified fiscal printer under AI 01/2026, when does the hardware transition end, and can we get the command protocol for the common models (Datecs FP-700 and others)?
13. Discounts on the subtotal: ATK's examples spread a percentage discount over the VAT rates in proportion (Annex B p. 59, Annex F p. 81) but show a value discount as a separate amount per rate (Annex B p. 59). Which rule applies to each, how is the leftover cent assigned, and must it be spread per line or only per rate?
14. Insights (A8): do owners know their item costs well enough to enter a cost per item, or do margin-based suggestions have to wait for stock and recipes (A5)?
15. Insights (A8): how much history and volume does a venue need before a suggestion is trustworthy? Pick the minimum sample (weeks and units per item) with pilot data.
16. Insights (A8): may we show per-waiter comparisons (upselling, average spend per table), or does that fall under question 11?
