package Servidor;

import Cliente.Client;
import java.io.BufferedReader; //lê os caracteres recebidos
import java.io.BufferedWriter;
import java.io.File;
import java.io.InputStreamReader; //converte os bytes recebidos
import java.io.OutputStreamWriter;
import java.net.ServerSocket; //cria o servidor e fica ouvindo
import java.net.Socket; //conexão real com o cliente
import java.nio.file.Files;
import java.util.Base64;
import org.json.JSONObject;

public class Server {
    public static void main(String[] args) {
        try{
            ServerSocket servidor = new ServerSocket(12345); //abre uma porta e começa a ouvir conexões TCP
            System.out.println("Servidor ouvindo na porta 12345....");
            Socket conexao = servidor.accept(); // espera conexao de algum cliente
            System.out.println("Servidor conectado!");
            
            //preparação para ler o que o cliente enviar:
            InputStreamReader entrada = new InputStreamReader(conexao.getInputStream()); //pega dados que esta vindo do cliente
            BufferedReader leitor = new BufferedReader(entrada); //lê os caracteres enviados pelo cliente
            String mensagem = leitor.readLine();//lê cada linha que o cliente mandou
            //interpreta e le a mensagem 
            JSONObject json = new JSONObject(mensagem);
            String cmd = json.getString("cmd").toLowerCase();
            System.out.println("Comando recebido: " + cmd);
            
            //prepara para enviar a resposta
            JSONObject resposta = new JSONObject();
            OutputStreamWriter escritorStream = new OutputStreamWriter(conexao.getOutputStream());
            BufferedWriter escritor = new BufferedWriter(escritorStream);
            
            switch(cmd){
                case "list_req":
                    File pasta = new File("server_files");
                    String[] nomesArquivos = pasta.list();
                    resposta = new JSONObject();
                    resposta.put("cmd", "list_resp");
                    resposta.put("files", nomesArquivos);
                    break;
                    
                case "put_req":
                    //extrai conteudo de base e hash
                    String nomeArquivo = json.getString("file");
                    String base64 = json.getString("value");
                    String hashArquivo = json.getString("hash");
                    
                    System.out.println("Arquivo recebido: " + nomeArquivo);
                    System.out.println("Hash recebido: " + hashArquivo);
                    
                    pasta = new File("server_files");
                    if (!pasta.exists()){
                        pasta.mkdirs(); //se a pasta nao existe, cria
                    }
                    //decodifica e salva
                    byte[] conteudoBytes = Base64.getDecoder().decode(base64);
                    File arquivoDestino = new File(pasta, nomeArquivo);
                    Files.write(arquivoDestino.toPath(), conteudoBytes);
                    System.out.println("Arquivo salvo com sucesso em "+arquivoDestino.getAbsolutePath()+"!");
                    
                    //manda a confirmacao
                    JSONObject response = new JSONObject();
                    response.put("cmd", "put_resp");
                    response.put("file", nomeArquivo);
                    response.put("status", "ok");
                    
                    escritor.write(response.toString());
                    escritor.flush(); //força o envio
                    break;
                    
                case "get_req":
                    String nomeArquivoGet = json.getString("file");
                    System.out.println("Cliente pediu o arquivo "+nomeArquivoGet);
                    
                    File arquivoGet = new File("server_files", nomeArquivoGet);
                    
                    if(arquivoGet.exists()){
                        byte[] conteudoBytesGet = Files.readAllBytes(arquivoGet.toPath());
                        String base64get = Base64.getEncoder().encodeToString(conteudoBytesGet);
                        String hashGet = Client.gerarHahsSHA256(conteudoBytesGet);
                        
                        JSONObject respostaGet = new JSONObject();
                        respostaGet.put("cmd", "get_resp");
                        respostaGet.put("file", nomeArquivoGet);
                        respostaGet.put("hash", hashGet);
                        respostaGet.put("value", base64get);
                        
                        escritor.write(respostaGet.toString());
                        escritor.flush();
                        System.out.println("Arquivo enviado com sucesso!");
                    } else {
                        System.out.println("Arquivo nao encontrado.");
                    }
                    
                    break;
                    
                    
                default:
                    resposta = new JSONObject();
                    resposta.put("cmd", "erro");
                    resposta.put("msg", "Comando nao reconhecido.");
                    break;
            }
            
            escritor.write(resposta.toString() + "\n");
            escritor.flush();
            
            leitor.close();
            entrada.close();
            conexao.close();
//            servidor.close();
            System.out.println("Servidor encerrado.");
            
        } catch (Exception e){
            System.out.println("Erro no servidor: " + e.getMessage());
        }
    }
}
