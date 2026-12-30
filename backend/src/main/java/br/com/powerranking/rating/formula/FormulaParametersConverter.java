package br.com.powerranking.rating.formula;

import br.com.powerranking.rating.engine.FormulaParameters;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.databind.json.JsonMapper;

@Converter
class FormulaParametersConverter implements AttributeConverter<FormulaParameters, String> {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    @Override
    public String convertToDatabaseColumn(FormulaParameters parameters) {
        return MAPPER.writeValueAsString(parameters);
    }

    @Override
    public FormulaParameters convertToEntityAttribute(String json) {
        return MAPPER.readValue(json, FormulaParameters.class);
    }
}
