import java.io.*;
import java.util.*;

public class Trabalho_3_SO {

    static ArrayList<Integer>[] grafo;
    static ArrayList<Integer>[] reverso;
    static boolean[] visitado;
    static ArrayList<Integer> ordem = new ArrayList<>();

    static void dfs1(int atual) {
        visitado[atual] = true;

        for (int i = 0; i < grafo[atual].size(); i++) {
            int vizinho = grafo[atual].get(i);

            if (visitado[vizinho] == false) {
                dfs1(vizinho);
            }
        }

        ordem.add(atual);
    }

    static void dfs2(int atual, ArrayList<Integer> grupo) {
        visitado[atual] = true;
        grupo.add(atual);

        for (int i = 0; i < reverso[atual].size(); i++) {
            int vizinho = reverso[atual].get(i);

            if (visitado[vizinho] == false) {
                dfs2(vizinho, grupo);
            }
        }
    }



    static void adicionarLigacao(int origem, int destino) {
        grafo[origem].add(destino);
        reverso[destino].add(origem);
    }

    static void resolver(String entrada, String saida) throws Exception {

        ordem.clear();

        BufferedReader leitor = new BufferedReader(new FileReader(entrada));

        String[] primeiraLinha = leitor.readLine().trim().split("\\s+");

        int p = Integer.parseInt(primeiraLinha[0]);
        int r = Integer.parseInt(primeiraLinha[1]);
        
        int total = p + r;
        grafo = new ArrayList[total];
        reverso = new ArrayList[total];

        for (int i = 0; i < total; i++) {
            grafo[i] = new ArrayList<>();
            reverso[i] = new ArrayList<>();
        }

        for (int i = 0; i < p; i++) {
            String linhaAlocacao = leitor.readLine();
            String linhaPedido = leitor.readLine();
            String[] alocados = linhaAlocacao.trim().split("\\s+");
            String[] pedidos = linhaPedido.trim().split("\\s+");
            int processo = i;

            for (int j = 1; j < alocados.length; j++) {
                int recurso = p + Integer.parseInt(alocados[j].substring(1)) - 1;
                adicionarLigacao(recurso, processo);
            }

            for (int j = 1; j < pedidos.length; j++) {
                int recurso = p + Integer.parseInt(pedidos[j].substring(1)) - 1;
                adicionarLigacao(processo, recurso);
            }
        }

        leitor.close();
        visitado = new boolean[total];

        for (int i = 0; i < total; i++) {
            if (visitado[i] == false) {
                dfs1(i);
            }
        }

        visitado = new boolean[total];
        PrintWriter escritor = new PrintWriter(saida);

        for (int i = ordem.size() - 1; i >= 0; i--) {
            int atual = ordem.get(i);

            if (visitado[atual] == false) {
                ArrayList<Integer> grupo = new ArrayList<>();
                dfs2(atual, grupo);
                ArrayList<Integer> processos = new ArrayList<>();
                ArrayList<Integer> recursos = new ArrayList<>(); 

                for (int j = 0; j < grupo.size(); j++) {
                    int no = grupo.get(j);

                    if (no < p) {
                        processos.add(no + 1);
                    } else {
                        recursos.add(no - p + 1);
                    }
                }

                if (grupo.size() > 1 && processos.size() > 0 && recursos.size() > 0) {
                    Collections.sort(processos);
                    Collections.sort(recursos);

                    for (int j = 0; j < processos.size(); j++) {
                        escritor.print("P" + processos.get(j) + " ");
                    }

                    for (int j = 0; j < recursos.size(); j++) {
                        escritor.print("R" + recursos.get(j) + " ");
                    }

                    escritor.println();
                }
            }
        }

        escritor.close();
    }

    public static void main(String[] args) throws Exception {
        for (int i = 1; i <= 10; i++) {
            String numero = String.format("%02d", i);
            String entrada = "TESTE-" + numero + ".txt";
            String saida = "TESTE-" + numero + "-RESULTADO.txt";
            resolver(entrada, saida);
        }

        System.out.println("Todos os testes foram processados!");
    }
}
