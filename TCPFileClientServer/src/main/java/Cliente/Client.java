package Cliente;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Scanner;
import org.json.JSONObject;

public class Client {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try{
            //criar a conexão:
            Socket socket = new Socket("10.151.55.60", 12345);
            System.out.println("Conectando ao servidor.");
            
            System.out.println("Digite o comando (list_req, put_req, get_req): ");
            String comando = scanner.nextLine();
            
            //criar escritor para enviar dados ao servidor:
           
            OutputStreamWriter escritorStream = new OutputStreamWriter(socket.getOutputStream()); //texto em bytes
            BufferedWriter escritor = new BufferedWriter(escritorStream);  //armazena e envia em blocos
            InputStreamReader inputStream = new InputStreamReader(socket.getInputStream()); //converte bytes em texto
            BufferedReader leitor = new BufferedReader(inputStream); //le linha a linha
            
            //ler a mensagem:
            JSONObject json = new JSONObject();
            switch(comando){
                case "list_req":
                    json.put("cmd", "list_req");
                    break;
                    
                case "put_req":
                    
                    System.out.println("Digite o caminho do arquivo para enviar: ");
                    String caminhoArquivo = scanner.nextLine();
                    
                    byte[] arquivosBytes = Files.readAllBytes(Paths.get(caminhoArquivo));
                    String base64 = Base64.getEncoder().encodeToString(arquivosBytes);
                    String hashDoArquivo = gerarHahsSHA256(arquivosBytes);
                    
                    File arquivo = new File(caminhoArquivo);
                    String nomeArquivo = arquivo.getName();
                    
                    System.out.println("Nome do arquivo gravado: "+ nomeArquivo);
                    
                    json.put("cmd", "put_req");
                    json.put("file", nomeArquivo);
                    json.put("hash", hashDoArquivo); //dps adicionamos
                    json.put("value", base64);
                    
                    escritor.write(json.toString() + "\n");
                    escritor.flush();
                    System.out.println("Arquivo enviado com sucesso!");
                    
                    String respostaStr = leitor.readLine();
                    JSONObject respostaJson = new JSONObject(respostaStr);
                    
                    if(respostaJson.getString("cmd").equalsIgnoreCase("put_resp")){
                        String nome = respostaJson.getString("file");
                        String status = respostaJson.getString("status");
                        if(status.equalsIgnoreCase("ok")){
                            System.out.println("Upload do arquivo '"+nome+"' concluido com sucesso!");
                        } else {
                            System.out.println("Falha ao enviar arquivo: "+ nome);
                        }
                    }
                    break;
                    
                case "get_req":
                    System.out.println("Digite o nome do arquivo para baixar: ");
                    String nomeArquivoGet = scanner.nextLine();
                    json.put("cmd", "get_req");
                    json.put("file", nomeArquivoGet);
                    
                    escritor.write(json.toString()+"\n");
                    escritor.flush();
                    System.out.println("Pedido de download enviado.");
                    
                    File pastaCliente = new File("client_files");
                    if (!pastaCliente.exists()){
                        pastaCliente.mkdirs();
                    }
                    
                    String respostaGet = leitor.readLine();
                    JSONObject getJson = new JSONObject(respostaGet);
                    
                    if(getJson.getString("cmd").equalsIgnoreCase("get_resp")){
                        String nome = getJson.getString("file");
                        String hash = getJson.getString("hash");
                        String base64get = getJson.getString("value");
                        
                        byte[] bytesGet = Base64.getDecoder().decode(base64get);
                        
                        String hashCalculado = gerarHahsSHA256(bytesGet);
                        if(!hash.equalsIgnoreCase(hashCalculado)){
                            System.out.println("Aviso: O hash nao bate, arquivo pode ter sido corrompido.");
                        }
                        
                        File destino = new File(pastaCliente, nome);
                        Files.write(destino.toPath(), bytesGet);
                        
                        System.out.println("Arquivo '"+nome+"' salvo com sucesso em: '"+destino.getAbsolutePath()+"'.");
                    }
                    
                    break;
                default:
                    System.out.println("Comando invalido!");
                    return;
            }
            
            //envia a mensagem:
            escritor.write(json.toString() + "\n");
            escritor.flush(); // força o envio imediato dos dados
            
            String resposta = leitor.readLine();
            System.out.println("Resposta do servidor: " + resposta);
            
            escritor.close();
            escritorStream.close();
            socket.close();
            leitor.close();
            inputStream.close();
            
        } catch (Exception e) {
            System.out.println("Erro no cliente: "+e.getMessage());
        }
    }
    public static String gerarHahsSHA256(byte[] dados){
        try{
            //algoritmo "SHA-256" é um tipo de função de hash criptográfica que
            //gera uma impressão digital de 256 bits
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashByte = digest.digest(dados); // realmente digere e processa
            //os bytes e retorna um array de bytes, porem ainda nao esta legivel
            
            //converte bytes do hash para uma string hexadecimal
            StringBuilder sb = new StringBuilder();
            for (byte b : hashByte){
                //percorre cada byte do hash
                sb.append(String.format("%02x", b)); 
                // %x -> coverte pra hexad
                //02 -> força dois digitos, ex: 0a ao inves de a
                //append monta a string final
            }
            return sb.toString(); //retorna hash pronto
        }catch (NoSuchAlgorithmException e){
            //caso não tenha suporte para o algoritmo é lançado esse erro
            System.out.println("Erro: algoritmo de hash nao encontrado.");
            return null;
        }
    }
}
