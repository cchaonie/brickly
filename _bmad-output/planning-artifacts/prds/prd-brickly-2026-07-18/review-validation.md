# PRD Quality Review — Brickly v1

## Overall verdict

**Conditional-pass.** The PRD is lean, thesis-driven, and earns its content — no furniture, no boilerplate NFRs, no persona theater. The core mechanic is clearly articulated and all features serve a unified arc. It is held back from a pass by three issues: a mechanical ID gap (FR‑12 missing) that will break downstream traceability, implicit trade-offs where the most contentious design decisions lack written rationale, and a few ambiguous consequences that weaken done-ness clarity for an engineer reading this cold.

---

## 1. Decision-readiness — adequate

A decision-maker can act on this PRD — the scope is clear, the MVP boundaries are drawn, Open Questions are genuinely open. However, the most consequential design decisions are stated as setted fact rather than as choices with written trade-offs.

**Hard fail vs. soft fail** (§4.3, FR‑8) is the defining bet of the product, yet the PRD never acknowledges the cost: the entire addressable market of users who slip one day and churn forever. A paragraph explaining why soft-fail (e.g., streak freeze, buy-back) was rejected — and what retention trade-off is being accepted — would turn a statement into a decision.

**Single habit vs. multi-habit** (§2.2) is listed as a non-user trait but not discussed as a conscious de-scope. "We chose single-cycle because [reason]" makes the non-goal earned rather than arbitrary.

**No inline `[NOTE FOR PM]` or `[ASSUMPTION]` tags** — the PRD doesn't flag tensions at the point of the decision. All assumptions are relegated to §9 with no inline anchor, which means a reader doesn't know *while reading* that a statement is an assumption.

### Findings

- **[high]** Hard-fail trade-off not acknowledged (§4.3, FR‑8) — The mechanic is the product's riskiest bet, yet the PRD does not name what is being given up (casual/skip-friendly users) or why the trade-off is accepted. *Fix:* Add 2–3 sentences after FR‑8 acknowledging the retention trade-off and the rationale for accepting it.
- **[medium]** Single-habit de-scope not motivated (§2.2) — Multi-habit is listed as a non-user trait without explaining why single-cycle was chosen beyond "it's v1." *Fix:* add a brief sentence linking single-cycle to the thesis (stakes only work with one-thing focus).
- **[medium]** No inline assumption tagging — §9 exists but no body text carries `[ASSUMPTION]` markers. A reader must discover §9 independently. *Fix:* add `[ASSUMPTION]` callouts inline at FR‑4 (bundled gallery), FR‑9 (celebration animation type), and §6.1 (freemium model).

---

## 2. Substance over theater — strong

There is no furniture here. The single persona (Chen) is used across all three UJs with consistent context — no throwaway personas. The Vision statement is product-specific ("turns daily habit into a physical thing you are building") and cannot be swapped into another PRD. The NFRs have product-specific thresholds (60 FPS, OpenGL ES 3.0, 5k–15k bricks, ≤1 s animation, local SQLite) — no boilerplate. No innovation theater. The explicit counter-metric (SM-C1, do not optimize session time) is a signal of honest thinking.

Nothing to flag.

---

## 3. Strategic coherence — strong

The thesis is stated and defensible: high-stakes visual motivation works for a specific user who finds checkbox tracking unsatisfying. Every feature cluster serves this thesis:

- Hard fail (FR‑8) creates the stakes.
- 3D model + brick placement (FR‑7) creates the visual reward.
- Gallery trophies (FR‑10) create lasting evidence.
- Celebration animation (FR‑9) creates the climax.

Success Metrics validate the thesis, not activity: SM-1 (Day-30 retention) and SM-3 (daily completion rate) test whether the mechanic actually changes behavior. SM-C1 (session time) is a genuine counter-metric, not a throwaway. The MVP scope is coherent as an experience-first product (not a platform or tool) and the features follow from the thesis, not from implementation convenience.

No findings — this is the PRD's strongest dimension.

---

## 4. Done-ness clarity — adequate

Most FRs have testable consequences. FR‑7's animation constraint is specific ("≤1 second and non-blocking"). FR‑8's miss-detection is precise ("every foreground app open AND notification-triggered launch"). FR‑4 describes the preview interaction completely.

A few consequences use ambiguous disjunctions that an engineer would need to resolve:

- FR‑6: "Viewport is hidden **or** shows a placeholder if no active cycle exists" — two behaviors left unspecified. Product needs to choose.
- FR‑10: "Gallery is accessible from the Day View (bottom nav **or** toolbar icon)" — again, two options. Pick one.
- FR‑9: "Celebration animation is a one-time playback per cycle (confetti/particle effect)" — animation type is parenthetical; an engineer doesn't know whether this is a requirement or a suggestion.

