-- Uma temporada consolidada tem os totais recalculados a partir de todas as partidas, e não mais
-- do resumo da fonte, que pode omitir jogadores ou repetir números de quem se transferiu.
ALTER TABLE season ADD COLUMN consolidated BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE rating_run ADD COLUMN consolidated_data BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE player_match_statistics ADD COLUMN position VARCHAR(20);
