package br.com.loteria.ia.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.enums.OrdenacaoDezenaLotofacilEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO;
import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO.ClusterDTO;
import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO.FaixaDTO;
import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO.FrequenciaDezenaDTO;
import br.com.loteria.ia.service.local.AgrupamentoPadroesLotofacilServiceLocal;
import br.com.loteria.service.local.DezenaSorteioLotofacilServiceLocal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smile.clustering.KMeans;

@Service
@Transactional(readOnly = true)
public class AgrupamentoPadroesLotofacilService implements AgrupamentoPadroesLotofacilServiceLocal {

	private static final int TOTAL_DEZENAS = 25;
	private static final int DEZENAS_POR_CONCURSO = 15;
	private static final int LIMITE_CONCURSOS = 5000;
	private static final int MINIMO_CONCURSOS = 30;
	private static final int MINIMO_CLUSTERS = 2;
	private static final int MAXIMO_CLUSTERS = 8;
	private static final int MAXIMO_EXEMPLOS = 10;
	private static final int MAXIMO_CONCURSOS_REPRESENTATIVOS = 5;
	private static final int QUANTIDADE_FAIXAS = 5;
	private static final int QUANTIDADE_ATRIBUTOS = 4 + QUANTIDADE_FAIXAS;
	private static final Set<Integer> PRIMOS = Set.of(2, 3, 5, 7, 11, 13, 17, 19, 23);
	private static final String[] NOMES_FAIXAS = { "01-05", "06-10", "11-15", "16-20", "21-25" };

	private final DezenaSorteioLotofacilServiceLocal dezenasService;

	public AgrupamentoPadroesLotofacilService(DezenaSorteioLotofacilServiceLocal dezenasService) {
		this.dezenasService = dezenasService;
	}

	@Override
	public AgrupamentoPadroesLotofacilDTO agrupar(
			Integer concursoDe, Integer concursoAte, Integer quantidadeClusters) {
		validarParametros(concursoDe, concursoAte, quantidadeClusters);
		List<DezenaSorteioLotofacilDTO> dados = dezenasService.buscarDezenas(null,
				concursoDe.shortValue(), concursoAte.shortValue(), null, null,
				OrdenacaoDezenaLotofacilEnum.ASCENDENTE);
		Map<Integer, Set<Integer>> dezenasPorConcurso = organizarResultados(concursoDe, concursoAte, dados);
		List<ConcursoPadrao> concursos = criarPadroes(dezenasPorConcurso);

		if (concursos.size() < MINIMO_CONCURSOS || concursos.size() < quantidadeClusters) {
			throw new LoteriaException("São necessários pelo menos " + MINIMO_CONCURSOS
					+ " concursos completos no período para agrupar os padrões.",
					HttpErrorStatusEnum.BAD_REQUEST);
		}

		Set<String> padroesDistintos = concursos.stream()
				.map(concurso -> Arrays.toString(concurso.atributos()))
				.collect(Collectors.toCollection(HashSet::new));
		if (padroesDistintos.size() < quantidadeClusters) {
			throw new LoteriaException("O período não contém padrões distintos suficientes para formar "
					+ quantidadeClusters + " grupos.", HttpErrorStatusEnum.BAD_REQUEST);
		}

		double[][] atributos = concursos.stream()
				.map(ConcursoPadrao::atributos)
				.toArray(double[][]::new);
		KMeans modelo = KMeans.fit(atributos, quantidadeClusters, 100, 1E-4);
		return montarResultado(concursoDe, concursoAte, quantidadeClusters, concursos, dezenasPorConcurso, modelo);
	}

