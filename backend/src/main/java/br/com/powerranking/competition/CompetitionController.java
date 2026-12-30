package br.com.powerranking.competition;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/competitions")
class CompetitionController {

    private final CompetitionRepository competitions;

    CompetitionController(CompetitionRepository competitions) {
        this.competitions = competitions;
    }

    @GetMapping
    List<CompetitionResponse> list() {
        return competitions.findAll(Sort.by("name")).stream().map(CompetitionResponse::from).toList();
    }
}
