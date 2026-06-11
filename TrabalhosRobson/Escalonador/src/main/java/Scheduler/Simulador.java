package Scheduler;

import escalonadores.rateMonotonic;
import escalonadores.EDF;
import escalonadores.SJF;
import escalonadores.FCFS;
import escalonadores.SRTF;
import escalonadores.roundRobin;
import task.Task;
import java.util.List;

public class Simulador {

    private final int tempoSimulacao;
    private final String nomeEscalonador;
    private final List<Task> tarefas;

    //construtor que vai receber os parametros necessários do jsonloader para rodar o escalonador 
    public Simulador(int tempoSimulacao, String nomeEscalonador, List<Task> tarefas) {
        this.tempoSimulacao = tempoSimulacao;
        this.nomeEscalonador = nomeEscalonador;
        this.tarefas = tarefas;
    }

    public void rdarSimulacao() {

        switch (nomeEscalonador.toUpperCase()) {
            case "FCFS" -> {
                FCFS fifo = new FCFS(tarefas, tempoSimulacao);
                fifo.rodarFCFS();
            }
            case "SJF" -> {
                SJF sjf = new SJF(tarefas, tempoSimulacao);
                sjf.rodarSJF();
            }
            case "RR" -> {
                roundRobin rr = new roundRobin(tarefas, tempoSimulacao);
                rr.rodarRoundRobin();
            }
            case "SRTF" -> {
                SRTF srtf = new SRTF(tarefas, tempoSimulacao);
                srtf.rodarSRTF();
            }
            case "RM" -> {
                rateMonotonic rm = new rateMonotonic(tarefas, tempoSimulacao);
                rm.rodarRM();
            }
            case "EDF" -> {
                EDF edf = new EDF(tarefas, tempoSimulacao);
                edf.rodarEDF();
            }
        }
    }
}
