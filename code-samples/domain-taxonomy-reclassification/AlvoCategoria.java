package br.com.defensivocerto.conteudo;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import br.com.defensivocerto.agrofitclient.AgrofitRecurso;

/**
 * Categoria do ALVO de um defensivo — o que o produto controla.
 *
 * <p>A AGROFIT não expõe isso como um campo só: praga e doença vivem no recurso
 * {@code PRAGAS}, separadas lá dentro pelo campo {@code classificacao}
 * ({@code "Insetos"} / {@code "Doença"}); planta daninha vive no recurso
 * {@code PLANTAS_DANINHAS}, que não tem classificação nenhuma. Medido em
 * produção em 25/08: 669 insetos, 676 doenças, 499 daninhas.
 *
 * <p>Traduzir para categoria PRÓPRIA — em vez de repassar o texto da fonte — faz
 * duas coisas. Estabiliza o valor de máquina, que é o que torna barata a
 * navegação por categoria mais adiante; e corrige o registro: {@code "Insetos"},
 * no plural, é rótulo de lista, não de um organismo.
 */
public enum AlvoCategoria {

	INSETO_PRAGA("Inseto-praga"),
	ACARO("Ácaro"),
	CARRAPATO("Carrapato"),
	NEMATOIDE("Nematoide"),
	MOLUSCO("Molusco"),
	DIPLOPODE("Diplópode"),
	CRUSTACEO("Crustáceo"),
	DOENCA("Doença"),
	PLANTA_DANINHA("Planta daninha");

	/**
	 * Reclassificação NOSSA, por GÊNERO científico, sobrepondo a da fonte
	 * (ADR-016). O critério é o gênero porque nome comum não decide:
	 * "Meloidoginose" não contém "nemat" e é nematoide.
	 *
	 * <p>Corrige o que está medido como errado NA AGROFIT — nematoide sob
	 * {@code "Doença"} (é animal, não patógeno) e ácaro sob {@code "Insetos"}
	 * (aracnídeo, não inseto). Para quem decide manejo, o grupo biológico muda o
	 * raciocínio e o grupo de produto que se procura: acaricida não é
	 * inseticida.
	 *
	 * <p><b>Cobertura MEDIDA contra o catálogo em 29/08</b>, não escolhida de
	 * memória: os 1.345 registros de {@code PRAGAS} têm 641 gêneros distintos, e
	 * a varredura completa dessa lista achou <b>10 gêneros de nematoide (26
	 * registros)</b>, <b>22 de ácaro (44)</b> e <b>7 que não são inseto, ácaro
	 * nem doença (8)</b> — molusco, diplópode, isópode e carrapato, todos
	 * enquadrados como {@code "Insetos"} na fonte. Todos estão aqui. Refazer a
	 * medição é uma consulta ao cache, não um palpite.
	 *
	 * <p>A tabela DESATUALIZA sozinha quando a fonte adiciona alvo novo. Por
	 * isso o não reconhecido continua caindo em {@code Optional.empty()}, que o
	 * mapper trata repassando o texto cru — e agora também registra em log.
	 */
	private static final Map<String, AlvoCategoria> POR_GENERO = Map.ofEntries(
			// Nematoides — 10 gêneros, 26 registros, TODOS sob "Doença" na fonte.
			Map.entry("meloidogyne", NEMATOIDE),
			Map.entry("pratylenchus", NEMATOIDE),
			Map.entry("aphelenchoides", NEMATOIDE),
			Map.entry("helicotylenchus", NEMATOIDE),
			Map.entry("heterodera", NEMATOIDE),
			Map.entry("ditylenchus", NEMATOIDE),
			Map.entry("bursaphelenchus", NEMATOIDE),
			Map.entry("radopholus", NEMATOIDE),
			Map.entry("rotylenchulus", NEMATOIDE),
			Map.entry("tylenchulus", NEMATOIDE),

			// Ácaros — 22 gêneros, 44 registros. Um Aceria vem sob "Doença", o
			// resto sob "Insetos"; a tabela decide antes, então tanto faz.
			Map.entry("tetranychus", ACARO),
			Map.entry("eriophyes", ACARO),
			Map.entry("oligonychus", ACARO),
			Map.entry("aceria", ACARO),
			Map.entry("brevipalpus", ACARO),
			Map.entry("panonychus", ACARO),
			Map.entry("aculops", ACARO),
			Map.entry("eutetranychus", ACARO),
			Map.entry("mononychellus", ACARO),
			Map.entry("aculus", ACARO),
			Map.entry("phyllocoptruta", ACARO),
			Map.entry("polyphagotarsonemus", ACARO),
			Map.entry("raoiella", ACARO),
			Map.entry("schizotetranychus", ACARO),
			Map.entry("steneotarsonemus", ACARO),
			Map.entry("tenuipalpus", ACARO),
			Map.entry("dichopelmus", ACARO),
			Map.entry("allonychus", ACARO),
			Map.entry("bryobia", ACARO),
			Map.entry("colomerus", ACARO),
			Map.entry("dolichotetranychus", ACARO),
			Map.entry("tegolophus", ACARO),

			// NÃO-INSETOS sob "Insetos" — 8 registros medidos. O produto que os
			// controla também não é inseticida: lesma e caramujo pedem
			// molusquicida, carrapato pede carrapaticida. Categoria errada aqui
			// não é imprecisão de rótulo, é indicação errada de produto.
			Map.entry("helix", MOLUSCO), // caracol
			Map.entry("pomacea", MOLUSCO), // caramujo
			Map.entry("phyllocaulis", MOLUSCO), // lesma
			Map.entry("vaginula", MOLUSCO), // lesma
			Map.entry("julus", DIPLOPODE), // piolho-de-cobra
			Map.entry("porcellio", CRUSTACEO), // tatuzinho-de-jardim
			// Carrapato é Acari, a MESMA classe dos ácaros — e ainda assim
			// categoria própria. "Ácaro" para um Rhipicephalus seria
			// taxonomicamente defensável e praticamente errado para quem
			// procura carrapaticida.
			Map.entry("rhipicephalus", CARRAPATO),

			// GRAFIA ERRADA NA FONTE. A tabela casa por string exata, então sem
			// a variante o registro escapa — e o dado errado não deixa de
			// existir só porque a causa é typo alheio. Se a AGROFIT corrigir, a
			// entrada vira inofensiva: deixa de casar e ninguém perde nada.
			Map.entry("meloiidogyne", NEMATOIDE), // i duplicado, e sob "Insetos"
			Map.entry("olygonychus", ACARO), // Oligonychus
			Map.entry("poliphagotarsonemus", ACARO)); // Polyphagotarsonemus

