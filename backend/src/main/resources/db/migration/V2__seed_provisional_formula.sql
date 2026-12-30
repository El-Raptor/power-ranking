-- Pesos PROVISÓRIOS (ver docs/formula.md). A fórmula definitiva deve entrar como nova versão.
INSERT INTO rating_formula (version, name, provisional, active, created_at, parameters_json)
VALUES ('0.1.0', 'Fórmula provisória', TRUE, TRUE, now(), '{
  "scale": 100,
  "minimumMinutes": 90,
  "eligibleMinutes": 900,
  "fullSampleMinutes": 1800,
  "componentWeights": {"ATTRIBUTE": 0.5, "PERFORMANCE": 0.4, "CONTEXT": 0.1},
  "attributes": {
    "ATTACKING":     {"SHOTS_ON_TARGET_PER_90": 3, "SHOTS_PER_90": 2, "SHOT_ACCURACY": 1},
    "TECHNICAL":     {"DRIBBLE_SUCCESS": 2, "PASSES_PER_90": 2, "DUEL_SUCCESS": 1},
    "TACTICAL":      {"INTERCEPTIONS_PER_90": 3, "DUEL_SUCCESS": 2, "FOULS_COMMITTED_PER_90": 1},
    "DEFENDING":     {"TACKLES_PER_90": 3, "BLOCKS_PER_90": 2, "DUELS_WON_PER_90": 2},
    "CREATIVITY":    {"KEY_PASSES_PER_90": 4, "DRIBBLES_COMPLETED_PER_90": 2, "FOULS_DRAWN_PER_90": 1},
    "SHOT_STOPPING": {"SAVE_RATE": 3, "SAVES_PER_90": 1},
    "DISTRIBUTION":  {"PASSES_PER_90": 1},
    "DOMINANCE":     {"DUELS_WON_PER_90": 1}
  },
  "positions": {
    "GOALKEEPER": {
      "attributes":  {"SHOT_STOPPING": 7, "DISTRIBUTION": 2, "DOMINANCE": 1},
      "performance": {"MATCH_RATING": 5, "GOALS_CONCEDED_PER_90": 4, "CARDS_PER_90": 1}
    },
    "DEFENDER": {
      "attributes":  {"ATTACKING": 1, "TECHNICAL": 2, "TACTICAL": 3, "DEFENDING": 4, "CREATIVITY": 1},
      "performance": {"MATCH_RATING": 6, "GOALS_PER_90": 1, "ASSISTS_PER_90": 1, "CARDS_PER_90": 2}
    },
    "MIDFIELDER": {
      "attributes":  {"ATTACKING": 2, "TECHNICAL": 3, "TACTICAL": 2, "DEFENDING": 2, "CREATIVITY": 3},
      "performance": {"MATCH_RATING": 5, "GOALS_PER_90": 2, "ASSISTS_PER_90": 3, "CARDS_PER_90": 1}
    },
    "FORWARD": {
      "attributes":  {"ATTACKING": 4, "TECHNICAL": 2, "TACTICAL": 1, "DEFENDING": 1, "CREATIVITY": 3},
      "performance": {"MATCH_RATING": 4, "GOALS_PER_90": 5, "ASSISTS_PER_90": 2, "CARDS_PER_90": 1}
    }
  }
}'::jsonb);
