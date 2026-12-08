# fairplay-app-android

## Model routing

The main session (orchestrator) runs on Opus, set in `.claude/settings.json`. It plans, decides, and delegates:

- **Reading files, searching, and other easy tasks:** delegate to the `reader` subagent (Haiku).
- **Development (writing or changing code, tests, builds):** delegate to the `developer` subagent (Sonnet), or to OpenAI Codex when it is used outside Claude Code.
- Keep the orchestrator for planning, review, and decisions; avoid spending Opus on simple lookups.
