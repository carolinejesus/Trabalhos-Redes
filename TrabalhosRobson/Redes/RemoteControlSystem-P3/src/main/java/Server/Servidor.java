package Server;

import java.io.InputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

public class Servidor {
    public static void main(String[] args) {
        Servidor servidor = new Servidor();
        servidor.listarDispositivos();
        servidor.iniciarServidorUPD();
    }
    
    private Map<String, Object> dispositivos; //cria a lista de dispositivos
    
    public Servidor(){
        dispositivos = new HashMap<>();
        carregarDispositivos();
    }

    private void carregarDispositivos() {
        //aqui vamos carregar os dispositivos, ou seja, ler o JSON
        try{
            //aqui vai acessar o arquivo dentro de resources
            InputStream is = getClass().getClassLoader().getResourceAsStream("config/dispositivos.json");
            if (is == null){
                System.out.println("Arquivo json não encontrado!");
                return;
            }
            
            //essas duas linhas vão converter o conteúdo do JSON para um objeto
            JSONTokener tokener = new JSONTokener(is);
            JSONObject jsonObject = new JSONObject(tokener);
            
            Iterator<String> keys = jsonObject.keys(); //pega as chaves para controlar o sistema
            while(keys.hasNext()){
                String chave = keys.next();
                Object valor = jsonObject.get(chave); //aqui pega estado (on/off) e temperatura
                dispositivos.put(chave, valor); //adiciona ao nosso mapa de estados
            }
            
            System.out.println("Dispositivos carregados com sucesso!");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void iniciarServidorUPD(){
        try{
            //cria a porta para que a conexão seja estabelecida e fica ouvindo
            DatagramSocket socket = new DatagramSocket(5000);
            byte[] buffer = new byte[1024];
            System.out.println("Servidor UPD iniciado na porta 5000...");
            
            while (true){
                DatagramPacket pacoteRecebido = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacoteRecebido); //fica travado nessa linha até receber um pacote
                //quando finalmente recebe algo, ele executa as linhas de baixo
                
                String mensagem = new String(pacoteRecebido.getData(), 0, pacoteRecebido.getLength());
                System.out.println("Mensagem recebida: " + mensagem);
                
                try{
                    JSONObject jsonRecebido = new JSONObject(mensagem);
                    String comando = jsonRecebido.getString("cmd");
                    System.out.println("Comando recebido: "+comando);
                    
                    switch (comando) {
                        case "list_req":
                            JSONObject respostaJson = new JSONObject();
                            respostaJson.put("cmd", "list_resp");
                            respostaJson.put("place", dispositivos.keySet()); // lista de dispositivos
                            
                            byte[] respostaBytes = respostaJson.toString().getBytes();
                            DatagramPacket respostaPacote = new DatagramPacket(
                                                                respostaBytes,
                                                                respostaBytes.length,
                                                                pacoteRecebido.getAddress(),
                                                                pacoteRecebido.getPort()
                                                                );
                            socket.send(respostaPacote);
                            
                            System.out.println("Resposta enviada: "+respostaJson);
                            break;
                            
                        case "get_req":
                            String place = jsonRecebido.getString("place");
                            System.out.println("Dispositivo solicitado: "+place);
                            
                            if(place.equalsIgnoreCase("all")){
                                JSONArray places = new JSONArray();
                                JSONArray values = new JSONArray();
                                
                                for(Map.Entry<String, Object> entry : dispositivos.entrySet()){
                                    places.put(entry.getKey());
                                    values.put(entry.getValue());
                                }
                                
                                JSONObject respostaAll = new JSONObject();
                                respostaAll.put("cmd", "get_resp");
                                respostaAll.put("place", places);
                                respostaAll.put("value", values);
                                
                                byte[] respostaAllBytes = respostaAll.toString().getBytes();
                                DatagramPacket pacoteAll = new DatagramPacket(respostaAllBytes,
                                                                                respostaAllBytes.length,
                                                                                pacoteRecebido.getAddress(),
                                                                                pacoteRecebido.getPort()
                                                                            );
                                
                                socket.send(pacoteAll);
                                System.out.println("Resposta enviada: ALL: "+ respostaAll);
                                
                            } else {
                                Object valor = dispositivos.get(place);
                                if (valor != null){
                                    JSONObject respostaGet = new JSONObject();
                                    respostaGet.put("cmd", "get_resp");
                                    respostaGet.put("place", place);
                                    respostaGet.put("value", valor);
                                
                                    byte[] respostaBytesGet = respostaGet.toString().getBytes();
                                    DatagramPacket pacoteGet = new DatagramPacket(
                                                            respostaBytesGet,
                                                            respostaBytesGet.length,
                                                            pacoteRecebido.getAddress(),
                                                            pacoteRecebido.getPort());
                                    socket.send(pacoteGet);
                                    System.out.println("Resposta enviada: "+respostaGet);
                                } else {
                                    System.out.println("Dispositivo nao encontrado.");
                                }
                            }
                            
                            break;
                            
                        case "set_req":
                            String local = jsonRecebido.getString("locate");
                            String temp = jsonRecebido.getString("value");
                            
                            JSONObject resposta = new JSONObject();
                            resposta.put("cmd", "set_resp");
                            resposta.put("locate", local);
                            
                            if(dispositivos.containsKey(local)){
                                if(local.startsWith("actuator_")){
                                    dispositivos.put(local, temp);
                                    resposta.put("status", "success");
                                    resposta.put("value", temp);
                                    System.out.println("Valor alterado.");
                                } else {
                                    resposta.put("status", "error");
                                    resposta.put("message", "Nao e possivel alterar sensores");
                                    System.out.println("Tetativa de alterar sensor "+local+" falhou.");
                                }
                            } else {
                                resposta.put("status", "error");
                                resposta.put("message", "Dispositivo nao encontrado");
                                System.out.println("Dispositivo nao encontrado.");
                            }
                            byte[] respostaBytesSet = resposta.toString().getBytes();
                                    DatagramPacket pacpteSet = new DatagramPacket(respostaBytesSet,
                                                                                  respostaBytesSet.length,
                                                                                  pacoteRecebido.getAddress(),
                                                                                  pacoteRecebido.getPort()
                                                                                );
                            socket.send(pacpteSet);
                            System.out.println("Resposta enviada: " + resposta);
                            break;
                    }
                } catch (Exception e){
                    System.out.println("Erro ao processar comando: "+e.getMessage());
                }
                
                buffer = new byte[1024]; //limpa o buffer
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    
    public void listarDispositivos(){
        //metodo que imprimi no terminal, para teste
        for (String chave : dispositivos.keySet()){
            System.out.println(chave + " -> " + dispositivos.get(chave));
        }
    }
}