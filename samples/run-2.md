# Sample run 2: Stripe and its top 3 competitors (normal run)

A real run with the live model and live web data. Command, followed by the goal typed at the prompt:

```
java -jar target/competitive-landscape-agent-0.0.1-SNAPSHOT.jar
```

(For the transcript, the startup banner was switched off and UTF-8 output switched on. The output is unchanged apart from showing the report once.)

## What to look for

- Real page failures (an HTTP error and unknown hosts) are returned to the model; in steps 3 and 5 a later page request succeeds.
- The calculator rejects pairs with different years or currencies, and the brief says no comparable figures were found.

## Problems noticed in this output

- The limitations section written by the model does not mention the failed pages. The agent trace below it does.
- The facts and figures have **not been checked against the sources**. Results differ from run to run.

## Terminal transcript

````text
Welcome to the Competitive-Landscape Brief Agent.
Enter a company name or goal (type 'exit' to quit)
> 
Creating a plan...
00:11:25 INFO  CommandLineInterpreter - Goal received: Compare Stripe with its top 3 competitors in online payments.
00:11:34 INFO  Planner - Plan accepted: valid=true, 7 steps

==========================================================================================
PLAN (7 steps)
==========================================================================================

Step 1  [webSearch]
  Task    : Research Stripe to understand its core offering, target customers, pricing
            model, scale indicators, and recent news.
  Expected: Core offering, target customers, pricing model, scale indicators (including
            funding, revenue, or users with period and currency), recent news, and source
            URLs for each.

Step 2  [webSearch]
  Task    : Identify the top 3 competitors of Stripe in the online payments market.
  Expected: List of top 3 competitors with reasons for selection and source URLs.

Step 3  [webSearch]
  Task    : Research the first competitor to understand its core offering, target
            customers, pricing model, scale indicators, and recent news.
  Expected: Core offering, target customers, pricing model, scale indicators (including
            funding, revenue, or users with period and currency), recent news, and source
            URLs for each.

Step 4  [webSearch]
  Task    : Research the second competitor to understand its core offering, target
            customers, pricing model, scale indicators, and recent news.
  Expected: Core offering, target customers, pricing model, scale indicators (including
            funding, revenue, or users with period and currency), recent news, and source
            URLs for each.

Step 5  [webSearch]
  Task    : Research the third competitor to understand its core offering, target
            customers, pricing model, scale indicators, and recent news.
  Expected: Core offering, target customers, pricing model, scale indicators (including
            funding, revenue, or users with period and currency), recent news, and source
            URLs for each.

Step 6  [calculator]
  Task    : Compare the scale indicators of Stripe and its competitors using calculator.
  Expected: Valid calculations with inputs or a statement that no comparable figures were
            found.

Step 7  [reportWriter]
  Task    : Compile the findings into a competitive landscape brief and save it.
  Expected: A saved report containing the competitive landscape brief.
==========================================================================================

