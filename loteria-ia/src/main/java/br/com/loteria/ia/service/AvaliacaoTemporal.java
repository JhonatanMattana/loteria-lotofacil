package br.com.loteria.ia.service;

import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.IntStream;

final class AvaliacaoTemporal {
    static final long SEMENTE = 20261217L;
    static final String VERSAO = "lf-2.0-smile-3.1.0";
    static final String PARAMETROS = "Janelas 10/30/50, atraso até 50, dezena/25. Logística binomial Smile. "
            + "RF 100 árvores, mtry 2, Gini, profundidade 20, 100 nós, folha 5, amostra 0.7. "
            + "Frequência 50 suavizada com 10 observações a 0,60. Um jogo por estratégia e concurso. "
            + "Três blocos progressivos após o corte de 70%. Último bloco reservado.";
    private static final String[] NOMES = {"Logística", "Random Forest", "Frequência 50", "Uniforme"};
    private final List<Previsao> previsoes = new ArrayList<>();
    private final List<boolean[]> reais = new ArrayList<>();

    static String hash(boolean[][] presencas) {
        try {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            for (boolean[] linha : presencas) for (boolean valor : linha) hash.update((byte) (valor ? 1 : 0));
            return HexFormat.of().formatHex(hash.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    void registrar(int numero, int treinoAte, double[][] probabilidades, boolean[] real) {
        for (int m = 0; m < NOMES.length; m++) {
            double[] p = probabilidades[m];
            for (double valor : p) {
                if (!Double.isFinite(valor) || valor < 0 || valor > 1) throw new IllegalStateException("Probabilidade inválida");
            }
            List<Integer> ordem = new ArrayList<>(IntStream.range(0, 25).boxed().toList());
            if (m == 3) Collections.shuffle(ordem, new Random(SEMENTE + numero));
            else ordem.sort(Comparator.<Integer>comparingDouble(i -> p[i]).reversed().thenComparingInt(i -> i));
            int[] jogo = ordem.stream().limit(15).mapToInt(i -> i + 1).sorted().toArray();
            int acertos = (int) Arrays.stream(jogo).filter(d -> real[d - 1]).count();
            previsoes.add(new Previsao(numero, treinoAte, NOMES[m], p, jogo, acertos));
        }
        reais.add(real);
    }

    List<Previsao> previsoes() { return List.copyOf(previsoes); }

    List<Desempenho> resumo(int inicio, int fim) {
        return IntStream.range(0, NOMES.length).mapToObj(m -> resumir(m, inicio, fim)).toList();
    }

    private Desempenho resumir(int m, int inicio, int fim) {
        int n = fim - inicio;
        int[] histograma = new int[16], contagem = new int[10], observados = new int[10];
        double[] somaFaixa = new double[10], diferencas = new double[n];
        double brier = 0, perda = 0, soma = 0, acertos = 0, onze = 0;
        for (int i = inicio; i < fim; i++) {
            int base = i * NOMES.length;
            Previsao linha = previsoes.get(base + m);
            diferencas[i - inicio] = linha.acertos() - previsoes.get(base + 3).acertos();
            histograma[linha.acertos()]++;
            acertos += linha.acertos();
            if (linha.acertos() >= 11) onze++;
            for (int d = 0; d < 25; d++) {
                double p = linha.probabilidades()[d];
                int y = reais.get(i)[d] ? 1 : 0;
                soma += p;
                brier += (p - y) * (p - y);
                perda -= Math.log(Math.max(1e-15, y == 1 ? p : 1 - p));
                int faixa = Math.min(9, (int) (p * 10));
                somaFaixa[faixa] += p;
                observados[faixa] += y;
                contagem[faixa]++;
            }
        }
        var calibracao = new FaixaCalibracao[10];
        for (int f = 0; f < 10; f++) {
            double divisor = Math.max(1, contagem[f]);
            calibracao[f] = new FaixaCalibracao(contagem[f], somaFaixa[f] / divisor, observados[f] / divisor);
        }
        double[] limites = intervaloPareado(diferencas);
        return new Desempenho(NOMES[m], n, acertos / n, acertos / (15 * n), onze * 100 / n,
                histograma, brier / (25 * n), perda / (25 * n), soma / n, calibracao,
                Arrays.stream(diferencas).average().orElseThrow(), limites[0], limites[1]);
    }

    // Bootstrap circular por blocos. Cada diferença reúne duas apostas do mesmo sorteio.
    private static double[] intervaloPareado(double[] valores) {
        var rng = new Random(SEMENTE);
        int bloco = (int) Math.ceil(Math.cbrt(valores.length));
        double[] medias = new double[1000];
        for (int b = 0; b < medias.length; b++) {
            int inicio = 0;
            for (int i = 0; i < valores.length; i++) {
                if (i % bloco == 0) inicio = rng.nextInt(valores.length);
                medias[b] += valores[(inicio + i % bloco) % valores.length];
            }
            medias[b] /= valores.length;
        }
        Arrays.sort(medias);
        return new double[]{medias[24], medias[974]};
    }
}
