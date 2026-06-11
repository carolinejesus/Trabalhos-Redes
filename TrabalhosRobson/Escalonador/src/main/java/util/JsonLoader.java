package util;

import Scheduler.Simulador;
import task.Task;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class JsonLoader {
    //classe feita apenas para carregar o arquivo json usado na simlação

    public static Simulador carregarSimuladorJson(String fileName) {
        System.out.println("Carregando parametros do escalonador...");
        //converte arquivo de texto em obj json
        JSONParser parser = new JSONParser();
        try { //entra no try catch pra evitar quebra do programa
            //o parser le o arquivo e transforma em objeto json
            JSONObject obj = (JSONObject) parser.parse(new FileReader(fileName));

            //aqui usa o long pq json numerico e tratado como long
            int tempoSimulacao = ((Long) obj.get("simulation_time")).intValue();
            String nomeEscalonador = (String) obj.get("scheduler_name");

            //busca as tasks e cria um objeto de lista de tarefas
            JSONArray listaTarefa = (JSONArray) obj.get("tasks");
            List<Task> tarefas = new ArrayList<>();

            int id = 1; // começa em 1

            for (Object taskObj : listaTarefa) {
                JSONObject task = (JSONObject) taskObj;
                int offset = ((Long) task.get("offset")).intValue();
                int computationTime = ((Long) task.get("computation_time")).intValue();
                int periodTime = ((Long) task.get("period_time")).intValue();
                int quantum = ((Long) task.get("quantum")).intValue();
                int deadline = ((Long) task.get("deadline")).intValue();

                Task tarefa = new Task(offset, computationTime, periodTime, quantum, deadline);
                tarefa.setId(id++); // atribui o ID único
                tarefas.add(tarefa);
            }

            //retorna um simulador ja pronto pra rodar
            return new Simulador(tempoSimulacao, nomeEscalonador, tarefas);

        } catch (Exception e) {
            System.out.println("Erro ao carregar arquivo." + e.getMessage());
        }
        return null;
    }
}
