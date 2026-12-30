package br.com.powerranking.provider.apifootball;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import tools.jackson.databind.JsonNode;

/** Formato bruto das respostas da API-Football (v3). Não deve vazar deste pacote. */
final class ApiFootballDtos {

    private ApiFootballDtos() {
    }

    /** {@code errors} é uma lista vazia em caso de sucesso e um objeto em caso de erro. */
    record Envelope<T>(JsonNode errors, Paging paging, List<T> response) {

        int totalPages() {
            return paging == null ? 1 : paging.total();
        }
    }

    record Paging(int current, int total) {
    }

    record LeagueItem(League league, Country country, List<LeagueSeason> seasons) {
    }

    record League(long id, String name, String type, String logo) {
    }

    record Country(String name) {
    }

    record LeagueSeason(int year, LocalDate start, LocalDate end, Coverage coverage) {
    }

    record Coverage(FixtureCoverage fixtures) {
    }

    record FixtureCoverage(@JsonProperty("statistics_players") boolean playerStatistics) {
    }

    record TeamItem(Team team) {
    }

    record Team(long id, String name, String country, String logo) {
    }

    record FixtureItem(Fixture fixture, FixtureLeague league, FixtureTeams teams, Score goals) {
    }

    record Fixture(long id, OffsetDateTime date, FixtureStatus status) {
    }

    record FixtureStatus(@JsonProperty("short") String shortName) {
    }

    record FixtureLeague(String round) {
    }

    record FixtureTeams(Team home, Team away) {
    }

    record Score(Integer home, Integer away) {
    }

    record PlayerItem(Profile player, List<Statistics> statistics) {
    }

    record Profile(long id, String name, Birth birth, String nationality, String height, String photo) {
    }

    record Birth(LocalDate date) {
    }

    record FixturePlayersItem(Team team, List<PlayerItem> players) {
    }

    record Statistics(
            Team team,
            Games games,
            Shots shots,
            Goals goals,
            Passes passes,
            Tackles tackles,
            Duels duels,
            Dribbles dribbles,
            Fouls fouls,
            Cards cards) {
    }

    /** "appearences" é a grafia usada pela própria API. */
    record Games(Integer appearences, Integer minutes, String position, Double rating) {
    }

    record Shots(Integer total, Integer on) {
    }

    record Goals(Integer total, Integer conceded, Integer assists, Integer saves) {
    }

    record Passes(Integer total, Integer key) {
    }

    record Tackles(Integer total, Integer blocks, Integer interceptions) {
    }

    record Duels(Integer total, Integer won) {
    }

    record Dribbles(Integer attempts, Integer success) {
    }

    record Fouls(Integer drawn, Integer committed) {
    }

    record Cards(Integer yellow, Integer red) {
    }
}