Executing the plan...
00:11:34 INFO  Executor - STEP 1/7 started [suggested tool: webSearch]: Research Stripe to understand its core offering, target customers, pricing model, scale indicators, and recent news.
00:11:35 INFO  ToolLogger - TOOL webSearch input: Stripe core offering target customers pricing model scale indicators recent news
00:11:37 INFO  WebSearch - Search returned 5 results
00:11:37 INFO  ToolLogger - TOOL webSearch succeeded in 1812 ms: 1. Report: Stripe Business Breakdown & Founding Story | Contrary Research URL: https://research.contrary.com/company/stripe Snippet: Stripe Payments lies at the core of Stripe’s business and features ...
00:11:39 INFO  ToolLogger - TOOL webPageFetch input: https://research.contrary.com/company/stripe
00:11:42 INFO  ToolLogger - TOOL webPageFetch succeeded in 2212 ms: content: Stripe Payments Infrastructure Stripe has evolved from a developer-facing payments API aimed at SMBs into a full-stack financial infrastructure platform powering businesses of all sizes – fro...
00:11:42 INFO  ToolLogger - TOOL webPageFetch input: https://miracuves.com/blog/business-model-of-stripe
00:11:42 INFO  WebPageFetch - Redirected to https://miracuves.com/blog/business-model-of-stripe/
00:11:42 INFO  ToolLogger - TOOL webPageFetch succeeded in 785 ms: content: Human reply in under 2 hrs · Mon-Sat WhatsApp +91 98300 09649 +1 (516) 202-3950 Free feasibility study → Talk to Experts Contact Us Industry Solutions, FinTech App Business Model of Stripe: C...
00:11:42 INFO  ToolLogger - TOOL webPageFetch input: https://blog.kompense.com/stripe-pricing-guide-saas
00:11:43 INFO  WebPageFetch - Redirected to https://blog.kompense.com/stripe-pricing-guide-saas/
00:11:43 INFO  ToolLogger - TOOL webPageFetch succeeded in 839 ms: content: Log in Start Free Trial Pricing Strategy Stripe Pricing Explained: Complete 2026 SaaS Founder Guide Kompense Research Team Sep 14, 2026 16 min read Understanding stripe pricing in 2026 requir...
00:11:47 INFO  Executor - STEP 1 findings: Stripe is a comprehensive payments and financial infrastructure platform that enables businesses to accept payments, manage transactions, and scale globally. Its core offering includes online payment processing, billing automation, fraud prevention, and embedded finance solutions. Stripe charges a standard fee of 2.9% + $0.30 per successful card transaction, with additional charges for subscription management and international transactions. As of 2024, Stripe processed over $1.4 trillion in total payment volume (TPV) and serves millions of businesses, from startups to Fortune 500 companies. Recent news highlights Stripe's expansion into AI-driven financial solutions and its role in supporting global commerce. Sources: [Contrary Research](https://research.contrary.com/company/stripe), [Miracuves](https://miracuves.com/blog/business-model-of-stripe), [Kompense](https://blog.kompense.com/stripe-pricing-guide-saas).
00:11:47 INFO  Executor - STEP 1/7 succeeded
00:11:47 INFO  Executor - STEP 2/7 started [suggested tool: webSearch]: Identify the top 3 competitors of Stripe in the online payments market.
00:11:49 INFO  ToolLogger - TOOL webSearch input: top competitors of Stripe in online payments 2026
00:11:50 INFO  WebSearch - Search returned 5 results
00:11:50 INFO  ToolLogger - TOOL webSearch succeeded in 1671 ms: 1. Stripe Competitors and Alternatives: 10 Rivals by Business (2026) | BankingNewsAI URL: https://bankingnewsai.com/fintech/stripe/competitors Snippet: Stripe". In online and enterprise payments the m...
00:11:53 INFO  ToolLogger - TOOL webPageFetch input: https://bankingnewsai.com/fintech/stripe/competitors
00:11:53 INFO  WebPageFetch - Redirected to https://www.bankingnewsai.com/fintech/stripe/competitors
00:11:54 INFO  ToolLogger - TOOL webPageFetch succeeded in 824 ms: content: bankingnewsai ⌕⌘K Ask NostroAskSubscribe Who are Stripe's competitors? Adyen, PayPal and Checkout.com online, Square, Fiserv and the bank acquirers in stores, and a new contest over agent pay...
00:11:54 INFO  ToolLogger - TOOL webPageFetch input: https://appdossier.com/competitor-analysis/stripe
00:11:54 INFO  WebPageFetch - Redirected to https://appvulture.com/competitor-analysis/stripe
00:11:55 INFO  WebPageFetch - Redirected to https://appvulture.com/competitor-analysis/stripe/
00:11:55 INFO  ToolLogger - TOOL webPageFetch succeeded in 1753 ms: content: Payment Processing Stripe Competitors & Top Alternatives 2026 Stripe is the dominant online payment infrastructure provider, powering transactions for millions of businesses from startups to ...
00:11:55 INFO  ToolLogger - TOOL webPageFetch input: https://whatcompetitors.com/stripe
00:11:56 INFO  WebPageFetch - Redirected to https://whatcompetitors.com/stripe/
00:11:57 INFO  ToolLogger - TOOL webPageFetch succeeded in 1635 ms: content: Skip to content What Competitors Menu Home Competitors Top 8 Stripe Competitors That You Should Consider 0 Comments Stripe, Inc. is an American financial and software services company that ha...
00:12:02 INFO  Executor - STEP 2 findings: The top three competitors of Stripe in the online payments market are: 1. **PayPal (including Braintree)** - A leading online payment platform with a total payment volume of $1.79 trillion in 2025, PayPal offers a wide range of services including branded checkout and unbranded processing. Source: [BankingNewsAI](https://bankingnewsai.com/fintech/stripe/competitors). 2. **Adyen** - Known for its unified enterprise payments approach, Adyen processed €803.8 billion in the first half of 2026 and is recognized for its strong performance with large enterprise clients. Source: [BankingNewsAI](https://bankingnewsai.com/fintech/stripe/competitors). 3. **Checkout.com** - This company is noted as a viable challenger to Stripe, processing over $300 billion in 2025 and focusing on enterprise online acquiring. Source: [BankingNewsAI](https://bankingnewsai.com/fintech/stripe/competitors).
00:12:02 INFO  Executor - STEP 2/7 succeeded
00:12:02 INFO  Executor - STEP 3/7 started [suggested tool: webSearch]: Research the first competitor to understand its core offering, target customers, pricing model, scale indicators, and recent news.
00:12:03 INFO  ToolLogger - TOOL webSearch input: PayPal core offering target customers pricing model scale indicators news 2026
00:12:05 INFO  WebSearch - Search returned 5 results
00:12:05 INFO  ToolLogger - TOOL webSearch succeeded in 1784 ms: 1. Business Model of PayPal: Strategy & Revenue Breakdown 2026 URL: https://miracuves.com/blog/business-model-of-paypal Snippet: Mechanism PayPal charges merchants a fee when customers pay using PayPa...
00:12:07 INFO  ToolLogger - TOOL webPageFetch input: https://miracuves.com/blog/business-model-of-paypal
00:12:08 INFO  WebPageFetch - Redirected to https://miracuves.com/blog/business-model-of-paypal/
00:12:08 INFO  ToolLogger - TOOL webPageFetch succeeded in 658 ms: content: Human reply in under 2 hrs · Mon-Sat WhatsApp +91 98300 09649 +1 (516) 202-3950 Free feasibility study → Talk to Experts Contact Us Industry Solutions, FinTech App Business Model of PayPal: C...
00:12:08 INFO  ToolLogger - TOOL webPageFetch input: https://canvasbusinessmodel.com/blogs/target-market/paypal-target-market
00:12:08 WARN  ToolLogger - TOOL webPageFetch failed in 168 ms: HTTP_ERROR - Page returned HTTP status 403
00:12:08 INFO  ToolLogger - TOOL webPageFetch input: https://koalagains.com/stocks/NASDAQ/PYPL
00:12:09 INFO  ToolLogger - TOOL webPageFetch succeeded in 891 ms: content: Capital Markets & Financial Services Favourite Notes Compare with others This in-depth report dissects PayPal Holdings, Inc. (PYPL) across five critical dimensions — Business & Moat Analysis,...
00:12:15 INFO  Executor - STEP 3 findings: PayPal operates as a digital payments platform connecting consumers and merchants, earning primarily through transaction fees. Its core offerings include PayPal Branded Checkout, Venmo, and Braintree, processing $1.79 trillion in total payment volume (TPV) in 2025. The pricing model typically involves a fee of 2.9% + $0.30 per transaction. PayPal serves a diverse customer base, including value-conscious online shoppers aged 25-55 and millions of merchants across over 200 markets. Recent news highlights PayPal's focus on expanding its ecosystem with products like PayPal Credit and its PYUSD stablecoin. Sources: [Miracuves](https://miracuves.com/blog/business-model-of-paypal), [Koala Gains](https://koalagains.com/stocks/NASDAQ/PYPL).
00:12:15 INFO  Executor - STEP 3/7 succeeded
00:12:15 INFO  Executor - STEP 4/7 started [suggested tool: webSearch]: Research the second competitor to understand its core offering, target customers, pricing model, scale indicators, and recent news.
00:12:16 INFO  ToolLogger - TOOL webSearch input: Adyen online payments core offering target customers pricing model scale indicators news 2026
00:12:18 INFO  WebSearch - Search returned 5 results
00:12:18 INFO  ToolLogger - TOOL webSearch succeeded in 1627 ms: 1. Business Model of Adyen: Revenue, Strategy & Growth 2026 URL: https://miracuves.com/blog/business-model-of-adyen Snippet: ### Primary Revenue Stream 1: Payment Processing Fees (Core Engine) #### Me...
00:12:20 INFO  ToolLogger - TOOL webPageFetch input: https://miracuves.com/blog/business-model-of-adyen
00:12:20 INFO  WebPageFetch - Redirected to https://miracuves.com/blog/business-model-of-adyen/
00:12:21 INFO  ToolLogger - TOOL webPageFetch succeeded in 718 ms: content: Human reply in under 2 hrs · Mon-Sat WhatsApp +91 98300 09649 +1 (516) 202-3950 Free feasibility study → Talk to Experts Contact Us Industry Solutions, FinTech App Business Model of Adyen : C...
00:12:21 INFO  ToolLogger - TOOL webPageFetch input: https://akta.pro/company-profiles/00004v8/adyen
00:12:23 INFO  ToolLogger - TOOL webPageFetch succeeded in 2021 ms: content: Search/ Developer docs↗ Connect to AI agentGet 50 bonus credits API playgroundTry for free, no card Esc Search company profiles Adyen adyen.com uuid 00004v8akta.pro Firmographics ⌃ Firmograph...
00:12:23 INFO  ToolLogger - TOOL webPageFetch input: https://businessmodelcanvastemplate.com/blogs/target-market/adyen-target-market
00:12:24 WARN  ToolLogger - TOOL webPageFetch failed in 470 ms: UNKNOWN_HOST - Unknown host: businessmodelcanvastemplate.com
00:12:28 INFO  Executor - STEP 4 findings: Adyen is a unified global payments platform that helps large enterprises accept, process, and optimize payments across online, in-store, and mobile channels. Its core offering includes payment processing, fraud prevention, and financial products. Adyen primarily serves enterprise clients, including notable companies like Microsoft, Uber, and Spotify. The pricing model typically involves a base fee of €0.13 per transaction plus variable payment-method fees, with credit cards around 3.3% + €0.10. In FY2025, Adyen reported net revenue of €2.36 billion, with a 25% year-over-year growth, and Q1 2026 net revenue was €719.94 million (+16% YoY). Recent news includes Adyen's strategic acquisitions of Talon.One and Orb, marking its first M&A deals. Sources: [Miracuves](https://miracuves.com/blog/business-model-of-adyen), [Akta](https://akta.pro/company-profiles/00004v8/adyen).
00:12:28 INFO  Executor - STEP 4/7 succeeded
00:12:28 INFO  Executor - STEP 5/7 started [suggested tool: webSearch]: Research the third competitor to understand its core offering, target customers, pricing model, scale indicators, and recent news.
00:12:29 INFO  ToolLogger - TOOL webSearch input: Checkout.com online payment platform core offering target customers pricing model scale indicators news 2026
00:12:31 INFO  WebSearch - Search returned 5 results
00:12:31 INFO  ToolLogger - TOOL webSearch succeeded in 2085 ms: 1. Checkout.com in 2026: Is the Unified Payment Platform Still Worth It? – Online Store News URL: https://onlinestorenews.com/checkout-com-in-2026-is-the-unified-payment-platform-still-worth-it Snippe...
00:12:34 INFO  ToolLogger - TOOL webPageFetch input: https://onlinestorenews.com/checkout-com-in-2026-is-the-unified-payment-platform-still-worth-it
00:12:34 WARN  ToolLogger - TOOL webPageFetch failed in 269 ms: UNKNOWN_HOST - Unknown host: onlinestorenews.com
00:12:34 INFO  ToolLogger - TOOL webPageFetch input: https://www.stack18.com/marketplace/software/checkout-com
00:12:35 INFO  ToolLogger - TOOL webPageFetch succeeded in 271 ms: content: Skip to main content Talk to Stack18 Software profile Co Checkout.com An enterprise payment processor with sales-led pricing: flat rates around 2.90% + 20 cents for non-European cards or Inte...
00:12:35 INFO  ToolLogger - TOOL webPageFetch input: https://www.rfp.wiki/vendors/checkout-com
00:12:36 INFO  WebPageFetch - Redirected to https://www.rfp.wiki/payments-fraud/payment-gateways/checkout-com
00:12:38 INFO  ToolLogger - TOOL webPageFetch succeeded in 3641 ms: content: Checking account Checking account Checkout.com Reviews · PSP & Acquiring Profile updated · 9 November 2026 Add to WatchlistCheckout.comAlternatives Download RFP PDF TemplateRFP template for P...
00:12:42 INFO  Executor - STEP 5 findings: Checkout.com is a global payment solutions provider focused on mid-market and enterprise merchants, offering services like card acquiring, local methods, and payment performance optimization. Its pricing model is sales-led, with reported rates around 2.90% + 20 cents for non-European cards and under 1% for European cards, with enterprise Interchange++ markups of 0.10% to 0.40% + 8 cents. The company processed over $300 billion in total payment volume in 2025. Recent news highlights Checkout.com's emphasis on local acquiring and its expansion into embedded finance solutions. Sources: [Stack18](https://www.stack18.com/marketplace/software/checkout-com), [RFP.wiki](https://www.rfp.wiki/vendors/checkout-com).
00:12:42 INFO  Executor - STEP 5/7 succeeded
00:12:42 INFO  Executor - STEP 6/7 started [suggested tool: calculator]: Compare the scale indicators of Stripe and its competitors using calculator.
00:12:46 INFO  ToolLogger - TOOL calculator input: Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024) AND PayPal PAYMENT_VOLUME 1.79 TRILLION USD (2025)
00:12:46 WARN  ToolLogger - TOOL calculator failed in 0 ms: PERIOD_MISMATCH - Figures of different companies must be for the same period: 2024 and 2025.
00:12:46 INFO  ToolLogger - TOOL calculator input: Adyen PAYMENT_VOLUME 803.8 BILLION EUR (2026) AND Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024)
00:12:46 WARN  ToolLogger - TOOL calculator failed in 0 ms: UNIT_MISMATCH - Different units or currencies cannot be compared: EUR and USD. Do not convert them.
00:12:46 INFO  ToolLogger - TOOL calculator input: Checkout.com PAYMENT_VOLUME 300.0 BILLION USD (2025) AND Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024)
00:12:46 WARN  ToolLogger - TOOL calculator failed in 0 ms: PERIOD_MISMATCH - Figures of different companies must be for the same period: 2025 and 2024.
00:12:47 INFO  Executor - STEP 6 findings: No comparable figures were found.
00:12:47 INFO  Executor - STEP 6/7 succeeded
00:12:47 INFO  Executor - STEP 7/7 started [suggested tool: reportWriter]: Compile the findings into a competitive landscape brief and save it.
00:13:01 INFO  ToolLogger - TOOL reportWriter input: Stripe (5247 characters)
00:13:01 INFO  ToolLogger - TOOL reportWriter succeeded in 12 ms: Report saved to: output/stripe-2026-12-02-0013.md
00:13:04 INFO  Executor - STEP 7 findings: The competitive landscape brief for Stripe has been successfully compiled and saved. The report includes an overview of Stripe, its core offerings, and a comparison with its top three competitors: PayPal, Adyen, and Checkout.com. Each competitor's strengths, weaknesses, and pricing models are detailed, along with insights into the market dynamics and opportunities for Stripe.
00:13:04 INFO  Executor - STEP 7/7 succeeded
00:13:04 INFO  CommandLineInterpreter - Goal finished: 7 of 7 steps succeeded

