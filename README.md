# Embabel Java TextTools Sample

This sample shows a small Embabel agent that can analyze text and produce a short summary. It includes both an interactive shell and a simple HTTP API so you can run it even when the shell cannot accept keyboard input.

**Stack**
- Spring Boot 3.3.x
- Embabel Agent 0.2.x (OpenAI starter enabled)
- Java 17+ (project `java.version=17`)

**Capabilities**
- Analyze free‑form text and return structured data: original text, word count, and key phrases.
- Produce a concise 2–4 sentence summary of the analyzed text.

**Key Classes**
- `src/main/java/com/example/embabeldemo/EmbabelTextToolsApplication.java`: Boot app with Embabel enabled (`@EnableAgentShell`, `@EnableAgents(loggingTheme = "STAR_WARS")`).
- `src/main/java/com/example/embabeldemo/agent/TextToolsAgent.java`: The agent with two actions:
  - `analyze(UserInput, OperationContext) -> TextAnalysis`
  - `summarize(TextAnalysis, OperationContext) -> TextSummary`
  Both actions use `context.ai().withLlm("gpt-4.1-mini")`.
- `src/main/java/com/example/embabeldemo/domain/TextAnalysis.java`: Result record with `originalText`, `wordCount`, `keyPhrases`.
- `src/main/java/com/example/embabeldemo/domain/TextSummary.java`: Result record with `originalText`, `summary`.
- `src/main/java/com/example/embabeldemo/web/TextToolsController.java`: REST endpoints to call the agent without the interactive shell.
- `src/main/resources/application.yml`: Default profile `shell`; default model `gpt-4.1-mini`.

**How It Works**
- The agent has two `@Action`s. Given a `UserInput`, it can produce a `TextAnalysis`; the `summarize` action consumes `TextAnalysis` to output a `TextSummary`.
- The HTTP controller creates a process for the `text-tools-agent` and runs it synchronously, returning either `TextAnalysis` or `TextSummary` as JSON.

**Prerequisites**
- JDK 17 or newer
- Maven 3.9+
- OpenAI API key in env var `OPENAI_API_KEY`

**Configure Model**
- Default model: `gpt-4.1-mini` (change in `src/main/resources/application.yml` or via `--embabel.models.default-llm=<model>`).

**Run (Windows CMD)**
- Navigate to the project: `cd "C:\Embable Luxoft LCE VERY IMPORTANT\embabel-java-texttools-sample"`
- Set key: `set OPENAI_API_KEY=sk-your-key`
- Build once: `mvn -DskipTests package`
- Run jar: `java -jar target\embabel-java-texttools-sample-0.0.1-SNAPSHOT.jar`
  - Change port if needed: add `--server.port=8081`

**Run (PowerShell)**
- `cd "C:\Embable Luxoft LCE VERY IMPORTANT\embabel-java-texttools-sample"`
- `$env:OPENAI_API_KEY = 'sk-your-key'`
- `mvn -DskipTests package`
- `java -jar target\embabel-java-texttools-sample-0.0.1-SNAPSHOT.jar --server.port=8080`

**Run (Maven Plugin)**
- `mvn -Dspring-boot.run.fork=true -DskipTests spring-boot:run`
- Port override: `mvn -Dspring-boot.run.fork=true -DskipTests -Dspring-boot.run.arguments="--server.port=8081" spring-boot:run`

**Interactive Shell**
- If the shell accepts input, try:
  - `help`
  - `agents`
  - `execute "Summarize this text: Embabel is a JVM agent framework that helps build AI agents in Java."`
- If typing is unresponsive in a Windows console, use the HTTP API below.

**HTTP API**
- Base path: `/api/text-tools`
- Analyze: `POST /api/text-tools/analyze` with JSON `{ "text": "..." }`
- Summarize: `POST /api/text-tools/summarize` with JSON `{ "text": "..." }`

Examples (CMD):
- `curl -X POST http://localhost:8080/api/text-tools/analyze -H "Content-Type: application/json" -d "{\"text\":\"Embabel helps build AI agents in Java.\"}"`
- `curl -X POST http://localhost:8080/api/text-tools/summarize -H "Content-Type: application/json" -d "{\"text\":\"Embabel helps build AI agents in Java.\"}"`

Examples (PowerShell):
- `Invoke-RestMethod -Uri http://localhost:8080/api/text-tools/analyze -Method Post -ContentType application/json -Body (@{ text = "Embabel helps build AI agents in Java." } | ConvertTo-Json)`
- `Invoke-RestMethod -Uri http://localhost:8080/api/text-tools/summarize -Method Post -ContentType application/json -Body (@{ text = "Embabel helps build AI agents in Java." } | ConvertTo-Json)`

**Troubleshooting**
- Port 8080 in use: `netstat -ano | findstr :8080` → `taskkill /PID <pid> /F` or run with `--server.port=8081`.
- Shell not accepting input: use the HTTP API or run the jar in a new console window.
- Missing OpenAI key: set `OPENAI_API_KEY` before starting.
