package escalonadores;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import task.Task;
import util.utils;

public class roundRobin {

    private final int tempoSimulacao;
    private final Queue<Task> filaPronto;
    private Task cpu;
    private final List<Task> tarefas;
    private int cpuQuantumRestante;

    public roundRobin(List<Task> tarefas, int tempoSimulacao) {
        this.tarefas = tarefas;
        this.tempoSimulacao = tempoSimulacao;
        this.filaPronto = new LinkedList<>();
        this.cpu = null;
        this.cpuQuantumRestante = 0;
    }

    public void rodarRoundRobin() {
        System.out.println("Executando Round Robin (RR)...");

        Map<Integer, Integer> ativacoesPorTarefa = new HashMap<>();
        List<Task> tarefasExecutadas = new ArrayList();
        List<Task> filaAdicaoPosterior = new ArrayList<>();

        for (Task tarefa : tarefas) {
            ativacoesPorTarefa.put(tarefa.getId(), 0);
        }

        for (int tempoAtual = 0; tempoAtual <= tempoSimulacao; tempoAtual++) {
            //verifica as tarefas que chegam nesse instante e coloca na fila de pronto
            for (Task tarefaOriginal : tarefas) {
                int id = tarefaOriginal.getId();
                int ativacoes = ativacoesPorTarefa.get(id);
                int proximasAtivacao = tarefaOriginal.getOffset() + ativacoes * tarefaOriginal.getPeriodTime();

                if (tempoAtual == proximasAtivacao) {
                    int tempoRestanteSistema = tempoSimulacao - tempoAtual;

                    if (tarefaOriginal.getComputationTime() > tempoRestanteSistema) {
                        continue;
                    }

                    Task novaTarefa = new Task(
                            tarefaOriginal.getOffset(),
                            tarefaOriginal.getComputationTime(),
                            tarefaOriginal.getPeriodTime(),
                            tarefaOriginal.getQuantum(),
                            tarefaOriginal.getDeadline()
                    );
                    novaTarefa.setId(id);
                    novaTarefa.setEntrouNaFila(tempoAtual);
                    novaTarefa.setTempoRestante(novaTarefa.getComputationTime());
                    novaTarefa.setTarefaEntrouNaCPU(-1);
                    novaTarefa.setTarefaTerminou(-1);
                    novaTarefa.setTerminou(false);

                    filaPronto.add(novaTarefa);
                    tarefasExecutadas.add(novaTarefa);
                    ativacoesPorTarefa.put(id, ativacoes + 1);

                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + id + " foi ativada");
                }
            }

            if (!filaAdicaoPosterior.isEmpty()) {
                Iterator<Task> it = filaAdicaoPosterior.iterator();
                while (it.hasNext()) {
                    Task tarefa = it.next();
                    int tempoRestanteSistema = tempoSimulacao - tempoAtual;
                    if (tarefa.getTempoRestante() <= tempoRestanteSistema) {
                        filaPronto.add(tarefa);
                        System.out.println("Tempo " + tempoAtual + ": Tarefa " + tarefa.getId() + " voltou para a fila.");
                    } else {
                        System.out.println("Tempo " + tempoAtual + ": Tarefa " + tarefa.getId() + " nao pode voltar para a fila (tempo insuficiente).");
                    }
                    it.remove();
                }
            }
            //verifica se a cpu ta livre, se tiver, puxa a tarefa da fila de pronto pra cpu
            if (cpu == null && !filaPronto.isEmpty()) {
                Task proxima = filaPronto.poll();
                int tempoRestanteSistema = tempoSimulacao - tempoAtual;

                int tempoNecessario = Math.min(proxima.getTempoRestante(), proxima.getQuantum());

                if (tempoNecessario <= tempoRestanteSistema) {
                    cpu = proxima;
                    if (cpu.getTarefaEntrouNaCPU() == -1) {
                        cpu.setTarefaEntrouNaCPU(tempoAtual);
                    }
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " entrou na CPU.");
                    cpuQuantumRestante = cpu.getQuantum();
                } else {
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + proxima.getId() + " descartada (sem tempo suficiente para execucao ou quantum).");
                }
            }

            if (cpu != null) {
                cpu.setTempoRestante((cpu.getTempoRestante() - 1));
                cpuQuantumRestante--;

                System.out.println("Tempo " + tempoAtual + ": Executando tarefa " + cpu.getId() + ". Tempo restante: " + cpu.getTempoRestante() + ". Quantum restante: " + cpuQuantumRestante);

                if (cpu.getTempoRestante() == 0) {
                    cpu.setTerminou(true);
                    cpu.setTarefaTerminou(tempoAtual);
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " terminou.");
                    cpu = null;
                } else if (cpuQuantumRestante == 0) {
                    filaAdicaoPosterior.add(cpu); // <-- Volta só no próximo ciclo
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + ". Quantum expirou.");
                    cpu = null;
                }
            }
        }
        utils.gerarCalculos(tarefasExecutadas, tempoSimulacao);
    }
}
