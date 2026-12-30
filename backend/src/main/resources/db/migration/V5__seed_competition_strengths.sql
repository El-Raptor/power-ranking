-- Forças PROVISÓRIAS das competições (ver docs/formula.md): são estimativas, não um índice oficial.
-- Os demais pesos são os mesmos da versão 0.1.0.
INSERT INTO rating_formula (version, name, provisional, active, created_at, parameters_json)
SELECT '0.2.0', 'Fórmula provisória com força das competições', TRUE, FALSE, now(), parameters_json || '{
  "competitions": [
    {"source": "API_FOOTBALL", "externalId": 71,   "name": "Brasil: Série A",                       "strength": 1.00},
    {"source": "API_FOOTBALL", "externalId": 1032, "name": "Argentina: Copa de la Liga",            "strength": 0.95},
    {"source": "API_FOOTBALL", "externalId": 128,  "name": "Argentina: Liga Profesional",           "strength": 0.95},
    {"source": "API_FOOTBALL", "externalId": 239,  "name": "Colômbia: Primera A",                   "strength": 0.85},
    {"source": "API_FOOTBALL", "externalId": 242,  "name": "Equador: Liga Pro",                     "strength": 0.85},
    {"source": "API_FOOTBALL", "externalId": 268,  "name": "Uruguai: Apertura",                     "strength": 0.85},
    {"source": "API_FOOTBALL", "externalId": 270,  "name": "Uruguai: Clausura",                     "strength": 0.85},
    {"source": "API_FOOTBALL", "externalId": 250,  "name": "Paraguai: Apertura",                    "strength": 0.80},
    {"source": "API_FOOTBALL", "externalId": 252,  "name": "Paraguai: Clausura",                    "strength": 0.80},
    {"source": "API_FOOTBALL", "externalId": 265,  "name": "Chile: Primera División",               "strength": 0.80},
    {"source": "API_FOOTBALL", "externalId": 281,  "name": "Peru: Liga 1",                          "strength": 0.75},
    {"source": "API_FOOTBALL", "externalId": 344,  "name": "Bolívia: División Profesional",         "strength": 0.70},
    {"source": "API_FOOTBALL", "externalId": 299,  "name": "Venezuela: Liga FUTVE",                 "strength": 0.70},
    {"source": "API_FOOTBALL", "externalId": 13,   "name": "CONMEBOL: Libertadores",                "strength": 1.00},
    {"source": "API_FOOTBALL", "externalId": 11,   "name": "CONMEBOL: Sul-Americana",               "strength": 0.90},
    {"source": "API_FOOTBALL", "externalId": 541,  "name": "CONMEBOL: Recopa",                      "strength": 1.00},
    {"source": "API_FOOTBALL", "externalId": 9,    "name": "CONMEBOL: Copa América",                "strength": 1.00},
    {"source": "API_FOOTBALL", "externalId": 1168, "name": "FIFA: Copa Intercontinental",           "strength": 1.00}
  ]
}'::jsonb
FROM rating_formula
WHERE version = '0.1.0';

-- Só substitui a 0.1.0: uma fórmula cadastrada pelo usuário continua ativa.
UPDATE rating_formula SET active = FALSE WHERE version = '0.1.0';
UPDATE rating_formula SET active = TRUE
WHERE version = '0.2.0' AND NOT EXISTS (SELECT 1 FROM rating_formula WHERE active);