==========================================================================================
RESULTS
==========================================================================================

Step 1  [SUCCESS]

Step 2  [SUCCESS]

Step 3  [SUCCESS]

Step 4  [SUCCESS]

Step 5  [SUCCESS]

Step 6  [SUCCESS]

Step 7  [SUCCESS]
==========================================================================================

[the full report is printed here; it is shown below]
==========================================================================================
Report saved to: output/stripe-2026-12-02-0013.md

> Goodbye.
````

## Final report (as saved)

---

# Competitive Landscape Brief for Stripe

## Goal
Compare Stripe with its top 3 competitors in online payments.

## Executive Summary
Stripe is a leading payments platform that provides comprehensive financial infrastructure for businesses. Its main competitors include PayPal, Adyen, and Checkout.com, each offering unique services and pricing models tailored to different market segments. This brief outlines the core offerings, target customers, pricing models, and scale indicators for each company.

## Target Company Overview
Stripe is a comprehensive payments and financial infrastructure platform that enables businesses to accept payments, manage transactions, and scale globally. Its core offering includes online payment processing, billing automation, fraud prevention, and embedded finance solutions. Stripe charges a standard fee of 2.9% + $0.30 per successful card transaction, with additional charges for subscription management and international transactions. As of 2024, Stripe processed over $1.4 trillion in total payment volume (TPV) and serves millions of businesses, from startups to Fortune 500 companies. Recent news highlights Stripe's expansion into AI-driven financial solutions and its role in supporting global commerce.

