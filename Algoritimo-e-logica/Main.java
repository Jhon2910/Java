import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {

    static List<Integer>[] grafo;
    static List<Integer>[] reverso;
    static boolean[] visitado;
    static List<Integer> ordemFinalizacao;

    // Primeira DFS: registra a ordem de finalizacao dos nos
    static void dfs1(int atual) {
        visitado[atual] = true;

        for (int i = 0; i < grafo[atual].size(); i++) {
            int vizinho = grafo[atual].get(i);
            if (!visitado[vizinho]) {
                dfs1(vizinho);
            }
        }

        ordemFinalizacao.add(atual);
    }

    // Segunda DFS no grafo reverso: coleta os nos de um componente conexo
    static void dfs2(int atual, List<Integer> componente) {
        visitado[atual] = true;
        componente.add(atual);

        for (int i = 0; i < reverso[atual].size(); i++) {
            int vizinho = reverso[atual].get(i);
            if (!visitado[vizinho]) {
                dfs2(vizinho, componente);
            }
        }
    }

    // Extrai o numero apos 'P' ou 'R' (ex.: "P12" -> 12)
    static int extrairNumero(String rotulo) {
        return Integer.parseInt(rotulo.substring(1));
    }

    // Adiciona aresta direcionada origem -> destino (e inversa em reverso)
    static void adicionarAresta(int origem, int destino) {
        grafo[origem].add(destino);
        reverso[destino].add(origem);
    }

    // Encontra o menor indice numerico de processo dentro de um componente
    static int menorProcessoDoComponente(List<Integer> componente, int numProcessos) {
        int menor = Integer.MAX_VALUE;

        for (int i = 0; i < componente.size(); i++) {
            int no = componente.get(i);
            if (no < numProcessos) {
                int idProcesso = no + 1;
                if (idProcesso < menor) {
                    menor = idProcesso;
                }
            }
        }

        return menor;
    }

    // Processa as linhas de um arquivo de entrada e retorna o texto de saida
    @SuppressWarnings("unchecked")
    static String resolverImpasses(List<String> linhas) throws Exception {
        if (linhas.isEmpty()) {
            throw new Exception("Arquivo de entrada vazio.");
        }

        String[] cabecalho = linhas.get(0).split("\\s+");
        if (cabecalho.length < 2) {
            throw new Exception("Cabecalho invalido. Esperado: p r");
        }

        int p = Integer.parseInt(cabecalho[0]);
        int r = Integer.parseInt(cabecalho[1]);

        if (p < 1 || p > 1024 || r < 1 || r > 1024) {
            throw new Exception("Valores de p e r devem estar entre 1 e 1024.");
        }

        int esperadoLinhas = 1 + (p * 2);
        if (linhas.size() < esperadoLinhas) {
            throw new Exception("Quantidade de linhas insuficiente para " + p + " processos.");
        }

        // Nos de 0 a p - 1 representam P1..Pp
        // Nos de p a p + r - 1 representam R1..Rr
        int totalNos = p + r;
        grafo = (List<Integer>[]) new ArrayList[totalNos];
        reverso = (List<Integer>[]) new ArrayList[totalNos];

        for (int i = 0; i < totalNos; i++) {
            grafo[i] = new ArrayList<>();
            reverso[i] = new ArrayList<>();
        }

        for (int i = 0; i < p; i++) {
            String[] linhaAlocados = linhas.get(1 + i * 2).split("\\s+");
            String[] linhaRequisitados = linhas.get(2 + i * 2).split("\\s+");

            String nomeProcAloc = linhaAlocados[0];
            String nomeProcReq = linhaRequisitados[0];

            if (!nomeProcAloc.startsWith("P") || !nomeProcReq.startsWith("P")) {
                throw new Exception("Nome de processo invalido na dupla do processo " + (i + 1));
            }

            int idProcesso = extrairNumero(nomeProcAloc);
            if (idProcesso < 1 || idProcesso > p || extrairNumero(nomeProcReq) != idProcesso) {
                throw new Exception("Inconsistencia no numero do processo na dupla " + (i + 1));
            }

            int noProcesso = idProcesso - 1;

            // Recurso alocado ao processo: aresta Recurso -> Processo
            for (int j = 1; j < linhaAlocados.length; j++) {
                String rotuloRecurso = linhaAlocados[j];
                if (!rotuloRecurso.startsWith("R")) {
                    throw new Exception("Recurso invalido: " + rotuloRecurso);
                }

                int idRecurso = extrairNumero(rotuloRecurso);
                if (idRecurso < 1 || idRecurso > r) {
                    throw new Exception("Numero de recurso fora do intervalo: " + rotuloRecurso);
                }

                int noRecurso = p + idRecurso - 1;
                adicionarAresta(noRecurso, noProcesso);
            }

            // Recurso requisitado pelo processo: aresta Processo -> Recurso
            for (int j = 1; j < linhaRequisitados.length; j++) {
                String rotuloRecurso = linhaRequisitados[j];
                if (!rotuloRecurso.startsWith("R")) {
                    throw new Exception("Recurso invalido: " + rotuloRecurso);
                }

                int idRecurso = extrairNumero(rotuloRecurso);
                if (idRecurso < 1 || idRecurso > r) {
                    throw new Exception("Numero de recurso fora do intervalo: " + rotuloRecurso);
                }

                int noRecurso = p + idRecurso - 1;
                adicionarAresta(noProcesso, noRecurso);
            }
        }

        visitado = new boolean[totalNos];
        ordemFinalizacao = new ArrayList<>();

        for (int i = 0; i < totalNos; i++) {
            if (!visitado[i]) {
                dfs1(i);
            }
        }

        for (int i = 0; i < totalNos; i++) {
            visitado[i] = false;
        }

        List<List<Integer>> impasses = new ArrayList<>();

        for (int i = ordemFinalizacao.size() - 1; i >= 0; i--) {
            int noAtual = ordemFinalizacao.get(i);
            if (!visitado[noAtual]) {
                List<Integer> componente = new ArrayList<>();
                dfs2(noAtual, componente);

                // Ciclo/espera circular envolve mais de um no no componente
                if (componente.size() > 1) {
                    impasses.add(componente);
                }
            }
        }

        // Ordena cada impasse por menor processo para manter ordem previsivel
        for (int i = 0; i < impasses.size() - 1; i++) {
            for (int j = i + 1; j < impasses.size(); j++) {
                int menorA = menorProcessoDoComponente(impasses.get(i), p);
                int menorB = menorProcessoDoComponente(impasses.get(j), p);
                if (menorA > menorB) {
                    List<Integer> temp = impasses.get(i);
                    impasses.set(i, impasses.get(j));
                    impasses.set(j, temp);
                }
            }
        }

        StringBuilder saidaFinal = new StringBuilder();

        for (int i = 0; i < impasses.size(); i++) {
            List<Integer> componente = impasses.get(i);
            List<Integer> idsProcessos = new ArrayList<>();
            List<Integer> idsRecursos = new ArrayList<>();

            for (int j = 0; j < componente.size(); j++) {
                int no = componente.get(j);
                if (no < p) {
                    idsProcessos.add(no + 1);
                } else {
                    idsRecursos.add(no - p + 1);
                }
            }

            Collections.sort(idsProcessos);
            Collections.sort(idsRecursos);

            List<String> tokensLinha = new ArrayList<>();

            for (int j = 0; j < idsProcessos.size(); j++) {
                tokensLinha.add("P" + idsProcessos.get(j));
            }

            for (int j = 0; j < idsRecursos.size(); j++) {
                tokensLinha.add("R" + idsRecursos.get(j));
            }

            if (saidaFinal.length() > 0) {
                saidaFinal.append("\n");
            }

            for (int j = 0; j < tokensLinha.size(); j++) {
                if (j > 0) {
                    saidaFinal.append(" ");
                }
                saidaFinal.append(tokensLinha.get(j));
            }
        }

        return saidaFinal.toString();
    }

    static Path definirPastaBase(String[] args) {
        if (args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            return Paths.get(args[0].trim());
        }

        Path pendrivePadrao = Paths.get("E:\\");
        if (Files.exists(pendrivePadrao) && Files.isDirectory(pendrivePadrao)) {
            return pendrivePadrao;
        }

        return Paths.get(".");
    }

    public static void main(String[] args) {
        Path pastaBase = definirPastaBase(args);
        System.out.println("Diretorio de trabalho: " + pastaBase.toAbsolutePath());

        for (int idx = 1; idx <= 10; idx++) {
            String sufixo = String.format("%02d", idx);
            Path arquivoEntrada = pastaBase.resolve("TESTE-" + sufixo + ".txt");
            Path arquivoSaida = pastaBase.resolve("TESTE-" + sufixo + "-RESULTADO.txt");

            if (!Files.exists(arquivoEntrada)) {
                System.out.println("Aviso: " + arquivoEntrada.getFileName() + " nao encontrado.");
                continue;
            }

            try {
                List<String> linhasBrutas = Files.readAllLines(arquivoEntrada, StandardCharsets.UTF_8);
                List<String> linhasLimpas = new ArrayList<>();

                for (int i = 0; i < linhasBrutas.size(); i++) {
                    String linhaTrim = linhasBrutas.get(i).trim();
                    if (!linhaTrim.isEmpty()) {
                        linhasLimpas.add(linhaTrim);
                    }
                }

                String conteudoSaida = resolverImpasses(linhasLimpas);
                Files.write(arquivoSaida, conteudoSaida.getBytes(StandardCharsets.UTF_8));
                System.out.println("Gerado: " + arquivoSaida.getFileName());
            } catch (IOException e) {
                System.out.println("Erro de E/S em TESTE-" + sufixo + ": " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Erro ao processar TESTE-" + sufixo + ": " + e.getMessage());
            }
        }
    }
}