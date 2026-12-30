-- LEAGUE e CUP vêm da fonte. COMBINED é o ranking geral do ano, que soma as demais e não existe na fonte.
ALTER TABLE competition ADD COLUMN type VARCHAR(20) NOT NULL DEFAULT 'LEAGUE';
ALTER TABLE competition ALTER COLUMN external_id DROP NOT NULL;
ALTER TABLE competition ADD CONSTRAINT ck_competition_external_id
    CHECK ((type = 'COMBINED') = (external_id IS NULL));
CREATE UNIQUE INDEX uk_competition_combined ON competition (source) WHERE type = 'COMBINED';

-- Algumas ligas não têm desempenho por partida na fonte: consultá-las só gastaria a cota.
ALTER TABLE season ADD COLUMN match_statistics_available BOOLEAN NOT NULL DEFAULT TRUE;
-- Nulo enquanto faltarem elencos. Só temporadas completas entram no ranking geral.
ALTER TABLE season ADD COLUMN statistics_updated_at TIMESTAMPTZ;
UPDATE season
SET statistics_updated_at = (SELECT max(calculated_at) FROM rating_run WHERE rating_run.season_id = season.id);

-- Quais temporadas cada execução considerou, e com que força, para que o resultado seja auditável.
CREATE TABLE rating_run_season (
    run_id    BIGINT           NOT NULL REFERENCES rating_run (id),
    season_id BIGINT           NOT NULL REFERENCES season (id),
    strength  DOUBLE PRECISION NOT NULL,
    PRIMARY KEY (run_id, season_id)
);
INSERT INTO rating_run_season (run_id, season_id, strength)
SELECT id, season_id, 1 FROM rating_run;

ALTER TABLE player_power_rating ADD COLUMN competition_factor DOUBLE PRECISION NOT NULL DEFAULT 1;
