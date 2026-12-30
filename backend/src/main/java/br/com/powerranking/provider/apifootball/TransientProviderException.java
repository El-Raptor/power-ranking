package br.com.powerranking.provider.apifootball;

import br.com.powerranking.provider.ProviderException;

/** Falha recuperável (timeout, 429 ou 5xx), elegível para nova tentativa. */
class TransientProviderException extends ProviderException {

    TransientProviderException(String message) {
        super(message);
    }

    TransientProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
