---
name: Cosmetics Alert and Player Lookup
description: Release 0.19.0, a chat message for the player when somebody changes their cosmetics, and the cosmetics of any player for operators.
tags:
  - agents/history
date: 2027-01-02
---

# Cosmetics Alert and Player Lookup

- A change by an operator, a reward or the AI is told to the player through `PlayerAlerts` of MCLibs 0.20.0, with the setting `alerts.cosmetic_changed`.
- `get_player_cosmetics` comes from `PlayerLookupTool` and reads offline players.
