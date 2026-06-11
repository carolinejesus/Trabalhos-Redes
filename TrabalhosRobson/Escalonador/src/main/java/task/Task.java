package task;

public class Task {

    private int offset;
    private int computationTime;
    private int periodTime;
    private int quantum;
    private int deadline;
    private int id;

    private int tempoRestante;
    private int entrouNaFila;
    private int tarefaEntrouNaCPU;
    private int tarefaTerminou;
    private int quantumRestante;

    boolean terminou;
    boolean perdeuDeadline;

    private int ativacoesRealizadas = 0;
    private int maxAtivacoes = Integer.MAX_VALUE;

    public Task() {
    }

    public Task(int offset, int computationTime, int periodTime, int quantum, int deadline) {
        this.offset = offset;
        this.computationTime = computationTime;
        this.periodTime = periodTime;
        this.quantum = quantum;
        this.deadline = deadline;

        this.tempoRestante = computationTime;
        this.terminou = false;
        this.perdeuDeadline = false;

        this.entrouNaFila = -1;
        this.tarefaEntrouNaCPU = -1;
        this.tarefaTerminou = -1;
    }

    public Task(int offset, int computationTime, int periodTime, int quantum, int deadline, int quantumRestante) {
        this.offset = offset;
        this.computationTime = computationTime;
        this.periodTime = periodTime;
        this.quantum = quantum;
        this.deadline = deadline;
        this.quantumRestante = quantumRestante;

        this.tempoRestante = computationTime;
        this.terminou = false;
        this.perdeuDeadline = false;

        this.entrouNaFila = -1;
        this.tarefaEntrouNaCPU = -1;
        this.tarefaTerminou = -1;
    }

    public int getAtivacoesRealizadas() {
        return ativacoesRealizadas;
    }

    public void setAtivacoesRealizadas(int ativacoesRealizadas) {
        this.ativacoesRealizadas = ativacoesRealizadas;
    }

    public int getMaxAtivacoes() {
        return maxAtivacoes;
    }

    public void setMaxAtivacoes(int maxAtivacoes) {
        this.maxAtivacoes = maxAtivacoes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQuantumRestante() {
        return quantumRestante;
    }

    public void setQuantumRestante(int quantumRestante) {
        this.quantumRestante = quantumRestante;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public int getComputationTime() {
        return computationTime;
    }

    public void setComputationTime(int computationTime) {
        this.computationTime = computationTime;
    }

    public int getPeriodTime() {
        return periodTime;
    }

    public void setPeriodTime(int periodTime) {
        this.periodTime = periodTime;
    }

    public int getQuantum() {
        return quantum;
    }

    public void setQuantum(int quantum) {
        this.quantum = quantum;
    }

    public int getDeadline() {
        return deadline;
    }

    public void setDeadline(int deadline) {
        this.deadline = deadline;
    }

    public int getTempoRestante() {
        return tempoRestante;
    }

    public void setTempoRestante(int tempoRestante) {
        this.tempoRestante = tempoRestante;
    }

    public int getEntrouNaFila() {
        return entrouNaFila;
    }

    public void setEntrouNaFila(int entrouNaFila) {
        this.entrouNaFila = entrouNaFila;
    }

    public int getTarefaEntrouNaCPU() {
        return tarefaEntrouNaCPU;
    }

    public void setTarefaEntrouNaCPU(int tarefaEntrouNaCPU) {
        this.tarefaEntrouNaCPU = tarefaEntrouNaCPU;
    }

    public int getTarefaTerminou() {
        return tarefaTerminou;
    }

    public void setTarefaTerminou(int tarefaTerminou) {
        this.tarefaTerminou = tarefaTerminou;
    }

    public boolean isTerminou() {
        return terminou;
    }

    public void setTerminou(boolean terminou) {
        this.terminou = terminou;
    }

    public boolean isPerdeuDeadline() {
        return perdeuDeadline;
    }

    public void setPerdeuDeadline(boolean perdeuDeadline) {
        this.perdeuDeadline = perdeuDeadline;
    }
}
