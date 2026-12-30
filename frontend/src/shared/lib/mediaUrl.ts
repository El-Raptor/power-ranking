const PROVIDER_MEDIA = 'https://media.api-sports.io/';

/** Troca o endereço da fonte pelo do próprio app, que guarda cada imagem após o primeiro uso. */
export function mediaUrl(url: string | null): string | null {
  return url?.startsWith(PROVIDER_MEDIA) ? `/media/${url.slice(PROVIDER_MEDIA.length)}` : url;
}
