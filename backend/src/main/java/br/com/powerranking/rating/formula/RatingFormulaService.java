package br.com.powerranking.rating.formula;

import br.com.powerranking.infrastructure.error.ConflictException;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RatingFormulaService {

    private final RatingFormulaRepository formulas;
    private final Clock clock;

    RatingFormulaService(RatingFormulaRepository formulas, Clock clock) {
        this.formulas = formulas;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    List<RatingFormula> list() {
        return formulas.findAllByOrderByCreatedAtDescIdDesc();
    }

    /** Cadastra uma nova versão e a torna ativa; versões anteriores e seus ratings são preservados. */
    @Transactional
    RatingFormula register(RegisterFormulaRequest request) {
        if (formulas.existsByVersion(request.version())) {
            throw new ConflictException("A versão %s da fórmula já existe".formatted(request.version()));
        }
        formulas.deactivateAll();
        return formulas.save(new RatingFormula(
                request.version(), request.name(), request.parameters(), request.provisional(), clock.instant()));
    }
}
