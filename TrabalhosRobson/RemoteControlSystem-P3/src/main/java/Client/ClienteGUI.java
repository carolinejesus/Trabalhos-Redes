package Client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class ClienteGUI extends JFrame {
    private Cliente cliente;
    private DefaultListModel<String> modeloLista;
    private JList<String> listaDispositivos;
    private JTextArea areaLog;
    
    private JTextField campoNovoValor;
    private JButton btnAlterarEstado;
    
    private JTextField campoIntervalo;
    private JButton btnIniciarMonitoramento;
    private volatile boolean monitorando = false;


    public ClienteGUI() {
        super("Monitor de Dispositivos");
        cliente = new Cliente();
        cliente.setLogCallback(this::log);


        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Lista de dispositivos
        modeloLista = new DefaultListModel<>();
        listaDispositivos = new JList<>(modeloLista);
        JScrollPane scrollLista = new JScrollPane(listaDispositivos);

        // Área de log
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setPreferredSize(new Dimension(100, 150));

        // Botões
        JButton btnListar = new JButton("Listar Dispositivos");
        JButton btnVerEstado = new JButton("Ver Estado");
        btnAlterarEstado = new JButton("Alterar Estado");
        campoNovoValor = new JTextField(10);
        
        btnAlterarEstado.addActionListener((ActionEvent e)->{
            String selecionado = listaDispositivos.getSelectedValue();
            String novoValor = campoNovoValor.getText().trim();
            
            if (selecionado == null){
                log("Selecione um dispositivo primeiro.");
            } else if (novoValor.isEmpty()){
                log ("Digite um novo valor para alterar.");
            } else {
                cliente.alterarValor(selecionado, novoValor);
                campoNovoValor.setText("");
            }
            
            try{
                Thread.sleep(200);
            } catch (InterruptedException ex){
                Thread.currentThread().interrupt();
            }
        });
        
        JPanel painelMonitoramento = new JPanel();
        campoIntervalo = new JTextField(5);
        btnIniciarMonitoramento = new JButton("Iniciar Monitoramento");
        
        painelMonitoramento.add(new JLabel("Intervalo (segundos):"));
        painelMonitoramento.add(campoIntervalo);
        painelMonitoramento.add(btnIniciarMonitoramento);
        
        btnIniciarMonitoramento.addActionListener(e -> {
           if(monitorando){
               monitorando = false;
               btnIniciarMonitoramento.setText("Iniciar monitoramento");
               log("Monitoramento parado.");
           } else {
               try{
                   int intervalo = Integer.parseInt(campoIntervalo.getText());
                   if (intervalo <= 0) throw  new NumberFormatException();
                   
                   monitorando = true;
                   btnIniciarMonitoramento.setText("Parar monitoramento.");
                   
                   new Thread(() -> {
                      while (monitorando){
                          cliente.solicitarEstadoDispositivo("all");
                          try{
                              Thread.sleep(intervalo * 1000);
                          } catch (InterruptedException ex){
                              Thread.currentThread().interrupt();
                          }
                      } 
                   }).start();     
                   log("Monitoramento iniciado a cada "+ intervalo + " segundos.");
               } catch (NumberFormatException ex){
                   JOptionPane.showMessageDialog(this, "Digite um intervalo valido (numero inteiro positivo.");
               }
           }
        });
        

        // Painel de botões
        JPanel painelBotoes = new JPanel();
        painelBotoes.add(btnListar);
        painelBotoes.add(btnVerEstado);
        painelBotoes.add(new JLabel("Novo valor: "));
        painelBotoes.add(campoNovoValor);
        painelBotoes.add(btnAlterarEstado);

        // Ações dos botões
        btnListar.addActionListener((ActionEvent e) -> {
            cliente.solicitarListaDispositivos();
            atualizarLista(cliente.listaDispositivos);
            log("Dispositivos listados.");
        });

        btnVerEstado.addActionListener((ActionEvent e) -> {
            String selecionado = listaDispositivos.getSelectedValue();
            if (selecionado != null) {
                cliente.solicitarEstadoDispositivo(selecionado);
            } else {
                log("Nenhum dispositivo selecionado.");
            }
        });

        // Adicionando tudo na tela
        add(painelBotoes, BorderLayout.NORTH);
        add(scrollLista, BorderLayout.CENTER);
        add(scrollLog, BorderLayout.SOUTH);
        add(painelMonitoramento, BorderLayout.EAST);
    }

    private void atualizarLista(List<String> dispositivos) {
        modeloLista.clear();
        for (String item : dispositivos) {
            modeloLista.addElement(item);
        }
    }

    private void log(String texto) {
        areaLog.append(texto + "\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ClienteGUI().setVisible(true);
        });
    }
}
