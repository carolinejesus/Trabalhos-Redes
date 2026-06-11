package escalonadores;

import task.Task;
import util.utils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class FCFS {

    private final int tempoSimulacao;
    private final Queue<Task> filaPronto;
    private Task cpu;
    private final List<Task> tarefas;

    public FCFS(List<Task> tarefas, int tempoSimulacao) {
        this.tarefas = tarefas;
        this.tempoSimulacao = tempoSimulacao;
        this.filaPronto = new LinkedList<>();
        this.cpu = null;
    }

    public void rodarFCFS() {
        System.out.println("Executando First Come First Served (FCFS)...");
        
        //guarda as ativacoes da tarefa
        Map<Integer, Integer> ativacoesPorTarefa = new HashMap<>();
        List<Task> tarefasExecutafas = new ArrayList();

        for (Task tarefa : tarefas) {
            ativacoesPorTarefa.put(tarefa.getId(), 0);
        }

        for (int tempoAtual = 0; tempoAtual <= tempoSimulacao; tempoAtual++) {
            //verifica as tarefas que chegam nesse instante e coloca na fila de pronto
            for (Task tarefaOriginal : tarefas) {
                int id = tarefaOriginal.getId();
                int ativacoes = ativacoesPorTarefa.get(id);
                int proximaAtivacao = tarefaOriginal.getOffset() + ativacoes * tarefaOriginal.getPeriodTime();

                if (tempoAtual == proximaAtivacao) {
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
                    tarefasExecutafas.add(novaTarefa);
                    ativacoesPorTarefa.put(id, ativacoes + 1);

                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + id + " foi ativada.");
                }
            }
            //verifica se a cpu ta livre, se tiver, puxa a tarefa da fila de pronto pra cpu
            if (cpu == null) {
                //se a fila de pronto nao esta vazia
                if (!filaPronto.isEmpty()) {
                    cpu = filaPronto.poll();
                    int tempoRestanteSistema = tempoSimulacao - tempoAtual;
                    if (cpu.getTempoRestante() > tempoRestanteSistema) {
                        cpu.setTerminou(false);
                        cpu.setTarefaEntrouNaCPU(-1);
                        cpu.setTarefaTerminou(-1);
                        // Remove da fila e não tenta mais
                        tarefasExecutafas.remove(cpu);
                        cpu = null;
                        continue;
                    }

                    if (cpu.getTarefaEntrouNaCPU() == -1) {
                        cpu.setTarefaEntrouNaCPU(tempoAtual);
                    }
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " entrou na CPU.");
                }
            }
            //executa uma unidade de tempo da tarefa na cpu
            if (cpu != null) {
                int novoTempoRestante = cpu.getTempoRestante() - 1;
                cpu.setTempoRestante(novoTempoRestante);

                System.out.println("Tempo " + tempoAtual + ": Executando tarefa " + cpu.getId() + ". Tempo restante: " + novoTempoRestante);

                //se a tarefa terminou atualiza os estados e libera a cpu
                if (novoTempoRestante == 0) {
                    cpu.setTerminou(true);
                    cpu.setTarefaTerminou(tempoAtual);
                    System.out.println("Tempo " + tempoAtual + ": Tarefa " + cpu.getId() + " terminou.");
                    cpu = null;
                }
            }
        }
        utils.gerarCalculos(tarefasExecutafas, tempoSimulacao);
    }
}
