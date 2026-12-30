package br.com.powerranking.rating.formula;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/formulas")
class FormulaController {

    private final RatingFormulaService formulas;

    FormulaController(RatingFormulaService formulas) {
        this.formulas = formulas;
    }

    @GetMapping
    List<FormulaResponse> list() {
        return formulas.list().stream().map(FormulaResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    FormulaResponse register(@Valid @RequestBody RegisterFormulaRequest request) {
        return FormulaResponse.from(formulas.register(request));
    }
}
