package br.com.powerranking.provider;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Localiza o provedor habilitado para cada fonte. */
@Component
public class ProviderRegistry {

    private final Map<DataSource, FootballDataProvider> providers = new EnumMap<>(DataSource.class);

    ProviderRegistry(List<FootballDataProvider> availableProviders) {
        availableProviders.forEach(provider -> providers.put(provider.source(), provider));
    }

    public Optional<FootballDataProvider> find(DataSource source) {
        return Optional.ofNullable(providers.get(source));
    }
}
