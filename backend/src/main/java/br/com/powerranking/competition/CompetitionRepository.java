package br.com.powerranking.competition;

import br.com.powerranking.provider.DataSource;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetitionRepository extends JpaRepository<Competition, Long> {

    Optional<Competition> findBySourceAndExternalId(DataSource source, long externalId);

    Optional<Competition> findBySourceAndType(DataSource source, CompetitionType type);
}
