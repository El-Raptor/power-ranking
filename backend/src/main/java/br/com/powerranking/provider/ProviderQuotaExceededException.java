package br.com.powerranking.provider;

/** Cota diária esgotada: insistir não resolve, a coleta deve parar e continuar em outro momento. */
public class ProviderQuotaExceededException extends ProviderException {

    public ProviderQuotaExceededException(String message) {
        super(message);
    }
}
