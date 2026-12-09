package br.com.defensivocerto.common;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

/**
 * Limite de requisições por janela fixa, contador por chave.
 *
 * <p>Complementa o guard de backoff exponencial do módulo de autenticação em vez de
 * substituí-lo: aquele é EXPONENCIAL, certo para abuso de CREDENCIAL
 * (login/cadastro/reenvio) — o crescimento pune quem insiste.
 * Aqui o teto é CONSTANTE dentro da janela — necessário em endpoints de
 * alta frequência com uso legítimo intenso (busca autocomplete, refresh de
 * sessão), onde um crescimento exponencial puniria o usuário normal digitando
 * ou navegando em várias abas. Mecanismo aqui, sem política — cada chamador
 * decide seu próprio limite/janela.
 *
 * <p>Estado EM MEMÓRIA por instância (sem Redis até gatilho métrico).
 * {@code compute()} torna o incremento atômico — sem isso, a checagem e o
 * incremento em duas operações separadas seriam uma corrida sob concorrência
 * real.
 */
@Component
public class RequestRateLimiter {

	private record Janela(Instant inicio, int contagem) {
	}

	// Teto duro de memória: uma chave criada uma vez (ex.: "busca-ip:" de um
	// IP que nunca mais aparece) ficaria para sempre num mapa sem limite.
	static final int MAXIMO_CHAVES = 100_000;

	private final Cache<String, Janela> cache = Caffeine.newBuilder().maximumSize(MAXIMO_CHAVES).build();
	private final ConcurrentMap<String, Janela> porChave = cache.asMap();

	/**
	 * @param chave  identificador opaco (ex.: "busca-ip:x.x.x.x")
	 * @param limite máximo de requisições permitidas dentro da janela
	 * @param janela duração da janela fixa
	 * @return quanto falta para a janela virar, se o limite já foi excedido
	 */
	public Optional<Duration> aplicar(String chave, int limite, Duration janela, Instant agora) {
		AtomicReference<Janela> resultado = new AtomicReference<>();
		porChave.compute(chave, (k, atual) -> {
			boolean dentroDaJanela = atual != null
					&& Duration.between(atual.inicio(), agora).compareTo(janela) < 0;
			Instant inicio = dentroDaJanela ? atual.inicio() : agora;
			int contagem = (dentroDaJanela ? atual.contagem() : 0) + 1;
			Janela nova = new Janela(inicio, contagem);
			resultado.set(nova);
			return nova;
		});

		Janela vigente = resultado.get();
		if (vigente.contagem() <= limite) {
			return Optional.empty();
		}
		return Optional.of(Duration.between(agora, vigente.inicio().plus(janela)));
	}

	// Visibilidade de pacote: só para o teste observar o teto.
	int tamanho() {
		cache.cleanUp();
		return porChave.size();
	}
}
