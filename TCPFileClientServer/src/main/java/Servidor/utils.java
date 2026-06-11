package Servidor;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class utils {

    public static String calcularHash(byte[] dados) throws Exception {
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
