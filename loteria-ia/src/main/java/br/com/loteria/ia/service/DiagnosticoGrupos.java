package br.com.loteria.ia.service;

import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO.Qualidade;
import java.util.Arrays;
import java.util.Random;
import smile.clustering.KMeans;

record DiagnosticoGrupos(KMeans modelo, Qualidade qualidade) {
    static DiagnosticoGrupos ajustar(double[][] x, int k) {
        KMeans[] modelos = new KMeans[3];
        int melhor = 0;
        for (int i = 0; i < modelos.length; i++) {
            modelos[i] = ajustarLloyd(x, k, new Random(AvaliacaoTemporal.SEMENTE + i));
            if (modelos[i].distortion < modelos[melhor].distortion) melhor = i;
        }
        KMeans escolhido = modelos[melhor];
        int n = Math.min(x.length, 200);
        double silhueta = 0;
        long pares = 0, iguais = 0;
        for (int a = 0; a < n; a++) {
            int i = a * x.length / n;
            int grupo = escolhido.y[i];
            double[] distancias = new double[k];
            int[] contagens = new int[k];
            for (int j = 0; j < x.length; j++) {
                if (j == i) continue;
                int g = escolhido.y[j];
                distancias[g] += Math.sqrt(distancia(x[i], x[j]));
                contagens[g]++;
                for (var modelo : modelos) {
                    if (modelo == escolhido) continue;
                    pares++;
                    if ((modelo.y[i] == modelo.y[j]) == (grupo == g)) iguais++;
                }
            }
            if (contagens[grupo] == 0) continue;
            double intra = distancias[grupo] / contagens[grupo], inter = Double.POSITIVE_INFINITY;
            for (int g = 0; g < k; g++) {
                if (g != grupo && contagens[g] > 0) inter = Math.min(inter, distancias[g] / contagens[g]);
            }
            if (Math.max(intra, inter) > 0) silhueta += (inter - intra) / Math.max(intra, inter);
        }
        double[] media = new double[x[0].length], variancia = new double[5];
        for (var linha : x) for (int j = 0; j < media.length; j++) media[j] += linha[j] / x.length;
        for (var linha : x) for (int j = 0; j < media.length; j++) {
            variancia[Math.min(4, j)] += Math.pow(linha[j] - media[j], 2) / x.length;
        }
        return new DiagnosticoGrupos(escolhido, new Qualidade(silhueta / n, (double) iguais / pares, n, variancia));
    }

    // Inicialização k-means++ com gerador local. A ordem dos concursos define os desempates.
    private static KMeans ajustarLloyd(double[][] x, int k, Random rng) {
        double[][] centros = new double[k][];
        double[] dist = new double[x.length];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        centros[0] = x[rng.nextInt(x.length)].clone();
        for (int g = 1; g < k; g++) {
            double soma = 0;
            for (int i = 0; i < x.length; i++) {
                dist[i] = Math.min(dist[i], distancia(x[i], centros[g - 1]));
                soma += dist[i];
            }
            double alvo = rng.nextDouble() * soma;
            int indice = 0;
            while (indice < x.length - 1 && (alvo -= dist[indice]) >= 0) indice++;
            centros[g] = x[indice].clone();
        }
        int[] y = new int[x.length];
        Arrays.fill(y, -1);
        double custo = 0;
        for (int iteracao = 0; iteracao <= 100; iteracao++) {
            int[] n = new int[k];
            double[][] somas = new double[k][x[0].length];
            boolean mudou = false;
            custo = 0;
            for (int i = 0; i < x.length; i++) {
                int grupo = 0;
                double menor = distancia(x[i], centros[0]);
                for (int g = 1; g < k; g++) {
                    double d = distancia(x[i], centros[g]);
                    if (d < menor) { menor = d; grupo = g; }
                }
                mudou |= y[i] != grupo;
                y[i] = grupo;
                n[grupo]++;
                custo += menor;
                for (int j = 0; j < x[i].length; j++) somas[grupo][j] += x[i][j];
            }
            if (!mudou || iteracao == 100) break;
            for (int g = 0; g < k; g++) {
                if (n[g] == 0) continue;
                for (int j = 0; j < centros[g].length; j++) centros[g][j] = somas[g][j] / n[g];
            }
        }
        return new KMeans(custo, centros, y);
    }

    private static double distancia(double[] x, double[] y) {
        double d = 0;
        for (int j = 0; j < x.length; j++) d += (x[j] - y[j]) * (x[j] - y[j]);
        return d;
    }
}
