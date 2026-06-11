package Scheduler;

import util.JsonLoader;

public class Main {

    public static void main(String[] args) {
        System.out.println("Iniciando simulador...");
        Simulador simulador = JsonLoader.carregarSimuladorJson("src/main/resources/config/schedParams.json");
        if (simulador != null) {
            simulador.rdarSimulacao();
//            simulador.relatorioFinal();
        } else {
            System.out.println("Erro ao carregar o simulador.");
        }
    }
}