	private void validarParametros(Integer concursoDe, Integer concursoAte, Integer quantidadeClusters) {
		if (concursoDe == null || concursoAte == null
				|| concursoDe < 1 || concursoAte < concursoDe || concursoAte > Short.MAX_VALUE) {
			throw new LoteriaException("Informe uma faixa válida entre 1 e " + Short.MAX_VALUE + ".",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
		long quantidadeConcursos = (long) concursoAte - concursoDe + 1;
		if (quantidadeConcursos > LIMITE_CONCURSOS) {
			throw new LoteriaException("A análise aceita até " + LIMITE_CONCURSOS + " concursos por período.",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
		if (quantidadeClusters == null || quantidadeClusters < MINIMO_CLUSTERS
				|| quantidadeClusters > MAXIMO_CLUSTERS) {
			throw new LoteriaException("Escolha entre " + MINIMO_CLUSTERS + " e "
					+ MAXIMO_CLUSTERS + " grupos.", HttpErrorStatusEnum.BAD_REQUEST);
		}
		if (quantidadeConcursos < MINIMO_CONCURSOS) {
			throw new LoteriaException("Informe ao menos " + MINIMO_CONCURSOS
					+ " concursos no período.", HttpErrorStatusEnum.BAD_REQUEST);
		}
	}

	private Map<Integer, Set<Integer>> organizarResultados(
			Integer concursoDe, Integer concursoAte, List<DezenaSorteioLotofacilDTO> dados) {
		Map<Integer, Set<Integer>> dezenasPorConcurso = new TreeMap<>();
		if (dados != null) {
			for (DezenaSorteioLotofacilDTO item : dados) {
				if (item == null || item.getNumeroConcurso() == null || item.getDezena() == null) {
					throw new LoteriaException("A base contém dezenas incompletas no período.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
				int numeroConcurso = item.getNumeroConcurso().intValue();
				int dezena = item.getDezena().intValue();
				if (numeroConcurso < concursoDe || numeroConcurso > concursoAte
						|| dezena < 1 || dezena > TOTAL_DEZENAS) {
					throw new LoteriaException("A base contém dados inválidos no período.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
				Set<Integer> dezenas = dezenasPorConcurso.computeIfAbsent(numeroConcurso, ignored -> new TreeSet<>());
				if (!dezenas.add(dezena)) {
					throw new LoteriaException("O concurso " + numeroConcurso + " possui dezenas duplicadas.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
			}
		}
		if (dezenasPorConcurso.isEmpty()) {
			throw new LoteriaException("Nenhum resultado foi encontrado nessa faixa.",
					HttpErrorStatusEnum.NOT_FOUND);
		}
		dezenasPorConcurso.forEach((numero, dezenas) -> {
			if (dezenas.size() != DEZENAS_POR_CONCURSO) {
				throw new LoteriaException("O concurso " + numero
						+ " não possui exatamente 15 dezenas.",
						HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
			}
		});
		return dezenasPorConcurso;
	}

	private List<ConcursoPadrao> criarPadroes(Map<Integer, Set<Integer>> dezenasPorConcurso) {
		List<ConcursoPadrao> concursos = new ArrayList<>();
		for (Map.Entry<Integer, Set<Integer>> entrada : dezenasPorConcurso.entrySet()) {
			int soma = 0;
			int impares = 0;
			int consecutivos = 0;
			int primos = 0;
			int[] distribuicaoFaixas = new int[QUANTIDADE_FAIXAS];
			int anterior = -1;

			for (int dezena : entrada.getValue()) {
				soma += dezena;
				if (dezena % 2 != 0) {
					impares++;
				}
				if (PRIMOS.contains(dezena)) {
					primos++;
				}
				if (anterior > 0 && dezena - anterior == 1) {
					consecutivos++;
				}
				distribuicaoFaixas[(dezena - 1) / 5]++;
				anterior = dezena;
			}

			double[] atributos = new double[QUANTIDADE_ATRIBUTOS];
			atributos[0] = impares / (double) DEZENAS_POR_CONCURSO;
			atributos[1] = (soma - 120) / 150.0;
			atributos[2] = consecutivos / 14.0;
			atributos[3] = primos / (double) PRIMOS.size();
			for (int faixa = 0; faixa < QUANTIDADE_FAIXAS; faixa++) {
				atributos[4 + faixa] = distribuicaoFaixas[faixa] / 5.0;
			}
			concursos.add(new ConcursoPadrao(entrada.getKey(), soma, impares,
					consecutivos, primos, distribuicaoFaixas, atributos, entrada.getValue()));
		}
		return concursos;
	}

	private AgrupamentoPadroesLotofacilDTO montarResultado(
			Integer concursoDe,
			Integer concursoAte,
			Integer quantidadeClusters,
			List<ConcursoPadrao> concursos,
			Map<Integer, Set<Integer>> dezenasPorConcurso,
			KMeans modelo) {
		List<GrupoCalculado> grupos = IntStream.range(0, quantidadeClusters)
				.mapToObj(indice -> new GrupoCalculado(modelo.centroids[indice]))
				.collect(Collectors.toCollection(ArrayList::new));
		for (ConcursoPadrao concurso : concursos) {
			int indiceGrupo = modelo.predict(concurso.atributos());
			if (indiceGrupo < 0 || indiceGrupo >= grupos.size()) {
				throw new LoteriaException("O modelo SMILE produziu um grupo inválido.",
						HttpErrorStatusEnum.INTERNAL_ERROR);
			}
			grupos.get(indiceGrupo).concursos().add(concurso);
		}
		if (grupos.stream().anyMatch(grupo -> grupo.concursos().isEmpty())) {
			throw new LoteriaException("O modelo SMILE não conseguiu formar todos os grupos solicitados.",
					HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
		}
		grupos.sort(Comparator.comparingInt((GrupoCalculado grupo) -> grupo.concursos().size()).reversed()
				.thenComparingDouble(this::calcularSomaMedia));

		List<ClusterDTO> clusters = new ArrayList<>();
		for (int indice = 0; indice < grupos.size(); indice++) {
			clusters.add(criarCluster(indice + 1, grupos.get(indice), concursos.size()));
		}

		List<Integer> exemplosAusentes = new ArrayList<>();
		int totalAusentes = 0;
		for (int numero = concursoDe; numero <= concursoAte; numero++) {
			if (!dezenasPorConcurso.containsKey(numero)) {
				totalAusentes++;
				if (exemplosAusentes.size() < MAXIMO_EXEMPLOS) {
					exemplosAusentes.add(numero);
				}
			}
		}

		AgrupamentoPadroesLotofacilDTO resultado = new AgrupamentoPadroesLotofacilDTO();
		resultado.setConcursoDe(concursoDe);
		resultado.setConcursoAte(concursoAte);
		resultado.setTotalConcursos(concursos.size());
		resultado.setConcursosAusentes(totalAusentes);
		resultado.setQuantidadeClusters(clusters.size());
		resultado.setExemplosConcursosAusentes(exemplosAusentes);
		resultado.setClusters(clusters);
		return resultado;
	}

	private ClusterDTO criarCluster(int numeroGrupo, GrupoCalculado grupo, int totalConcursos) {
		List<ConcursoPadrao> concursos = grupo.concursos();
		double divisor = concursos.size();
		double somaMedia = concursos.stream().mapToInt(ConcursoPadrao::soma).average().orElse(0);
		double imparesMedia = concursos.stream().mapToInt(ConcursoPadrao::impares).average().orElse(0);
		double consecutivosMedia = concursos.stream().mapToInt(ConcursoPadrao::consecutivos).average().orElse(0);
		double primosMedia = concursos.stream().mapToInt(ConcursoPadrao::primos).average().orElse(0);

		List<FaixaDTO> distribuicaoFaixas = IntStream.range(0, QUANTIDADE_FAIXAS)
				.mapToObj(faixa -> {
					double media = concursos.stream()
							.mapToInt(concurso -> concurso.distribuicaoFaixas()[faixa])
							.average().orElse(0);
					FaixaDTO item = new FaixaDTO();
					item.setFaixa(NOMES_FAIXAS[faixa]);
					item.setMediaDezenas(media);
					return item;
				})
				.collect(Collectors.toList());

		List<FrequenciaDezenaDTO> dezenasFrequentes = IntStream.rangeClosed(1, TOTAL_DEZENAS)
				.mapToObj(dezena -> {
					long ocorrencias = concursos.stream()
							.filter(concurso -> concurso.dezenas().contains(dezena))
							.count();
					FrequenciaDezenaDTO item = new FrequenciaDezenaDTO();
					item.setDezena(dezena);
					item.setPercentual(ocorrencias / divisor * 100);
					return item;
				})
				.sorted(Comparator.comparingDouble(FrequenciaDezenaDTO::getPercentual).reversed()
						.thenComparingInt(FrequenciaDezenaDTO::getDezena))
				.collect(Collectors.toList());

		List<Integer> concursosRepresentativos = concursos.stream()
				.sorted(Comparator.comparingDouble(concurso ->
						distanciaQuadratica(concurso.atributos(), grupo.centroide())))
				.limit(MAXIMO_CONCURSOS_REPRESENTATIVOS)
				.map(ConcursoPadrao::numero)
				.collect(Collectors.toList());

		ClusterDTO cluster = new ClusterDTO();
		cluster.setGrupo(numeroGrupo);
		cluster.setTotalConcursos(concursos.size());
		cluster.setPercentualConcursos(divisor / totalConcursos * 100);
		cluster.setSomaMedia(somaMedia);
		cluster.setImparesMedia(imparesMedia);
		cluster.setConsecutivosMedia(consecutivosMedia);
		cluster.setPrimosMedia(primosMedia);
		cluster.setDistribuicaoFaixas(distribuicaoFaixas);
		cluster.setDezenasFrequentes(dezenasFrequentes);
		cluster.setConcursosRepresentativos(concursosRepresentativos);
		return cluster;
	}

	private double calcularSomaMedia(GrupoCalculado grupo) {
		return grupo.concursos().stream().mapToInt(ConcursoPadrao::soma).average().orElse(0);
	}

	private double distanciaQuadratica(double[] atributos, double[] centroide) {
		double distancia = 0;
		for (int indice = 0; indice < atributos.length; indice++) {
			double diferenca = atributos[indice] - centroide[indice];
			distancia += diferenca * diferenca;
		}
		return distancia;
	}

	private record ConcursoPadrao(
			int numero,
			int soma,
			int impares,
			int consecutivos,
			int primos,
			int[] distribuicaoFaixas,
			double[] atributos,
			Set<Integer> dezenas) {
	}

	private record GrupoCalculado(double[] centroide, List<ConcursoPadrao> concursos) {
		private GrupoCalculado(double[] centroide) {
			this(centroide, new ArrayList<>());
		}
	}
}
