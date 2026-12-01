# Competitive-Landscape Brief Agent

A command-line AI agent built with Java 21, Spring Boot and Spring AI. You type a company name or goal. It makes a
plan, researches the company and its competitors on the live web, and saves a Markdown brief with its sources and a
record of what it did.

Author: Aditya Singh

![Architecture](docs/architecture.png)

## What you need

- JDK 21 (`java -version` should show 21)
- Internet access
- An [OpenRouter](https://openrouter.ai) API key. The model is `openai/gpt-4o-mini`
- A [Tavily](https://tavily.com) API key for web search

Maven does not need to be installed. The included Maven wrapper downloads it.

## Setup

1. Clone the repository and open a terminal in its folder.
2. Copy `.env.example` to `.env`.
3. Put your two keys in `.env`:

   ```
   OPENAI_API_KEY=your-openrouter-key
   TAVILY_API_KEY=your-tavily-key
   ```

   `OPENAI_API_KEY` holds the **OpenRouter** key, because the app uses OpenRouter's OpenAI-compatible API. You can set
   both as environment variables instead. `.env` is ignored by Git.

## Build and run

Windows (PowerShell):

```powershell
.\mvnw.cmd clean package
java -jar target/competitive-landscape-agent-0.0.1-SNAPSHOT.jar
```

macOS or Linux:

```bash
./mvnw clean package
java -jar target/competitive-landscape-agent-0.0.1-SNAPSHOT.jar
```

Run it from the project folder, so that `.env` is found. At the `>` prompt, type a goal and press Enter. Type `exit` to
quit. If symbols such as `₹` show as `?` on Windows, run `chcp 65001` and add `-Dstdout.encoding=UTF-8` before `-jar`.

### Example goals

```
Give me a competitive-landscape brief for Razorpay.
Compare Stripe with its top 3 competitors in online payments.
Competitive brief for PhonePe in the Indian UPI market.
```

A run takes a few minutes and uses paid or free-tier API credits.

## Demonstrating failure recovery

This switch makes, for each goal, the first web search **and its automatic retry** time out. The timeouts are
**simulated**: no request is sent for them.

```
java -jar target/competitive-landscape-agent-0.0.1-SNAPSHOT.jar --agent.inject-search-timeout=true
```

What happens:

1. `webSearch` gets a simulated timeout.
2. The application waits 2 seconds and retries once (backoff). That retry is also made to time out.
3. The tool returns a `TIMEOUT` error to the model, asking for a differently worded query.
4. The model decides what to do next. Its later calls are real.

The log and the report's agent trace label the injected failure as `SIMULATED`.
[Sample run 3](samples/run-3-failure.md) shows this.

## Output

| What | Where |
|---|---|
| Report | `output/<name>-<date-time>.md`, also printed in the terminal, ending with `Report saved to: ...` |
| Log | Terminal and `logs/agent.log` (stack traces only in the file) |
| Sample runs | [Razorpay](samples/run-1.md), [Stripe](samples/run-2.md), [PhonePe with induced failure](samples/run-3-failure.md) |

Logs contain your goals, search queries, addresses and short pieces of tool results. Check them before sharing.

## How it works

1. **Planner**: the model returns a JSON plan. Java validates it and sends the error back if it is invalid (3 tries).
2. **Executor**: runs one step at a time. In each step the model chooses tool calls. Each step gets at most 3 attempts;
   a retry is told what failed. A failed step does not stop the run.
3. **Checking claims**: Java rejects "success" if a research step has no successful research call, or if the report
   step did not really save a file.
4. **Reporter**: the model writes the brief. Java adds the date, model, plan, tool calls, failures and calculator
   results from its own records. If no report was saved, Java writes one marked as incomplete.

### Tools

| Tool | Purpose | Safety and error handling |
|---|---|---|
| `webSearch` | Search with Tavily | Timeouts, typed errors, one retry with a pause for timeouts and rate limits |
| `webPageFetch` | Read a public web page | Blocks local and private addresses, checks each redirect, size limits |
| `calculator` | Percentage from two figures | Rejects different measures, units or unsuitable periods; converts scale words in Java |
| `reportWriter` | Save the brief | Offered only to the report step; safe file names; never overwrites |

### Limits for each goal

| Limit | Per goal | Per step (including retries) |
|---|---|---|
| Plan steps | 10 | |
| Searches | 14 | 2 |
| Page fetches | 18 | 3 |
| Model requests | 50 (8 kept for the report) | 10 |

The values are constants in [RunLimit.java](src/main/java/com/adityasingh/agent/limiter/RunLimit.java).

## Tests

```
.\mvnw.cmd test        (macOS/Linux: ./mvnw test)
```

The JUnit tests need no API keys. They use a mocked model and a fake search server on your own computer.

## Project layout

```
src/main/java/com/adityasingh/agent
  cli/        interactive prompt
  service/    Planner, Executor, Reporter, AgentState
  tools/      the four tools, tool logging, failure injection
  limiter/    limits for each goal and step
  trace/      record of what happened in a run
  config/     ChatClient setup and the model-request limit
  dto/        records for plans and results
  enums/      measures and scale words for the calculator
  exception/  custom exceptions
src/main/resources/prompts/   planner and executor prompts
```

## Assumptions and simulated parts

- All research data comes from live public web searches and pages. There is no dataset or mock data in the app.
- The only simulated behaviour is the optional search timeout above. It is off by default.
- The tests use a mocked model and a fake local search server.
- Only text, HTML and XML pages are read. PDFs are not.

## Known limitations

See the [write-up](docs/WRITEUP.md). In short: **check the facts in a report against its sources before relying on
them.** The model can misread a page, choose weak sources, or label a figure wrongly.
