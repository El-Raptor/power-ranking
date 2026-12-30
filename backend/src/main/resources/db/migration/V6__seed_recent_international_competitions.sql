-- Acrescenta as competições da FIFA de 2025 e 2026. Forças PROVISÓRIAS, como as da versão 0.2.0.
INSERT INTO rating_formula (version, name, provisional, active, created_at, parameters_json)
SELECT '0.3.0', 'Fórmula provisória com as competições de 2025 e 2026', TRUE, FALSE, now(),
       -- A partir de 2026 a fonte reúne Apertura e Clausura do Uruguai na competição 268.
       replace(
           jsonb_set(
               parameters_json,
               '{competitions}',
               parameters_json -> 'competitions' || '[
                 {"source": "API_FOOTBALL", "externalId": 15, "name": "FIFA: Mundial de Clubes", "strength": 1.00},
                 {"source": "API_FOOTBALL", "externalId": 1,  "name": "FIFA: Copa do Mundo",     "strength": 1.00}
               ]'::jsonb)::text,
           '"Uruguai: Apertura"',
           '"Uruguai: Primera División"')::jsonb
FROM rating_formula
WHERE version = '0.2.0';

-- Só substitui a 0.2.0: uma fórmula cadastrada pelo usuário continua ativa.
UPDATE rating_formula SET active = FALSE WHERE version = '0.2.0';
UPDATE rating_formula SET active = TRUE
WHERE version = '0.3.0' AND NOT EXISTS (SELECT 1 FROM rating_formula WHERE active);
