# Write-up: Competitive-Landscape Brief Agent

## Goal and approach

The agent takes a company name or goal, plans the work, researches live public web data and saves a sourced brief.
It is a Java 21 command-line application using Spring AI, with `gpt-4o-mini` through OpenRouter. The planner and the
step loop are written in plain Java, so the control flow is easy to follow.

## Design decisions

- **Plan first, then execute.** The plan is a typed record, validated in Java and printed before any tool runs. An
  invalid plan goes back to the model with the reason.
- **The model chooses; Java enforces.** The model picks queries, pages and tool calls. Java enforces retry counts and
  limits per goal and per step. Some model requests are kept back so that research cannot use up the report step.
- **Do not trust "success".** In one run the model reported the report step as successful without saving a file. Java
  now checks that a file exists, and that a research step has a successful research call. Otherwise it retries and
  says why.
- **A calculator that can refuse.** Early runs compared revenue with payment volume, and entered billion for trillion.
  The tool now takes two labelled figures, converts scale words itself and rejects mismatched measures, units or periods.
- **Facts about the run come from records.** Date, model, tool calls, failures and calculations are added by Java, not
  recalled by the model. If the model saves no report, an incomplete one is written and labelled as such.
- **Tool errors are data.** Tools return typed errors, so the model can try another query or page. Pages are checked
  against local and private addresses, and only the report step can write files.

## Failure recovery

An optional, clearly labelled **simulated** search timeout fails the first search and its automatic retry. Java waits
and retries; then the model receives the error and decides what to try next. Real failures, such as pages returning
403, are handled by the same error results.

## What testing showed

Unit tests use a mocked model and a fake search server, so they check the Java behaviour, not the quality of the
model's research. Runs with the real model exposed problems the unit tests could not: one step using the whole page
budget, retries that repeated a failure without calling a tool, spam-like pages in search results, and unsupported
claims of success. The limits, retry message and checks above came from those runs. Prompt rules alone were often not
followed.

## Limitations

- Facts are not checked against their sources automatically. Sources are often third-party summaries.
- The calculator checks labels, not truth: the model can still copy a number wrongly or label it wrongly.
- A step's "success" is still mostly the model's judgement; the Java checks cover only evidence of tool use and saving.
- Competitor selection varies between runs.
- The address check does not cover every private IPv6 range or a DNS answer that changes after the check.
- Only text and HTML are read, pages are shortened, and failed steps are not re-planned.

## With more time

1. Verify each figure in the report against the page text it came from, with its stated period.
2. Rank sources, preferring company filings and official pricing pages, and filter spam.
3. Re-plan the remaining steps when one fails.
4. Let the user approve or change the plan.
5. Build an evaluation set that scores coverage, sourcing and unsupported claims across runs.