	private final String rotulo;

	AlvoCategoria(String rotulo) {
		this.rotulo = rotulo;
	}

	public String rotulo() {
		return rotulo;
	}

	/**
	 * Categoria do item, ou vazio quando a fonte não permite decidir.
	 *
	 * <p>Hoje a AGROFIT emite exatamente DOIS valores em {@code classificacao}
	 * ({@code "Insetos"} e {@code "Doença"}), então o vazio é guarda para o
	 * futuro, não caso corrente. Ele existe porque **categoria errada é pior que
	 * categoria ausente**: some da tela sem avisar quem lê, enquanto o vazio faz
	 * o mapper repassar o texto cru da fonte.
	 *
	 * <p>Precedência: <strong>recurso → tabela nossa por gênero → classificação
	 * da fonte → vazio</strong>. A tabela vem antes da fonte de propósito: o caso
	 * que ela existe para resolver é justamente aquele em que a fonte afirma algo
	 * errado com convicção (ver {@link #POR_GENERO}).
	 *
	 * <p>O que ela NÃO faz: descobrir ácaro ou nematoide de gênero que não está
	 * na tabela. Esses continuam saindo com a categoria da fonte — errada, como
	 * antes. Corrigir o conhecido é ganho real; fingir cobertura total seria
	 * pior que a omissão.
	 */
	public static Optional<AlvoCategoria> de(AgrofitRecurso recurso, String classificacaoAgrofit,
			String nomeCientifico) {
		// O RECURSO vence tudo: daninha é daninha por onde veio, e nenhum gênero
		// a reclassifica.
		if (recurso == AgrofitRecurso.PLANTAS_DANINHAS) {
			return Optional.of(PLANTA_DANINHA);
		}
		if (recurso != AgrofitRecurso.PRAGAS) {
			return Optional.empty();
		}
		// A tabela NOSSA vence a fonte — é o ponto todo dela. Vem antes da
		// classificação porque o caso que ela existe para resolver é justamente
		// aquele em que a fonte afirma algo errado com convicção.
		Optional<AlvoCategoria> porGenero = porGenero(nomeCientifico);
		if (porGenero.isPresent()) {
			return porGenero;
		}
		if (classificacaoAgrofit == null) {
			return Optional.empty();
		}
		String normalizada = classificacaoAgrofit.trim().toLowerCase(Locale.ROOT);
		if (normalizada.startsWith("doen")) {
			return Optional.of(DOENCA);
		}
		if (normalizada.startsWith("inseto")) {
			return Optional.of(INSETO_PRAGA);
		}
		return Optional.empty();
	}

	/**
	 * Gênero é a PRIMEIRA palavra do nome científico, pela convenção binomial de
	 * Lineu ({@code Meloidogyne incognita}). Registro só com o gênero, sem
	 * epíteto, existe na fonte e continua decidindo.
	 */
	private static Optional<AlvoCategoria> porGenero(String nomeCientifico) {
		if (nomeCientifico == null || nomeCientifico.isBlank()) {
			return Optional.empty();
		}
		String genero = nomeCientifico.trim().split("\\s+")[0].toLowerCase(Locale.ROOT);
		return Optional.ofNullable(POR_GENERO.get(genero));
	}
}
