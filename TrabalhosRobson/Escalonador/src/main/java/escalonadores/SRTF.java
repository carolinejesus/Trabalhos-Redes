package escalonadores;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import task.Task;
import util.utils;

public class SRTF {

    private final int tempoSimulacao;
    private final Queue<Task> filaPronto;
    private Task cpu;
    private final List<Task> tarefas;

    public SRTF(List<Task> tarefas, int tempoSimulacao) {
        this.tarefas = tarefas;
        this.tempoSimulacao = tempoSimulacao;
        this.filaPronto = new LinkedList<>();
        this.cpu = null;
    }

    public void rodarSRTF() {
        System.out.println("Executando Shortest Remaining Time First (SRTF)...");

        Map<Integer, Integer> ativacoesPorTarefa = new HashMap<>();
        List<Task> tarefasExecutadas = new ArrayList<>();

        for (Task tarefa : tarefas) {
            ativacoesPorTarefa.put(tarefa.getId(), 0);
        }

        for (int tempoAtual = 0; tempoAtual <= tempoSimulacao; tempoAtual++) {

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
            //verifica se deve preeptar a CPU
            if (!filaPronto.isEmpty()) {
                Task menorTempo = cpu;

                for (Task tarefa : filaPronto) {
                    if (menorTempo == null || tarefa.getTempoRestante() < menorTempo.getTempoRestante()) {
                        menorTempo = tarefa;
                    }
                }

                if (menorTempo != cpu) {
                    if (cpu != null) {
                        filaPronto.add(cpu);
                        System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " foi premptada.");
                    }
                    filaPronto.remove(menorTempo);
                    cpu = menorTempo;

                    if (cpu.getTarefaEntrouNaCPU() == -1) {
                        cpu.setTarefaEntrouNaCPU(tempoAtual);
                    }

                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " entrou na CPU.");
                }
            }

            if (cpu != null) {
                cpu.setTempoRestante(cpu.getTempoRestante() - 1);
                System.out.println("Tempo " + tempoAtual + ": Executando tarefa " + cpu.getId() + ". Tempo restante: " + cpu.getTempoRestante());

                if (cpu.getTempoRestante() == 0) {
                    cpu.setTerminou(true);
                    cpu.setTarefaTerminou(tempoAtual);
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " terminou.");
                    cpu = null;
                }
            }
        }
        utils.gerarCalculos(tarefasExecutadas, tempoSimulacao);
    }
}