## Competitor Table
| Company       | Core Offering                                | Target Customers                       | Pricing Model                          | Scale Indicators                       | Source                                                                                          |
|---------------|----------------------------------------------|---------------------------------------|----------------------------------------|----------------------------------------|--------------------------------------------------------------------------------------------------|
| Stripe        | Online payment processing, billing automation | Businesses of all sizes               | 2.9% + $0.30 per transaction           | $1.4 trillion TPV (2024)                | [Contrary Research](https://research.contrary.com/company/stripe), [Miracuves](https://miracuves.com/blog/business-model-of-stripe), [Kompense](https://blog.kompense.com/stripe-pricing-guide-saas) |
| PayPal        | Digital payments platform                     | Online shoppers and merchants         | 2.9% + $0.30 per transaction           | $1.79 trillion TPV (2025)              | [Miracuves](https://miracuves.com/blog/business-model-of-paypal), [Koala Gains](https://koalagains.com/stocks/NASDAQ/PYPL) |
| Adyen         | Unified global payments platform              | Large enterprises                     | €0.13 + variable fees (3.3% + €0.10)  | €2.36 billion revenue (FY2025)        | [Miracuves](https://miracuves.com/blog/business-model-of-adyen), [Akta](https://akta.pro/company-profiles/00004v8/adyen) |
| Checkout.com  | Global payment solutions provider             | Mid-market and enterprise merchants   | 2.90% + 20 cents (non-European cards)  | $300 billion TPV (2025)                | [Stack18](https://www.stack18.com/marketplace/software/checkout-com), [RFP.wiki](https://www.rfp.wiki/vendors/checkout-com) |

## Strengths and Weaknesses
### Stripe
- **Strengths**: Comprehensive service offerings, strong global presence, and support for various payment methods.
- **Weaknesses**: Higher fees for certain services compared to competitors.

### PayPal
- **Strengths**: Established brand recognition, wide acceptance, and diverse service offerings.
- **Weaknesses**: Transaction fees can be high for merchants.

### Adyen
- **Strengths**: Strong focus on enterprise clients, robust fraud prevention tools, and high revenue growth.
- **Weaknesses**: Pricing can be complex and may not be suitable for smaller businesses.

### Checkout.com
- **Strengths**: Focus on mid-market and enterprise clients, competitive pricing for European cards.
- **Weaknesses**: Less brand recognition compared to Stripe and PayPal.

## Key Differentiators
Stripe differentiates itself through its comprehensive suite of financial tools, including billing automation and fraud prevention, while its competitors focus on specific market segments or services.

## Threats and Opportunities
Stripe faces threats from established competitors like PayPal and emerging players like Checkout.com. However, opportunities exist in expanding its AI-driven solutions and enhancing its global reach.

## Calculated Comparisons
No comparable figures were found.

## Limitations and Assumptions
This brief is based on publicly available information as of December 2026. The competitors were chosen based on their prominence in the online payments market and their relevance to Stripe's offerings.

## Sources
- [Contrary Research](https://research.contrary.com/company/stripe)
- [Miracuves](https://miracuves.com/blog/business-model-of-stripe)
- [Kompense](https://blog.kompense.com/stripe-pricing-guide-saas)
- [BankingNewsAI](https://bankingnewsai.com/fintech/stripe/competitors)
- [Koala Gains](https://koalagains.com/stocks/NASDAQ/PYPL)
- [Akta](https://akta.pro/company-profiles/00004v8/adyen)
- [Stack18](https://www.stack18.com/marketplace/software/checkout-com)
- [RFP.wiki](https://www.rfp.wiki/vendors/checkout-com)

---

## Run details

*Everything from here down was recorded by the application, not written by the model.*

- Goal: Compare Stripe with its top 3 competitors in online payments.
- Run started: 2026-12-02 00:11:25 +05:30
- Model: openai/gpt-4o-mini
- Duration: 98 seconds
- Model requests: 20
- Tool calls: 24
- Step retries: 0

## Agent trace

### Plan and step results

*Result is the model's own judgement of the step.*

| Step | Task | Suggested tool | Tools called | Attempts | Result |
|---|---|---|---|---|---|
| 1 | Research Stripe to understand its core offering, target customers, pricing model, scale indicators, and recent news. | webSearch | webSearch, webPageFetch | 1 | succeeded |
| 2 | Identify the top 3 competitors of Stripe in the online payments market. | webSearch | webSearch, webPageFetch | 1 | succeeded |
| 3 | Research the first competitor to understand its core offering, target customers, pricing model, scale indicators, and recent news. | webSearch | webSearch, webPageFetch | 1 | succeeded |
| 4 | Research the second competitor to understand its core offering, target customers, pricing model, scale indicators, and recent news. | webSearch | webSearch, webPageFetch | 1 | succeeded |
| 5 | Research the third competitor to understand its core offering, target customers, pricing model, scale indicators, and recent news. | webSearch | webSearch, webPageFetch | 1 | succeeded |
| 6 | Compare the scale indicators of Stripe and its competitors using calculator. | calculator | calculator | 1 | succeeded |
| 7 | Compile the findings into a competitive landscape brief and save it. | reportWriter | reportWriter | 1 | succeeded |

### Tool calls

| # | Step | Tool | Input | Outcome | ms |
|---|---|---|---|---|---|
| 1 | 1 | webSearch | `Stripe core offering target customers pricing model scale indicators recent news` | success | 1812 |
| 2 | 1 | webPageFetch | `https://research.contrary.com/company/stripe` | success | 2212 |
| 3 | 1 | webPageFetch | `https://miracuves.com/blog/business-model-of-stripe` | success | 785 |
| 4 | 1 | webPageFetch | `https://blog.kompense.com/stripe-pricing-guide-saas` | success | 839 |
| 5 | 2 | webSearch | `top competitors of Stripe in online payments 2026` | success | 1671 |
| 6 | 2 | webPageFetch | `https://bankingnewsai.com/fintech/stripe/competitors` | success | 824 |
| 7 | 2 | webPageFetch | `https://appdossier.com/competitor-analysis/stripe` | success | 1753 |
| 8 | 2 | webPageFetch | `https://whatcompetitors.com/stripe` | success | 1635 |
| 9 | 3 | webSearch | `PayPal core offering target customers pricing model scale indicators news 2026` | success | 1784 |
| 10 | 3 | webPageFetch | `https://miracuves.com/blog/business-model-of-paypal` | success | 658 |
| 11 | 3 | webPageFetch | `https://canvasbusinessmodel.com/blogs/target-market/paypal-target-market` | HTTP_ERROR | 168 |
| 12 | 3 | webPageFetch | `https://koalagains.com/stocks/NASDAQ/PYPL` | success | 891 |
| 13 | 4 | webSearch | `Adyen online payments core offering target customers pricing model scale indicators news 2026` | success | 1627 |
| 14 | 4 | webPageFetch | `https://miracuves.com/blog/business-model-of-adyen` | success | 718 |
| 15 | 4 | webPageFetch | `https://akta.pro/company-profiles/00004v8/adyen` | success | 2021 |
| 16 | 4 | webPageFetch | `https://businessmodelcanvastemplate.com/blogs/target-market/adyen-target-market` | UNKNOWN_HOST | 470 |
| 17 | 5 | webSearch | `Checkout.com online payment platform core offering target customers pricing model scale indicators news 2026` | success | 2085 |
| 18 | 5 | webPageFetch | `https://onlinestorenews.com/checkout-com-in-2026-is-the-unified-payment-platform-still-worth-it` | UNKNOWN_HOST | 269 |
| 19 | 5 | webPageFetch | `https://www.stack18.com/marketplace/software/checkout-com` | success | 271 |
| 20 | 5 | webPageFetch | `https://www.rfp.wiki/vendors/checkout-com` | success | 3641 |
| 21 | 6 | calculator | `Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024) AND PayPal PAYMENT_VOLUME 1.79 TRILLION USD (2025)` | PERIOD_MISMATCH | 0 |
| 22 | 6 | calculator | `Adyen PAYMENT_VOLUME 803.8 BILLION EUR (2026) AND Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024)` | UNIT_MISMATCH | 0 |
| 23 | 6 | calculator | `Checkout.com PAYMENT_VOLUME 300.0 BILLION USD (2025) AND Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024)` | PERIOD_MISMATCH | 0 |
| 24 | 7 | reportWriter | `Stripe (5247 characters)` | success | 12 |

### Failures and what happened next

- Step 3: webPageFetch returned HTTP_ERROR (1x). A later webPageFetch call in this step succeeded.
- Step 4: webPageFetch returned UNKNOWN_HOST (1x). No later tool call in this step succeeded.
- Step 5: webPageFetch returned UNKNOWN_HOST (1x). A later webPageFetch call in this step succeeded.
- Step 6: calculator returned PERIOD_MISMATCH (2x). No later tool call in this step succeeded.
- Step 6: calculator returned UNIT_MISMATCH (1x). No later tool call in this step succeeded.

Steps that stayed failed: none

### Calculations run by the calculator

*Only the results listed here came from the calculator. Java checks that the labels of the two figures match; it cannot check that the model copied the figures and labels correctly.*

- Rejected (PERIOD_MISMATCH): `Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024) AND PayPal PAYMENT_VOLUME 1.79 TRILLION USD (2025)`
- Rejected (UNIT_MISMATCH): `Adyen PAYMENT_VOLUME 803.8 BILLION EUR (2026) AND Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024)`
- Rejected (PERIOD_MISMATCH): `Checkout.com PAYMENT_VOLUME 300.0 BILLION USD (2025) AND Stripe PAYMENT_VOLUME 1.4 TRILLION USD (2024)`
