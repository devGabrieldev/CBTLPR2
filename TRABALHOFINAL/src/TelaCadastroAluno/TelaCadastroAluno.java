package TelaCadastroAluno;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TelaCadastroAluno extends JFrame {

    private JTextField txtNome;
    private JTextField txtIdade;
    private JTextField txtPeso;
    private JTextField txtAltura;
    private JTextField txtObjetivo;

    private JButton btnIncluir;
    private JButton btnLimpar;
    private JButton btnApresentaDados;
    private JButton btnSair;

    public TelaCadastroAluno() {
        setTitle("Cadastro de Aluno - Academia");
        setSize(450, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel painelCampos = new JPanel(new GridLayout(5, 2, 10, 10));
        painelCampos.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        painelCampos.add(new JLabel("Nome:"));
        txtNome = new JTextField();
        painelCampos.add(txtNome);

        painelCampos.add(new JLabel("Idade:"));
        txtIdade = new JTextField();
        painelCampos.add(txtIdade);

        painelCampos.add(new JLabel("Peso (kg):"));
        txtPeso = new JTextField();
        painelCampos.add(txtPeso);

        painelCampos.add(new JLabel("Altura (m):"));
        txtAltura = new JTextField();
        painelCampos.add(txtAltura);

        painelCampos.add(new JLabel("Objetivo:"));
        txtObjetivo = new JTextField();
        painelCampos.add(txtObjetivo);

        add(painelCampos, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));

        btnIncluir = new JButton("Incluir");
        btnLimpar = new JButton("Limpar");
        btnApresentaDados = new JButton("Apresenta Dados");
        btnSair = new JButton("Sair");

        painelBotoes.add(btnIncluir);
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnApresentaDados);
        painelBotoes.add(btnSair);

        add(painelBotoes, BorderLayout.SOUTH);

        configurarEventos();
    }

    private void configurarEventos() {
        btnIncluir.addActionListener(e -> incluirAluno());
        btnLimpar.addActionListener(e -> limparCampos());
        btnApresentaDados.addActionListener(e -> apresentarDadosJson());
        btnSair.addActionListener(e -> System.exit(0));
    }

    private void incluirAluno() {
        if (txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo Nome é obrigatório!", "Atenção", JOptionPane.WARNING_MESSAGE);
            txtNome.requestFocus();
            return;
        }
        if (txtIdade.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo Idade é obrigatório!", "Atenção", JOptionPane.WARNING_MESSAGE);
            txtIdade.requestFocus();
            return;
        }
        if (txtPeso.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo Peso é obrigatório!", "Atenção", JOptionPane.WARNING_MESSAGE);
            txtPeso.requestFocus();
            return;
        }
        if (txtAltura.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo Altura é obrigatório!", "Atenção", JOptionPane.WARNING_MESSAGE);
            txtAltura.requestFocus();
            return;
        }

        int idade;
        float peso;
        float altura;

        try {
            idade = Integer.parseInt(txtIdade.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "A Idade deve ser um número inteiro válido! Verifique e tente novamente!", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
            txtIdade.requestFocus();
            return;
        }

        if (idade < 14 || idade > 120) {
            JOptionPane.showMessageDialog(this, "Valor inválido para Idade! Verifique e tente novamente!", "Valor Inválido", JOptionPane.WARNING_MESSAGE);
            txtIdade.requestFocus();
            return;
        }

        try {
            peso = Float.parseFloat(txtPeso.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "O Peso deve ser um número válido (ex: 75.5)!", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
            txtPeso.requestFocus();
            return;
        }

        if (peso <= 20 || peso > 400) {
            JOptionPane.showMessageDialog(this, "Valor inválido para Peso! Verifique e tente novamente!", "Peso Inválido", JOptionPane.WARNING_MESSAGE);
            txtPeso.requestFocus();
            return;
        }

        try {
            altura = Float.parseFloat(txtAltura.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor inválido para Altura, tente usar ' . ' ou ' , ' ! \nVerifique e tente novamente!", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
            txtAltura.requestFocus();
            return;
        }

        if (altura < 0.50f || altura > 2.50f) {
            JOptionPane.showMessageDialog(this, "Valor inválido para Altura, tente usar ' . ' ou ' , ' ! \nVerifique e tente novamente!", "Erro de Formato", JOptionPane.WARNING_MESSAGE);
            txtAltura.requestFocus();
            return;
        }

        String sql = "INSERT INTO ALUNOS (NOME, IDADE, PESO, ALTURA, OBJETIVO) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txtNome.getText().trim());
            stmt.setInt(2, idade);
            stmt.setFloat(3, peso);
            stmt.setFloat(4, altura);

            String objetivo = txtObjetivo.getText().trim();
            if (objetivo.isEmpty()) {
                stmt.setNull(5, java.sql.Types.VARCHAR);
            } else {
                stmt.setString(5, objetivo);
            }

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Aluno cadastrado com sucesso!");
            limparCampos();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar no banco de dados: " + ex.getMessage(), "Erro de Banco", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        txtNome.setText("");
        txtIdade.setText("");
        txtPeso.setText("");
        txtAltura.setText("");
        txtObjetivo.setText("");
        txtNome.requestFocus();
    }

    private void apresentarDadosJson() {
        String nome = txtNome.getText();
        int idade = txtIdade.getText().isEmpty() ? 0 : Integer.parseInt(txtIdade.getText());
        float peso = txtPeso.getText().isEmpty() ? 0.0f : Float.parseFloat(txtPeso.getText().replace(",", "."));
        float altura = txtAltura.getText().isEmpty() ? 0.0f : Float.parseFloat(txtAltura.getText().replace(",", "."));
        String objetivo = txtObjetivo.getText();

        String json = String.format(
            "{\n" +
            "  \"nome\": \"%s\",\n" +
            "  \"idade\": %d,\n" +
            "  \"peso\": %.2f,\n" +
            "  \"altura\": %.2f,\n" +
            "  \"objetivo\": \"%s\"\n" +
            "}",
            nome, idade, peso, altura, objetivo
        );

        JOptionPane.showMessageDialog(this, json, "Dados em JSON", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaCadastroAluno().setVisible(true);
        });
    }
}
