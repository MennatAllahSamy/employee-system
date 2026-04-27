---
marp: true
theme: default
paginate: true
title: "Code-Review-Graph: AI-Powered Codebase Intelligence"
---

<!-- This presentation works with Marp (https://marp.app) for slides,
     or can be read as a standalone Markdown document in any meeting. -->

# Code-Review-Graph
## AI-Powered Codebase Intelligence for Every Tool

**Team Knowledge Sharing Session**

---

# The Problem

## AI assistants explore code *blindly*

- They **grep** for text patterns → miss structural relationships
- They **read entire files** → waste tokens and time
- They **have no memory** of how code connects

### Questions AI *cannot* answer today (without this):

- ❌ "What breaks if I change this function?"
- ❌ "Is this code covered by tests?"
- ❌ "Which user-facing flows does this affect?"
- ❌ "What's the riskiest part of this PR?"

---

# The Solution

## A Knowledge Graph of Your Codebase

```
┌─────────────┐     ┌─────────────┐     ┌─────────────────┐     ┌──────────────┐
│ Source Code  │────▶│   Parser    │────▶│ Knowledge Graph  │────▶│  MCP Tools   │
│  (Java, etc) │     │             │     │ (nodes + edges)  │     │ (8+ tools)   │
└─────────────┘     └─────────────┘     └─────────────────┘     └──────┬───────┘
                                                                        │
                                         ┌──────────────────────────────┘
                                         ▼
                                 ┌───────────────┐
                                 │  AI Assistant  │
                                 │ (any tool)     │
                                 └───────────────┘
```

**Nodes** = files, functions, classes, methods  
**Edges** = calls, imports, tests, dependencies

---

# How It Works

## MCP (Model Context Protocol)

- **One server** → works with **every** AI coding tool
- Runs locally via `code-review-graph serve`
- Communicates over stdio (no network dependency)
- **Auto-updates** the graph when files change

### Already configured in this repo:

| File | Tool |
|------|------|
| `.cursor/mcp.json` | Cursor |
| `.mcp.json` | Claude Code |
| `.opencode.json` | OpenCode |
| `.cursorrules` | Cursor (AI instructions) |
| `.windsurfrules` | Windsurf |
| `CLAUDE.md` | Claude Code |
| `AGENTS.md` | GitHub Copilot |
| `GEMINI.md` | Gemini |
| `.kiro/steering/code-review-graph.md` | Kiro |

---

# Multi-Tool Coverage

## Same capabilities, every AI tool

```
     ┌──────────┐  ┌───────────┐  ┌──────────┐  ┌──────────┐
     │  Cursor  │  │Claude Code│  │ Windsurf │  │  Copilot │
     └────┬─────┘  └─────┬─────┘  └────┬─────┘  └────┬─────┘
          │               │              │              │
          └───────────────┴──────────────┴──────────────┘
                                  │
                    ┌─────────────▼─────────────┐
                    │   code-review-graph MCP    │
                    │       (one server)         │
                    └───────────────────────────┘
```

- **No vendor lock-in** — switch tools freely
- **Same instructions** — every AI gets identical guidance
- **git pull** — team members get it automatically

---

# The 8 Core Tools

| # | Tool | What It Does |
|---|------|-------------|
| 1 | `detect_changes` | Risk-scored analysis of git diff |
| 2 | `get_review_context` | Token-efficient source snippets for review |
| 3 | `get_impact_radius` | Blast radius — all affected dependents |
| 4 | `get_affected_flows` | Which user-facing execution paths are impacted |
| 5 | `query_graph` | Trace: callers, callees, imports, tests, dependents |
| 6 | `semantic_search_nodes` | Find code by name/keyword (structural search) |
| 7 | `get_architecture_overview` | High-level module map + communities |
| 8 | `refactor_tool` | Suggest refactorings, find dead code, preview renames |

---

# Tool Deep-Dive: `detect_changes`

## Risk-Scored Code Review

**What it does:** Analyzes your current `git diff` and assigns risk levels.

**Risk is based on:**
- How many other functions/files depend on the changed code
- Whether the change is in a critical execution path
- Whether tests exist for the changed code

**Output:**
```
HIGH RISK:
  - EmployeeService.calculateSalary() — 14 dependents, no tests
  
MEDIUM RISK:
  - EmployeeRepository.findById() — 6 dependents, tested

LOW RISK:
  - EmployeeDTO.toString() — 0 dependents
```

---

# Tool Deep-Dive: `get_impact_radius`

## "What breaks if I change this?"

```
                    EmployeeService.java
                           │
              ┌────────────┼────────────┐
              ▼            ▼            ▼
      PayrollService  ReportService  HRController
              │            │            │
              ▼            ▼            ▼
      PayrollController  ExportJob   REST API
```

- Shows **direct** dependents (who calls this)
- Shows **transitive** dependents (who calls *those*)
- Helps you understand the full blast radius before touching anything

---

# Tool Deep-Dive: `query_graph`

## Relationship Tracing

### Patterns available:

| Pattern | Question it answers |
|---------|-------------------|
| `callers_of` | "Who calls this function?" |
| `callees_of` | "What does this function call?" |
| `imports_of` | "What does this file import?" |
| `tests_for` | "What tests cover this code?" |
| `dependents_of` | "What depends on this?" |
| `children_of` | "What functions/classes are in this file?" |

### Example:
> "Does `calculateSalary` have test coverage?"  
> → `query_graph` with `tests_for` → `EmployeeServiceTest.testCalculateSalary()`

---

# Tool Deep-Dive: `get_affected_flows`

## Execution Path Impact

Instead of just knowing "3 files are affected," you know **which user actions break**:

```
AFFECTED FLOWS:

1. Employee Onboarding Flow:
   POST /api/employees → EmployeeService.create() → [CHANGED] → NotificationService

2. Payroll Processing Flow:
   Scheduler → PayrollService.run() → [CHANGED] → BankIntegration

3. Report Generation Flow:
   GET /api/reports → ReportService.generate() → [CHANGED] → PDFExport
```

This tells QA exactly **what to test**.

---

# The 4 Claude Code Skills

## Structured Workflows (chaining tools together)

### 🔍 Explore Codebase
`list_graph_stats` → `get_architecture_overview` → `list_communities` → `semantic_search_nodes`

### 📝 Review Changes  
`detect_changes` → `get_affected_flows` → `query_graph(tests_for)` → `get_impact_radius`

### 🐛 Debug Issue
`semantic_search_nodes` → `query_graph(callers/callees)` → `get_flow` → `detect_changes`

### 🔧 Refactor Safely
`refactor_tool(suggest)` → `refactor_tool(dead_code)` → `refactor_tool(rename)` → `apply_refactor_tool`

All follow **token efficiency rules**: ≤5 tool calls, ≤800 output tokens per task.

---

# Demo: Explore the Codebase

## What to ask the AI:

> "Explore the architecture of this project"

### What happens behind the scenes:
1. AI calls `get_architecture_overview` → gets module map
2. AI calls `list_communities` → sees logical groupings
3. AI presents a structured overview

### Compare:
| Without graph | With graph |
|---------------|-----------|
| Reads 15+ files | 2 tool calls |
| 5000+ tokens consumed | ~200 tokens consumed |
| Misses relationships | Shows full structure |

---

# Demo: Code Review

## What to ask the AI:

> "Review my changes"

### What happens behind the scenes:
1. `detect_changes` → risk-scored change list
2. `get_affected_flows` → impacted user paths
3. `query_graph(tests_for)` → coverage check
4. `get_impact_radius` → blast radius

### Output:
```
## Code Review Summary

### HIGH RISK (1 change)
- `EmployeeService.calculateSalary()` — 14 dependents, NO test coverage
  ⚠️ Suggest adding test before merge

### MEDIUM RISK (2 changes)  
- `EmployeeRepository.findById()` — tested ✓
- `PayrollService.process()` — tested ✓

### Recommendation: ⚠️ Add tests for high-risk change before merging
```

---

# Demo: Impact Analysis

## What to ask the AI:

> "What would break if I changed EmployeeService?"

### What happens behind the scenes:
1. `get_impact_radius("EmployeeService")` → dependency tree
2. `get_affected_flows` → user-facing features at risk

### Why this matters:
- **Before**: "I'll just change this one file..." → breaks 3 other services
- **After**: "I can see 14 dependents and 3 flows affected — let me plan carefully"

---

# Token Efficiency

## Why the graph saves money and time

| Action | Without Graph | With Graph |
|--------|:------------:|:----------:|
| Find a function | Grep (500+ tokens) | `semantic_search_nodes` (50 tokens) |
| Understand architecture | Read 20 files (10,000+ tokens) | `get_architecture_overview` (200 tokens) |
| Check test coverage | Find + read test files (2,000+ tokens) | `query_graph(tests_for)` (100 tokens) |
| Code review | Read all changed files + deps (5,000+ tokens) | `detect_changes` + `get_review_context` (400 tokens) |

**~10x reduction in tokens** = faster responses + lower API costs

---

# The AI Behavior Rule

## "Graph First, Files Second"

Every AI tool is instructed (via the rules files):

> **ALWAYS use the code-review-graph MCP tools BEFORE using Grep/Glob/Read.**
> Fall back to Grep/Glob/Read **only** when the graph doesn't cover what you need.

This means:
- The AI won't waste time reading files it doesn't need
- It gets structural context automatically
- Reviews are risk-aware by default

---

# Setup & Adoption

## Already done ✅

- All config files are committed to the repo
- `git pull` gives every team member the full setup

## What each person needs:

1. **Install** `code-review-graph` CLI  
   (check team docs for installation method)

2. **Verify** MCP connection in their AI tool:
   - Cursor: Settings → MCP → should show "code-review-graph" connected
   - Claude Code: should auto-detect from `.mcp.json`

3. **That's it** — the rules files handle the rest

---

# Best Practices

## For Daily Work

1. **Before any PR review** → Ask AI to "review my changes"  
   (triggers `detect_changes` + risk analysis)

2. **Before any refactor** → Ask "what's the impact of changing X?"  
   (triggers `get_impact_radius`)

3. **When debugging** → Ask "trace the callers of X"  
   (triggers `query_graph`)

4. **When onboarding** → Ask "explore this codebase"  
   (triggers architecture overview)

5. **When unsure about tests** → Ask "is X tested?"  
   (triggers `query_graph(tests_for)`)

---

# Summary

## What code-review-graph gives us:

| Capability | Benefit |
|-----------|---------|
| 🏗️ Architecture awareness | AI understands structure, not just text |
| ⚠️ Risk-scored reviews | Focus attention on what matters |
| 💥 Blast radius analysis | Know what breaks before you change it |
| 🧪 Test coverage queries | Instantly find coverage gaps |
| 🔄 Safe refactoring | Preview all affected locations |
| 💰 Token efficiency | 10x fewer tokens = faster + cheaper |
| 🔧 Multi-tool support | Works with Cursor, Claude, Copilot, Windsurf, Gemini, Kiro |
| 🚀 Zero maintenance | Auto-updates, config is in git |

---

# Q&A + Next Steps

## Action Items:

- [ ] Each team member verifies `code-review-graph` is installed
- [ ] Each team member verifies MCP connection in their AI tool
- [ ] Try "review my changes" on your next PR
- [ ] Optional: schedule a pairing session on a real review

## Questions?

---

# Thank You! 🎉

## Resources:
- Config location: `.cursor/mcp.json`, `.mcp.json`
- Rules location: `.cursorrules`, `CLAUDE.md`, `AGENTS.md`
- Skills location: `.claude/skills/`
- Quick reference: `docs/code-review-graph-quickstart.md`