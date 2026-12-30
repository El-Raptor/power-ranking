package br.com.powerranking.season;

import br.com.powerranking.provider.DataSource;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SeasonRepository extends JpaRepository<Season, Long> {

    List<Season> findByCompetitionIdOrderByYearDesc(Long competitionId);

    Optional<Season> findByCompetitionSourceAndCompetitionExternalIdAndYear(
            DataSource source, long competitionExternalId, int year);

    Optional<Season> findByCompetitionIdAndYear(Long competitionId, int year);

    /** Temporadas com todos os elencos coletados. */
    @Query("select s from Season s join fetch s.competition where s.statisticsUpdatedAt is not null order by s.id")
    List<Season> findWithStatistics();

    @Query("""
            select s from Season s join fetch s.competition c
            where s.statisticsUpdatedAt is not null and c.source = :source and s.year = :year
            order by s.id
            """)
    List<Season> findWithStatistics(DataSource source, int year);

    /** Temporadas com ranking próprio: as ligas já coletadas e o ranking geral de cada ano. */
    @Query("""
            select s from Season s join fetch s.competition c
            where c.type = COMBINED or (c.type = LEAGUE and s.statisticsUpdatedAt is not null)
            order by s.id
            """)
    List<Season> findRanked();

    @Query("select count(t) from Season s join s.teams t where s.id = :seasonId")
    long countTeams(Long seasonId);
}
