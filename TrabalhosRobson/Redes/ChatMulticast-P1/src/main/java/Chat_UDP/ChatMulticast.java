package Chat_UDP;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import org.json.JSONObject;

public class ChatMulticast {

    public static void main(String[] args) throws UnknownHostException {
        Scanner scanner = new Scanner(System.in);
        InetAddress group = InetAddress.getByName("230.0.0.0"); // IP fixo multicast

        System.out.println("Digite a porta: "); //manda o cliente escolher em qual porta deseja se conectar
        int PORT = Integer.parseInt(scanner.nextLine());

        try (MulticastSocket socket = new MulticastSocket(PORT)) {
            socket.joinGroup(group);

            System.out.print("Digite seu nome: ");
            String nome = scanner.nextLine();

            // Thread para ouvir mensagens
            Thread receiver = new Thread(() -> {
                byte[] buffer = new byte[1024];
                while (true) {
                    try {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);

                        String jsonStr = new String(packet.getData(), 0, packet.getLength(), "UTF-8");
                        JSONObject msg = new JSONObject(jsonStr);

                        String data = msg.getString("date");
                        String hora = msg.getString("time");
                        String remetente = msg.getString("username");
                        String texto = msg.getString("message");

                        if (!remetente.equals(nome)) { // Evita exibir a própria mensagem
                            System.out.println("\n[" + data + " " + hora + "] " + remetente + ": " + texto + "\n> ");
                        }
                    } catch (IOException e) {
                        System.out.println("Erro ao receber mensagem: " + e.getMessage());
                        break;
                    }
                }
            });
            receiver.start();
            
            Thread sender = new Thread(() -> {
                while (true) {
                    try {
                        System.out.print("> ");
                        String texto = scanner.nextLine();

                        if (texto.equalsIgnoreCase("sair")) {
                            System.out.println("Encerrando cliente.");
                            break;
                        }

                        LocalDateTime agora = LocalDateTime.now();

                        JSONObject json = new JSONObject();
                        json.put("date", agora.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        json.put("time", agora.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                        json.put("username", nome);
                        json.put("message", texto);

                        byte[] sendBuffer = json.toString().getBytes("UTF-8");
                        DatagramPacket packet = new DatagramPacket(sendBuffer, sendBuffer.length, group, PORT);
                        socket.send(packet);
                    } catch (Exception e) {
                        System.out.println("Erro " + e);
                    }
                }
            });
            sender.start();
            sender.join();

            System.out.println("Chat Multicast iniciado. Digite mensagens ou 'sair' para encerrar.");

            socket.leaveGroup(group);
            receiver.interrupt();
        } catch (Exception e) {
            System.out.println("Erro ao conectar: " + e.getMessage());
        }
    }
}
