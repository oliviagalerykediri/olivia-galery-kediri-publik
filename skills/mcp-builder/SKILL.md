---
name: mcp-builder
description: Guide for creating high-quality Muse custom connectors that let Muse interact with external services through well-designed tools. Use when connecting a service Muse does not bundle, or when designing the tool surface of a custom connector for an external API or service. Adapted from Anthropic's MCP builder skill, retargeted from MCP servers to Muse's custom connector format.
license: Complete terms in LICENSE.txt
---

# Muse Custom Connector Development Guide

> Adapted for Muse from anthropics/skills (mcp-builder) on 2026-11-22. What changed: the build target is now a Muse custom connector (a connector doc plus helper scripts in Muse's custom connector format) instead of an MCP server registered in Claude Code's MCP config. The tool-design, context-management, and evaluation guidance is carried over intact, because that is where this skill's value lives. For the mechanical setup flow (secure credential capture, connector registration), follow Muse's bundled custom-connector-setup skill; this skill covers design quality, not setup mechanics, and does not duplicate that flow.

## Overview

Create Muse custom connectors that enable Muse to interact with external services through well-designed tools. The quality of a connector is measured by how well it enables Muse to accomplish real-world tasks with the service.

A Muse custom connector lives in `~/workspace/custom-connectors/custom.<provider>/` and consists of a `connector.yaml`, a `CONNECTOR.md` documenting the operations, and any helper scripts the connector calls. Credentials are kept in Muse's secure connection flow, never in the connector files.

---

# Process

## 🚀 High-Level Workflow

Creating a high-quality Muse custom connector involves four main phases:

### Phase 1: Deep Research and Planning

#### 1.1 Understand Modern Tool Design

**API Coverage vs. Workflow Tools:**
Balance comprehensive API endpoint coverage with specialized workflow tools. Workflow tools can be more convenient for specific tasks, while comprehensive coverage gives agents flexibility to compose operations. Performance varies by client—some clients benefit from code execution that combines basic tools, while others work better with higher-level workflows. When uncertain, prioritize comprehensive API coverage.

**Tool Naming and Discoverability:**
Clear, descriptive tool names help agents find the right tools quickly. Use consistent prefixes (e.g., `github_create_issue`, `github_list_repos`) and action-oriented naming.

**Context Management:**
Agents benefit from concise tool descriptions and the ability to filter/paginate results. Design tools that return focused, relevant data. Some clients support code execution which can help agents filter and process data efficiently.

**Actionable Error Messages:**
Error messages should guide agents toward solutions with specific suggestions and next steps.

#### 1.2 Study the Muse Connector Pattern

Before designing anything, read Muse's bundled custom-connector-setup skill (`/opt/muse/skills/custom-connector-setup/SKILL.md`) and follow it for the connector's structure, credential handling, and registration. Its template for a reusable workflow lives alongside it. Key points to absorb before designing:

- A connector is documented operations plus helper scripts, not a long-running server process Muse hosts.
- Credentials go through Muse's secure connection flow and are referenced, never stored in connector files or chat.
- A connector is not done when it is registered: it is done when it has been configured into the catalog and proven with a real task.

If the service also publishes an MCP server or an official API reference, study those as design input: the upstream tool surface is a strong starting point for the connector's own operations.

#### 1.3 Study Implementation Patterns

**Recommended shape:**
- **Connector doc first**: the `CONNECTOR.md` is the contract. It names the provider, how to connect, which operations exist, and how results and errors are handled.
- **Helper scripts for execution**: where an operation needs code (API calls, pagination, formatting), put it in a helper script inside the connector folder and have the doc call it. Keep scripts small, single-purpose, and readable.
- **Language**: whatever the environment already uses well (Python and Node both work); prefer the one the surrounding workspace already has tooling for.

**Load design documentation:**

- **Tool Design Best Practices**: [📋 View Best Practices](./reference/mcp_best_practices.md) - Core guidelines on naming, response formats, pagination, and error handling. Written for MCP servers; the design principles transfer directly to connector operations.

#### 1.4 Plan Your Implementation

**Understand the API:**
Review the service's API documentation to identify key endpoints, authentication requirements, and data models. Use web search and WebFetch as needed.

**Tool Selection:**
Prioritize comprehensive API coverage. List endpoints to implement, starting with the most common operations.

---

### Phase 2: Implementation

#### 2.1 Set Up the Connector Structure

Follow the layout from Muse's custom-connector-setup skill: a folder at `~/workspace/custom-connectors/custom.<provider>/` holding `connector.yaml`, `CONNECTOR.md`, and any helper scripts. Do not invent a parallel structure.

#### 2.2 Implement Core Infrastructure

Create shared utilities:
- API client with authentication
- Error handling helpers
- Response formatting (JSON/Markdown)
- Pagination support

#### 2.3 Implement Tools

For each tool:

**Input Definition:**
- Define each operation's inputs precisely in the connector doc: names, types, constraints, and examples in the descriptions
- Validate inputs inside helper scripts before any API call, and fail with an actionable message when validation fails

**Output Definition:**
- Return focused, structured results (JSON where the caller needs data, readable Markdown where a person reads it)
- Keep responses concise: filter and paginate rather than dumping whole collections

**Tool Description:**
- Concise summary of functionality
- Parameter descriptions
- What the operation returns

**Implementation:**
- Async/await for I/O operations in helper scripts
- Proper error handling with actionable messages
- Support pagination where applicable

**Safety Notes:**
- Mark each operation in the connector doc as read-only or destructive, and note whether it is idempotent
- Destructive operations should be unmistakable in the doc so Muse asks before running them

---

### Phase 3: Review and Test

#### 3.1 Code Quality

Review for:
- No duplicated code (DRY principle)
- Consistent error handling
- Full type coverage
- Clear tool descriptions

#### 3.2 Build and Test

- Run the connector's status or connection check from its doc and confirm it reports healthy.
- Exercise every operation once against the real service with harmless inputs (read operations first), and read the actual results back.
- A connector proven only by a status check is not done: complete one real task with it (a real lookup, a real record change the user asked for) before calling it finished. A connector with no real use is shelfware; say so in reporting rather than letting it sit silently.

---

### Phase 4: Create Evaluations

After implementing your connector, create comprehensive evaluations to test its effectiveness.

**Load [✅ Evaluation Guide](./reference/evaluation.md) for complete evaluation guidelines.**

#### 4.1 Understand Evaluation Purpose

Use evaluations to test whether Muse can effectively use your connector to answer realistic, complex questions.

#### 4.2 Create 10 Evaluation Questions

To create effective evaluations, follow the process outlined in the evaluation guide:

1. **Tool Inspection**: List available tools and understand their capabilities
2. **Content Exploration**: Use READ-ONLY operations to explore available data
3. **Question Generation**: Create 10 complex, realistic questions
4. **Answer Verification**: Solve each question yourself to verify answers

#### 4.3 Evaluation Requirements

Ensure each question is:
- **Independent**: Not dependent on other questions
- **Read-only**: Only non-destructive operations required
- **Complex**: Requiring multiple tool calls and deep exploration
- **Realistic**: Based on real use cases humans would care about
- **Verifiable**: Single, clear answer that can be verified by string comparison
- **Stable**: Answer won't change over time

#### 4.4 Output Format

Create an XML file with this structure:

```xml
<evaluation>
  <qa_pair>
    <question>Find discussions about AI model launches with animal codenames. One model needed a specific safety designation that uses the format ASL-X. What number X was being determined for the model named after a spotted wild cat?</question>
    <answer>3</answer>
  </qa_pair>
<!-- More qa_pairs... -->
</evaluation>
```

---

# Reference Files

## 📚 Documentation Library

Load these resources as needed during development:

### Core Design Documentation (Load First)
- [📋 Tool Design Best Practices](./reference/mcp_best_practices.md) - Universal tool design guidelines including:
  - Tool and operation naming conventions
  - Response format guidelines (JSON vs Markdown)
  - Pagination best practices
  - Security and error handling standards
  (Written for MCP servers; the design principles apply unchanged to Muse connector operations.)

### Setup Mechanics (Muse)
- Muse's bundled custom-connector-setup skill (`/opt/muse/skills/custom-connector-setup/SKILL.md`) owns the connector folder layout, the secure credential flow, and registration. Follow it for mechanics; this skill does not restate that flow.

### Evaluation Guide (Load During Phase 4)
- [✅ Evaluation Guide](./reference/evaluation.md) - Complete evaluation creation guide with:
  - Question creation guidelines
  - Answer verification strategies
  - XML format specifications
  - Example questions and answers
  - How to run an evaluation by working the questions through the connector and checking answers (the original skill's evaluation scripts were not carried over; run evaluations as real tasks and verify results by hand)
