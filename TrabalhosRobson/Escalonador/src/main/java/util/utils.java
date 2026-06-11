package util;

import task.Task;
import java.util.List;

public class utils {

    public static void gerarCalculos(List<Task> tarefasExecutadas, int tempoSimulacao) {
        System.out.println("\n==== RELATORIO FINAL ====");

        int somaTempoExecucao = 0;
        int somaTurnAroundTime = 0;
        int somaWaitingTime = 0;

        int maiorWT = Integer.MIN_VALUE;
        int menorWT = Integer.MAX_VALUE;
        Task tarefaMaiorWT = null;
        Task tarefaMenorWT = null;

        int tarefasConcluidas = 0;

        for (Task tarefa : tarefasExecutadas) {
            boolean terminou = tarefa.isTerminou();
            boolean entrouNaCPU = tarefa.getTarefaEntrouNaCPU() != -1;

            //calcula tat de cada tarefa, se nao terminou imprime -1
            int turnaround = terminou ? tarefa.getTarefaTerminou() - tarefa.getEntrouNaFila() : -1;
            //calcula wt se entrou na cpu, se nao teve tempo de espera imprime -1
            int waiting = entrouNaCPU ? tarefa.getTarefaEntrouNaCPU() - tarefa.getEntrouNaFila() : -1;

            if (terminou) {
                somaTempoExecucao += tarefa.getComputationTime();
                somaTurnAroundTime += turnaround;
                tarefasConcluidas++;
            }

            if (entrouNaCPU) {
                somaWaitingTime += waiting;
                if (waiting > maiorWT) {
                    maiorWT = waiting;
                    tarefaMaiorWT = tarefa;
                }

                if (waiting < menorWT) {
                    menorWT = waiting;
                    tarefaMenorWT = tarefa;
                }
            }

            System.out.println("Tarefa: " + tarefa.getId());
            System.out.println("| Entrou na fila: Tempo: " + tarefa.getEntrouNaFila());
            System.out.println("| Entrou na CPU: " + tarefa.getTarefaEntrouNaCPU());
            System.out.println("| Terminou: " + tarefa.getTarefaTerminou());
            //se for inteiro positivo atualiza
            System.out.println("| TurnAroundTime: " + (turnaround >= 0 ? turnaround : "N/A"));
            System.out.println("| WaitingTime: " + (waiting >= 0 ? waiting : "N/A"));
            System.out.println("| Sofreu Starvation: " + !terminou);
        }

        double utilizacao = (double) somaTempoExecucao / tempoSimulacao;
        double tatMedio = (double) somaTurnAroundTime / tarefasExecutadas.size();
        double wtMedio = (double) somaWaitingTime / tarefasExecutadas.size();

        System.out.println("\n ===== VALORES MEDIOS =====");
        System.out.println("Utilizacao do sistema: " + utilizacao * 100);
        System.out.println("TurnAround medio (TATavg): " + tatMedio);
        System.out.println("WaitingTime medio (WTavg): " + wtMedio);

        if (tarefaMaiorWT != null) {
            System.out.println("Maior WT: Tarefa " + tarefaMaiorWT.getId() + " (WT = " + maiorWT + ")");
        }

        if (tarefaMenorWT != null) {
            System.out.println("Menor WT: Tarefa " + tarefaMenorWT.getId() + " (WT = " + menorWT + ")");
        }
    }
}
