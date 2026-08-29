# Changelog — 0.0.0

**Released:** 2026-08-08

Adds the agent instruction architecture and the structured documentation tree to
the repository. No plugin behavior changed in this release.

## Added

- `.agents/creators/` with four creator instructions: `instruction-creator.md`,
  `information-creator.md`, `changelog-creator.md`, and `index-creator.md`. Each
  embeds the branch and commit convention and the discovery protocol in full.
- `.agents/planning/task-workflow.md` — Goal/Objective/Detail intake, task
  decomposition, one stacked branch per task, in-order execution, and one pull
  request per branch merged in order after user approval.
- `.agents/git/pull-request-template.md` — human-readable pull request titles and
  the required Overview / Added / Modified / Deleted / Summary body, including the
  `identity_equipped_cosmetics` schema blast-radius callout.
- `.agents/rules/versioning.md` — forbids changing `project-version` or creating a
  log directory without explicit user approval.
- `.agents/prompts/branch-and-commit.md` — standing prompt so the branch and
  commit convention never has to be restated.
- `wiki/INDEX.md` and `wiki/logs/INDEX.md` routing indexes.
- `wiki/information/overview.md`, carrying the project detail moved out of
  `README.md`.
- `LICENSE` placeholder, pending the licensing decision.
- `.agents/index/` with six centralized indexes: `root-index.md`,
  `agents-index.md`, `agent-wiki-index.md`, `project-wiki-index.md`,
  `memory-index.md`, and `logs-index.md`. The root index carries the shared
  override table, empty, recording that the shared set is consumed unchanged.
- `.agents/wiki/` — the agent knowledge tree, with
  `context/repository-map.md` as the orientation page and
  `sop/folia-compatibility-check.md` as the region-threading review procedure.
- `.agents/rules/documentation-placement.md` — which wiki page covers which
  surface, where configuration keys live, and what mirrors to the website.
- `.agents/memory/state/repository-state.md` and
  `.agents/memory/tasks/agents-setup.md` — the two seed memory files.
- `LICENSE` commercial terms replacing the placeholder: proprietary, MCOriax,
  2026, granting use to the organization, to parties holding its written
  permission, and to buyers.
- `.claude/CLAUDE.md` — a single `@../AGENTS.md` import, so Claude Code loads
  the same entry point every other agent reads instead of a second copy that
  would drift from it.

## Changed

- Every file under `.agents/` renamed from `snake_case` to kebab-case, with all
  cross-links repaired.
- `.agents/rules/directories.md` rewritten as the placement authority for both
  `.agents/` and `wiki/`, including the algorithm for creating a new folder when
  no existing one fits.
- `.agents/INDEX.md` rewritten to the canonical index template with a scope line
  and a parent link.
- Root `INDEX.md` reduced to a pure router that lists indexes only.
- Root `AGENTS.md` rewritten as an overview with the mandatory reading order,
  routing protocol, iron rules, and discovery protocol.
- `README.md` reduced to an overview; its detail moved into `wiki/` pages.
- `wiki/` flattened pages reorganized into `information/`, `environments/`,
  `reference/`, and `guides/`.
- `AGENTS.md` rebuilt as an activation contract: the connector bootstrap
  reproduced verbatim, the auto-activation sequence, a trigger table mirroring
  the shared table row-for-row plus 24 local rows, the reading order, the
  routing protocol, the iron rule, the canonical discovery block, and the
  version and session-link rules.
- `.agents/planning/feature-implementation-steps.md` moved to `.agents/skills/`,
  with its instruction to bump the version replaced by an explicit prohibition.
- `.agents/prompts/folia-compatibility-check.md` moved to
  `.agents/wiki/sop/`, reclassified from a prompt to an agent SOP.
- `README.md` gained a "Working with agents" section and states the license
  terms; its documentation link now points at the centralized wiki index.

## Removed

- All four `INDEX.md` files — the repository root, `.agents/`, `wiki/`, and
  `wiki/logs/`. The placement rule forbids that filename anywhere; routing is
  now centralized in `.agents/index/`.
- `.agents/docs/index-maintenance.md`, which mandated keeping `INDEX.md`
  current — the exact practice the placement rule declares a hard failure.
- `.agents/docs/wiki-sync-rules.md`, whose eight documentation paths were all
  dead and whose subject restated the shared change-propagation rule. Its two
  genuinely local rules survive in `.agents/rules/documentation-placement.md`.
- The `.agents/planning/`, `.agents/prompts/`, and `.agents/docs/` folders. A
  consuming repository does not carry them; the connector serves them.
