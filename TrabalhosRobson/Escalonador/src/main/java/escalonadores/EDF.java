package escalonadores;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import task.Task;
import util.utils;

public class EDF {

    private final int tempoSimulacao;
    private final Queue<Task> filaPronto;
    private Task cpu;
    private final List<Task> tarefas;

    public EDF(List<Task> tarefas, int tempoSimulacao) {
        this.tarefas = tarefas;
        this.tempoSimulacao = tempoSimulacao;
        this.filaPronto = new LinkedList<>();
        this.cpu = null;
    }

    public void rodarEDF() {
        System.out.println("Executando Earlist Deadline First (EDF)...");
        Map<Integer, Integer> ativacoesPorTarefa = new HashMap<>();
        List<Task> tarefasExecutadas = new ArrayList<>();

        for (Task tarefa : tarefas) {
            ativacoesPorTarefa.put(tarefa.getId(), 0);
        }

        for (int tempoAtual = 0; tempoAtual <= tempoSimulacao; tempoAtual++) {

            // Adiciona novas tarefas na fila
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
                Task maisUrgente = cpu;

                for (Task tarefa : filaPronto) {
                    int deadlineAbsoluto = tarefa.getOffset() + tarefa.getDeadline();
                    int atualDeadline = (maisUrgente == null) ? Integer.MAX_VALUE : maisUrgente.getOffset() + maisUrgente.getDeadline();

                    if (maisUrgente == null || deadlineAbsoluto < atualDeadline) {
                        maisUrgente = tarefa;
                    }
                }

                if (maisUrgente != cpu) {
                    if (cpu != null) {
                        filaPronto.add(cpu);
                        System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " foi preemptada.");
                    }

                    filaPronto.remove(maisUrgente);
                    cpu = maisUrgente;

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
