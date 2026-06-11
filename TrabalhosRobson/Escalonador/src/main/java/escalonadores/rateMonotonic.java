package escalonadores;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import task.Task;
import util.utils;

public class rateMonotonic {

    private final int tempoSimulacao;
    private final Queue<Task> filaPronto;
    private Task cpu;
    private final List<Task> tarefas;

    public rateMonotonic(List<Task> tarefas, int tempoSimulacao) {
        this.tarefas = tarefas;
        this.tempoSimulacao = tempoSimulacao;
        this.filaPronto = new LinkedList<>();
        this.cpu = null;
    }

    public void rodarRM() {
        System.out.println("Executando Rate Monotonic (RM)...");
        Map<Integer, Integer> ativacoesPorTarefa = new HashMap<>();
        List<Task> tarefasExecutadas = new ArrayList<>();

        for (Task tarefa : tarefas) {
            ativacoesPorTarefa.put(tarefa.getId(), 0);
        }

        for (int tempoAtual = 0; tempoAtual < tempoSimulacao; tempoAtual++) {
            for (Task tarefaOriginal : tarefas) {
                int id = tarefaOriginal.getId();
                int ativacoes = ativacoesPorTarefa.get(id);
                int proximasAtivacao = tarefaOriginal.getOffset() + ativacoes * tarefaOriginal.getPeriodTime();

                if (tempoAtual == proximasAtivacao) {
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
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + id + " foi ativada.");
                }
            }

            if (!filaPronto.isEmpty()) {
                Task maisPrioritaria = escolherTarefaRM();
                if (cpu == null) {
                    cpu = maisPrioritaria;
                    if (cpu.getTarefaEntrouNaCPU() == -1) {
                        cpu.setTarefaEntrouNaCPU(tempoAtual);
                    }
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " entrou na CPU.");
                } else {
                    if (maisPrioritaria.getPeriodTime() < cpu.getPeriodTime()) {
                        System.out.println("Tempo " + tempoAtual + ": Tarefa " + maisPrioritaria.getId()
                                + " preemptou tarefa " + cpu.getId());
                        filaPronto.add(cpu);

                        cpu = maisPrioritaria;
                        if (cpu.getTarefaEntrouNaCPU() == -1) {
                            cpu.setTarefaEntrouNaCPU(tempoAtual);
                        }
                        System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " entrou na CPU.");
                    } else {
                        filaPronto.add(maisPrioritaria);
                    }
                }
            }
            if (cpu != null) {
                int novoTempoRestante = cpu.getTempoRestante() - 1;
                cpu.setTempoRestante(novoTempoRestante);

                System.out.println("Tempo " + tempoAtual + ": Executando tarefa: "
                        + cpu.getId() + " tempo restante: " + novoTempoRestante);

                if (novoTempoRestante == 0) {
                    cpu.setTerminou(true);
                    cpu.setTarefaTerminou(tempoAtual);
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " terminou.");
                    cpu = null;
                }
            }
        }
        utils.gerarCalculos(tarefasExecutadas, tempoSimulacao);
    }

    private Task escolherTarefaRM() {
        Task maisPrioritaria = null;

        for (Task tarefa : filaPronto) {
            if (maisPrioritaria == null || tarefa.getPeriodTime() < maisPrioritaria.getPeriodTime()) {
                maisPrioritaria = tarefa;
            }
        }
        filaPronto.remove(maisPrioritaria);
        return maisPrioritaria;

    }
}