### Findings

- **[medium]** Ambiguous "or" in consequences (FR‑6, FR‑10) — Two mutually exclusive behaviors offered without resolution. *Fix:* Pick one behavior per consequence or document a decision-making trigger (e.g., "placeholder shown. If engineering effort exceeds 2d, fall back to hidden viewport").
- **[low]** Celebration animation type under-specified (FR‑9) — "Confetti/particle effect" in parentheses reads as a suggestion. *Fix:* promote to a requirement or make a definitive call (Lottie animation, particle system, or simple scale-up).

---

## 5. Scope honesty — adequate

The MVP scope is cleanly bounded (§6.1 vs §6.2) with explicit out-of-scope items. The Assumptions Index (§9) exists and references source sections. Open Questions (§8) are genuinely unresolved (model pipeline, brick count range, 4 AM vs midnight).

Missing inline `[ASSUMPTION]` tagging means a reader must cross-reference between §9 and the body to know which statements are assumed vs. researched. The number of open items (3 questions, 5 assumptions) is appropriate for a v1 consumer app at draft stage.

### Findings

- **[medium]** No inline assumption anchors — see finding under Decision-readiness. Without inline tags, the Assumptions Index is a separate document the reader must discover. *Fix:* add `[ASSUMPTION-1]` through `[ASSUMPTION-5]` inline markers.
- **[low]** Open Question 2 (brick count range) could be more directional — "1,000–15,000" spans an order of magnitude. *Fix:* if prototyping data exists, narrow the range; if not, add a note about how the answer will be reached.

---

## 6. Downstream usability — adequate

Glossary present (§3) with clear, product-specific definitions. Terms are used consistently throughout — "Cycle," "Brick," "Model," "Gallery," "Viewport," "Day View" all maintain stable meaning. UJ protagonists are consistently named (Chen). Cross-references resolve (e.g., "See FR‑6," "Realizes UJ-1 step 1").

**Critical mechanical issue: FR ID gap.** FRs run FR‑1 through FR‑11 (Notification System), then jump to FR‑13 (Preferences). FR‑12 does not exist. For any downstream system that treats FR IDs as canonical references (architecture traceability, story mapping, test cases), this gap will cause confusion — is FR‑12 reserved? Deleted? Accidentally skipped?

UJ-to-FR traceability is implicit (the section descriptions name UJs) but not formally mapped. For a chain-top PRD feeding UX and architecture, a traceability matrix may be warranted.

### Findings

- **[critical]** Missing FR‑12 (§4.5 → §4.6) — FR IDs jump from 11 to 13 with no entry. *Fix:* confirm whether a requirement was removed (renumber if so) or if an FR was accidentally skipped (insert FR‑12 or renumber to seal the gap).
- **[low]** No UJ-to-FR traceability matrix — for a PRD that will feed story creation, an explicit mapping (UJ-1 → FR‑2, FR‑3, FR‑4, FR‑5, FR‑6, FR‑7; UJ-2 → FR‑8; UJ-3 → FR‑9) would prevent ambiguity. *Fix:* add a traceability table as an appendix or §9 companion.

---

## 7. Shape fit — strong

The PRD shape is appropriate for a consumer product with meaningful UX. Three User Journeys with a named protagonist (Chen) provide the right narrative surface for a single-actor app. UJs are structured correctly (entry state, path, climax, resolution, edge cases). No over-formalization — the PRD doesn't force unnecessary sections.

Chain-top (feeds UX → architecture → stories) — the shape supports extraction: each FR is self-contained, the Glossary provides canonical terms, and UJs carry enough context for a UX designer to start wireframing.

No findings.

---

## Mechanical notes

| Item | Status |
|------|--------|
| **Glossary drift** | None detected. Terms used consistently across all sections. |
| **ID continuity** | **Broken.** FR‑12 is missing between FR‑11 and FR‑13. |
| **Assumptions Index roundtrip** | **Partial.** §9 exists but body text has no inline `[ASSUMPTION]` markers — a reader cannot roundtrip. |
| **UJ protagonist naming** | Consistent: Chen throughout. |
| **Required sections present** | All present: Vision, Target User (with JTBD, Non-Users, UJs), Glossary, Features (with FRs + consequences), Non-Goals, MVP Scope, Success Metrics (with Counter-metrics), Open Questions, Assumptions Index. |

**Summary of mechanical severity:** The FR‑12 gap is the most actionable issue in the entire review and should be fixed before this PRD feeds downstream work. It will cascade into broken traceability in stories and test cases unless corrected.
