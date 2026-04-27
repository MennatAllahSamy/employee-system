# Code-Review-Graph Quick Reference

> A cheat sheet for using code-review-graph with your AI coding assistant.

---

## 🚀 Setup

### Prerequisites
1. Install `code-review-graph` CLI (check team docs for method)
2. Verify your AI tool shows it connected:
   - **Cursor**: Settings → MCP → "code-review-graph" ✓
   - **Claude Code**: Auto-detects from `.mcp.json`
   - **Windsurf**: Auto-detects from `.windsurfrules`

### Already configured in this repo:
- MCP server config: `.cursor/mcp.json`, `.mcp.json`, `.opencode.json`
- AI instructions: `.cursorrules`, `.windsurfrules`, `CLAUDE.md`, `AGENTS.md`, `GEMINI.md`
- Claude skills: `.claude/skills/`

---

## 🗣️ What to Ask Your AI Assistant

### Exploring Code
| Ask this... | Tool used behind the scenes |
|-------------|---------------------------|
| "Explore the architecture of this project" | `get_architecture_overview` + `list_communities` |
| "Find the function that handles salary calculation" | `semantic_search_nodes` |
| "What functions are in EmployeeService.java?" | `query_graph` with `children_of` |
| "What does this project look like at a high level?" | `list_graph_stats` + `get_architecture_overview` |

### Code Review
| Ask this... | Tool used behind the scenes |
|-------------|---------------------------|
| "Review my changes" | `detect_changes` + `get_affected_flows` |
| "What's the risk level of my current diff?" | `detect_changes` |
| "Is my changed code covered by tests?" | `query_graph` with `tests_for` |
| "Show me just the relevant code for review" | `get_review_context` |

### Impact Analysis
| Ask this... | Tool used behind the scenes |
|-------------|---------------------------|
| "What breaks if I change EmployeeService?" | `get_impact_radius` |
| "Which user flows are affected by my change?" | `get_affected_flows` |
| "Who calls this function?" | `query_graph` with `callers_of` |
| "What does this function depend on?" | `query_graph` with `callees_of` |

### Debugging
| Ask this... | Tool used behind the scenes |
|-------------|---------------------------|
| "Trace the call chain for calculateSalary" | `query_graph` with `callers_of` + `callees_of` |
| "Show the execution flow through this area" | `get_flow` |
| "Did recent changes cause this issue?" | `detect_changes` |

### Refactoring
| Ask this... | Tool used behind the scenes |
|-------------|---------------------------|
| "Find dead code in this project" | `refactor_tool` with mode="dead_code" |
| "What would a rename of X affect?" | `refactor_tool` with mode="rename" |
| "Suggest refactoring improvements" | `refactor_tool` with mode="suggest" |
| "Find large functions that should be decomposed" | `find_large_functions` |

---

## 🔧 Tool Reference

### `detect_changes`
- **Input**: None (reads current git diff automatically)
- **Output**: Risk-scored list of changes (HIGH / MEDIUM / LOW)
- **Risk based on**: number of dependents, test coverage, criticality of execution path

### `get_review_context`
- **Input**: None (uses current diff)
- **Output**: Only the relevant source snippets needed for review
- **Benefit**: Avoids reading entire files — saves tokens

### `get_impact_radius`
- **Input**: File or function name
- **Output**: All direct and transitive dependents (the "blast radius")
- **Use before**: Any refactoring or significant change

### `get_affected_flows`
- **Input**: File or function name (or uses current diff)
- **Output**: End-to-end execution paths that are impacted
- **Use for**: QA targeting — know exactly what to test

### `query_graph`
- **Input**: Pattern + target
- **Patterns**: `callers_of`, `callees_of`, `imports_of`, `tests_for`, `dependents_of`, `children_of`
- **Output**: List of related nodes with their relationships

### `semantic_search_nodes`
- **Input**: Keyword or name
- **Output**: Matching functions, classes, modules ranked by relevance
- **Better than grep**: Understands code structure, not just text

### `get_architecture_overview`
- **Input**: None
- **Output**: High-level module map, communities, dependency patterns
- **Use for**: Onboarding, understanding project structure

### `list_communities`
- **Input**: None
- **Output**: Logical groupings of related code (e.g., "API layer", "services", "data access")

### `refactor_tool`
- **Modes**: `suggest`, `dead_code`, `rename`
- **suggest**: Community-driven refactoring suggestions
- **dead_code**: Find unreferenced code
- **rename**: Preview all locations affected by a rename

---

## 📋 Daily Workflow Checklist

### Before Creating a PR:
- [ ] Ask: "Review my changes" → check risk scores
- [ ] Ask: "Are my changes tested?" → check coverage gaps
- [ ] Ask: "What flows are affected?" → note in PR description

### Before Refactoring:
- [ ] Ask: "What's the impact of changing X?" → understand blast radius
- [ ] Ask: "Find dead code" → clean up first
- [ ] Ask: "Preview rename of X" → verify all affected locations

### When Debugging:
- [ ] Ask: "Find code related to [symptom]" → locate relevant code
- [ ] Ask: "Trace callers of X" → understand call chain
- [ ] Ask: "Did recent changes affect this?" → check recent diffs

### When Onboarding / Exploring:
- [ ] Ask: "Explore this codebase" → get architecture overview
- [ ] Ask: "What are the main modules?" → see communities
- [ ] Ask: "What functions are in [file]?" → drill down

---

## ⚡ Tips

1. **Always let the AI use graph tools first** — the rules files enforce this, so just ask naturally
2. **Be specific** — "What calls calculateSalary?" is better than "How does salary work?"
3. **Chain questions** — Start broad ("explore architecture") then narrow ("who calls X?")
4. **Trust the risk scores** — HIGH risk items deserve more review attention
5. **Check tests_for on every PR** — it's the fastest way to find coverage gaps

---

## 🐛 Troubleshooting

| Issue | Fix |
|-------|-----|
| AI not using graph tools | Verify MCP connection in your tool's settings |
| "Tool not found" errors | Ensure `code-review-graph serve` is running |
| Graph seems outdated | Graph auto-updates; try restarting the MCP server |
| Skills not showing (Claude Code) | Check `.claude/skills/` directory exists |

---

## 📁 File Locations

```
project/
├── .cursor/mcp.json          # Cursor MCP config
├── .mcp.json                  # Root MCP config (Claude Code, etc.)
├── .opencode.json             # OpenCode MCP config
├── .cursorrules               # Cursor AI instructions
├── .windsurfrules             # Windsurf AI instructions
├── CLAUDE.md                  # Claude Code AI instructions
├── AGENTS.md                  # GitHub Copilot AI instructions
├── GEMINI.md                  # Gemini AI instructions
├── .kiro/steering/
│   └── code-review-graph.md   # Kiro AI instructions
└── .claude/skills/
    ├── debug-issue.md         # Skill: Debug Issue
    ├── explore-codebase.md    # Skill: Explore Codebase
    ├── refactor-safely.md     # Skill: Refactor Safely
    └── review-changes.md      # Skill: Review Changes
```