package br.com.powerranking.rating.formula;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RatingFormulaRepository extends JpaRepository<RatingFormula, Long> {

    Optional<RatingFormula> findByActiveTrue();

    boolean existsByVersion(String version);

    List<RatingFormula> findAllByOrderByCreatedAtDescIdDesc();

    @Modifying
    @Query("update RatingFormula f set f.active = false where f.active = true")
    void deactivateAll();
}
