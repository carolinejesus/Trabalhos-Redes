package Client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.json.JSONObject;

public class Cliente {
    private java.util.function.Consumer<String> logCallback = System.out::println;

    public void setLogCallback(java.util.function.Consumer<String> callback) {
        this.logCallback = callback;
    }

    public List<String> listaDispositivos = new ArrayList<>();
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner (System.in);
        Cliente cliente = new Cliente();
        
        while (true){
            System.out.println("\n====== MENU ======");
            System.out.println("1 - Listar dispositivos");
            System.out.println("2 - Obter estado de dispositivos");
            System.out.println("3 - Alterar estado de dispositivos");
            System.out.println("4 - Rodar sistema de monitoramento");
            System.out.println("0 - SAIR");
            System.out.println("Escolha: ");
            
            int opcao = Integer.parseInt(scanner.nextLine());
            
            switch (opcao){
                case 1:
                    cliente.solicitarListaDispositivos();
                    break;
                case 2:
                    cliente.solicitarListaDispositivos();
                    System.out.println("\nDigite o numero do dispositivo ou 9 para listar todos: ");
                    int place = Integer.parseInt(scanner.nextLine());
                    if(place == 9){
                        cliente.solicitarEstadoDispositivo("all");
                    } else {
                        String placeI = cliente.listaDispositivos.get(place);
                        cliente.solicitarEstadoDispositivo(placeI);
                    }
                    break;
                case 3:
                    cliente.solicitarListaDispositivos();
                    System.out.println("\nDigite o numero do dispositivo: ");
                    int locate = Integer.parseInt(scanner.nextLine());
                    
                    String locateI = cliente.listaDispositivos.get(locate);
                    cliente.solicitarEstadoDispositivo(locateI);
                    System.out.println("Digite o novo valor:");
                    String novoValor = scanner.nextLine();
                    cliente.alterarValor(locateI, novoValor);
                    break;
                case 4:
                    System.out.println("Digite o intervalo em segundos: ");
                    int intervalo = Integer.parseInt(scanner.nextLine());
                    cliente.sistemaMonitoramento(intervalo);
                    break;
                case 0:
                    System.out.println("Saindo...");
                    return;
                default:
                    System.out.println("Opcao invalida.");
            }
        }
    }
    
    public void solicitarListaDispositivos(){
        try{
            DatagramSocket socket = new DatagramSocket();
            
            JSONObject requisicao = new JSONObject();
            requisicao.put("cmd", "list_req");
            byte[] bufferEnvio = requisicao.toString().getBytes();
            
            InetAddress enderecoServidor = InetAddress.getByName("localhost");
            DatagramPacket pacoteEnvio = new DatagramPacket(bufferEnvio, bufferEnvio.length, enderecoServidor, 5000);
            socket.send(pacoteEnvio);
//            System.out.println("Requisicao enviada: "+ requisicao);
            
            //preparar para receber resposta
            byte[] bufferRecebimento = new byte[1024];
            DatagramPacket pacoteRecebimento = new DatagramPacket(bufferRecebimento, bufferRecebimento.length);
            socket.receive(pacoteRecebimento);
            
            String resposta = new String(pacoteRecebimento.getData(), 0, pacoteRecebimento.getLength());
//            System.out.println("Resposta recebida: " + resposta);
            
            JSONObject jsonResposta = new JSONObject(resposta);
            listaDispositivos.clear();
            for (Object obj : jsonResposta.getJSONArray("place")){
                listaDispositivos.add(obj.toString());
            }
            System.out.println("\n=====Dispositivos=====");
            for (int i = 0; i < listaDispositivos.size(); i++){
                System.out.println(i + " - " + listaDispositivos.get(i));
            }

            socket.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void solicitarEstadoDispositivo(String place){
        try{
            DatagramSocket socket = new DatagramSocket();
            
            JSONObject solicitacao = new JSONObject();
            solicitacao.put("cmd", "get_req");
            solicitacao.put("place", place);
            byte[] bufferEnvio = solicitacao.toString().getBytes();
            
            InetAddress enderecoServidor = InetAddress.getByName("localhost");
            DatagramPacket pacoteEnvio = new DatagramPacket(bufferEnvio, bufferEnvio.length, enderecoServidor, 5000);
            socket.send(pacoteEnvio);
            System.out.println("Solicitacao enviada: "+solicitacao);
            
            byte[] bufferRecebimento = new byte[1024];
            DatagramPacket pacoteRecebimento = new DatagramPacket(bufferRecebimento, bufferRecebimento.length);
            socket.receive(pacoteRecebimento);
            
            String resposta = new String(pacoteRecebimento.getData(), 0, pacoteRecebimento.getLength());
            System.out.println("Resposta recebida: " + resposta);
            logCallback.accept("Resposta recebida: " + resposta);


            socket.close();
            
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    
    public void sistemaMonitoramento(int intervaloSegundos){
        try{
            while(true){
                DatagramSocket socket = new DatagramSocket();
            
                JSONObject requisicao = new JSONObject();
                requisicao.put("cmd", "get_req");
                requisicao.put("place", "all");
                byte[] bufferEnvio = requisicao.toString().getBytes();
            
                InetAddress enderecoEnvio = InetAddress.getByName("localhost");
                DatagramPacket pacoteEnvio = new DatagramPacket(bufferEnvio, bufferEnvio.length, enderecoEnvio, 5000);
            
                socket.send(pacoteEnvio);
                System.out.println("\nRequisicao enviada: "+requisicao);
                
                
                byte[] bufferRecebimento = new byte[1024];
                DatagramPacket pacoteRecebido = new DatagramPacket(bufferRecebimento, bufferRecebimento.length);
                socket.receive(pacoteRecebido);
                
                String resposta = new String(pacoteRecebido.getData(), 0, pacoteRecebido.getLength());
                System.out.println("Resposta recebida: "+resposta);
                logCallback.accept("Resposta recebida: " + resposta);
                
                socket.close();
                
                System.out.println("Aguardando "+ intervaloSegundos + " segundos para proxima solicitacao.");
                Thread.sleep(intervaloSegundos*1000);
                        
            }
        } catch (Exception e ) {
            e.printStackTrace();
        }
    }
    
    public void alterarValor(String local, Object valor){
        try{
            DatagramSocket socket = new DatagramSocket();
            
            JSONObject requisicao = new JSONObject();
            requisicao.put("cmd", "set_req");
            requisicao.put("locate", local);
            requisicao.put("value", valor);
            
            byte[] bufferEnvio = requisicao.toString().getBytes();
            InetAddress enderecoServidor = InetAddress.getByName("localhost");
            DatagramPacket pacoteEnvio = new DatagramPacket(bufferEnvio, bufferEnvio.length, enderecoServidor, 5000);
            socket.send(pacoteEnvio);
            System.out.println("Requisicao enviada: "+ requisicao);
            
            byte[] bufferRecebiment = new byte[1024];
            DatagramPacket pacoteRecebido = new DatagramPacket(bufferRecebiment,bufferRecebiment.length);
            socket.receive(pacoteRecebido);
            
            String resposta = new String(pacoteRecebido.getData(), 0, pacoteRecebido.getLength());
            System.out.println("Resposta recebida: "+ resposta);
            logCallback.accept("Resposta recebida: " + resposta);
            
            socket.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}