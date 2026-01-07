package org.Projetos;

import org.Projetos.model.Board;
import org.Projetos.model.Space;
import org.Projetos.model.enums.GameStatus;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class SudokuGUI extends JFrame {

    private final Board board;
    private final JTextField[][] cells = new JTextField[9][9];
    private final int BOARD_LIMIT = 9;

    public SudokuGUI() {
        // 1. Inicializa o Tabuleiro com dados de teste
        this.board = createSampleBoard();

        // 2. Configurações da Janela
        setTitle("Sudoku Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 700);
        setLayout(new BorderLayout());

        // 3. Painel do Tabuleiro (Grid 9x9)
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(9, 9));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 4. Criação das Células
        for (int row = 0; row < BOARD_LIMIT; row++) {
            for (int col = 0; col < BOARD_LIMIT; col++) {
                // Nota: Seu Board usa lista de Colunas, então o acesso é spaces.get(col).get(row)
                Space space = board.getSpaces().get(col).get(row);

                JTextField field = createCell(space, col, row);
                cells[col][row] = field;
                boardPanel.add(field);
            }
        }

        // 5. Painel de Botões
        JPanel buttonPanel = new JPanel();
        JButton checkButton = new JButton("Verificar Status");
        JButton finishButton = new JButton("Finalizar Jogo");
        JButton clearButton = new JButton("Limpar Tentativas");

        checkButton.addActionListener(e -> checkGameStatus());
        finishButton.addActionListener(e -> finishGame());
        clearButton.addActionListener(e -> clearMutableCells());

        buttonPanel.add(checkButton);
        buttonPanel.add(finishButton);
        buttonPanel.add(clearButton);

        // Adiciona painéis à janela
        add(boardPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null); // Centraliza na tela
    }

    private JTextField createCell(Space space, int col, int row) {
        JTextField field = new JTextField();
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setFont(new Font("Arial", Font.BOLD, 20));

        // Estilização baseada em blocos 3x3 para visual clássico
        int top = (row % 3 == 0) ? 2 : 1;
        int left = (col % 3 == 0) ? 2 : 1;
        int bottom = (row == 8) ? 2 : 1;
        int right = (col == 8) ? 2 : 1;
        field.setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK));

        // Lógica de Célula Fixa vs Editável
        if (space.isFixed()) {
            field.setText(String.valueOf(space.getActual()));
            field.setEditable(false);
            field.setBackground(new Color(220, 220, 220)); // Cinza
            field.setForeground(Color.BLACK);
        } else {
            field.setBackground(Color.WHITE);
            // Se já tiver valor (ex: jogo carregado), preenche
            if (space.getActual() != null) {
                field.setText(String.valueOf(space.getActual()));
            }

            // Adiciona listener para capturar input do usuário
            field.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    try {
                        String text = field.getText();
                        if (text.isEmpty()) {
                            board.clearValue(col, row);
                        } else {
                            // Pega apenas o último caractere digitado se for número
                            int val = Integer.parseInt(text);
                            // Validação simples de 1-9
                            if (val >= 1 && val <= 9) {
                                board.changeValue(col, row, val);
                            } else {
                                // Se digitar numero invalido, limpa
                                field.setText("");
                                board.clearValue(col, row);
                            }
                        }
                    } catch (NumberFormatException ex) {
                        // Se digitar letra, limpa
                        field.setText("");
                        board.clearValue(col, row);
                    }
                }
            });
        }
        return field;
    }

    private void checkGameStatus() {
        GameStatus status = board.getStatus();
        boolean hasErrors = board.hasErrors();

        String message = "Status: " + status.getLabel();
        if (hasErrors) {
            message += "\nATENÇÃO: Existem erros no tabuleiro!";
        } else {
            message += "\nAté agora está tudo correto!";
        }

        JOptionPane.showMessageDialog(this, message);
    }

    private void finishGame() {
        if (board.gameIsFinished()) {
            JOptionPane.showMessageDialog(this, "PARABÉNS! Você venceu!");
        } else {
            String msg = "O jogo ainda não acabou.";
            if (board.hasErrors()) msg += "\nHá números incorretos.";
            if (board.getStatus() == GameStatus.INCOMPLETE) msg += "\nHá espaços vazios.";
            JOptionPane.showMessageDialog(this, msg);
        }
    }

    private void clearMutableCells() {
        int confirm = JOptionPane.showConfirmDialog(this, "Deseja limpar suas jogadas?", "Limpar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            board.reset();
            // Atualiza a GUI
            for (int col = 0; col < BOARD_LIMIT; col++) {
                for (int row = 0; row < BOARD_LIMIT; row++) {
                    Space s = board.getSpaces().get(col).get(row);
                    if (!s.isFixed()) {
                        cells[col][row].setText("");
                    }
                }
            }
        }
    }

    // --- MÉTODOS AUXILIARES PARA GERAR UM TABULEIRO FÁCIL PARA TESTE ---
    // Isso substitui a lógica de args do Main original para a interface abrir direto
    private Board createSampleBoard() {
        List<List<Space>> spaces = new ArrayList<>();

        // Mapa simples de um Sudoku resolvido (exemplo) para definir os "Expected"
        // Apenas para demonstração, preenchendo lógica diagonal básica e zeros
        int[][] solutionInfo = {
                {5,3,4,6,7,8,9,1,2},
                {6,7,2,1,9,5,3,4,8},
                {1,9,8,3,4,2,5,6,7},
                {8,5,9,7,6,1,4,2,3},
                {4,2,6,8,5,3,7,9,1},
                {7,1,3,9,2,4,8,5,6},
                {9,6,1,5,3,7,2,8,4},
                {2,8,7,4,1,9,6,3,5},
                {3,4,5,2,8,6,1,7,9}
        };

        // Vamos "esconder" alguns números para criar o jogo
        // Se fixed = true, o usuario não pode mexer.

        for (int col = 0; col < BOARD_LIMIT; col++) {
            List<Space> colList = new ArrayList<>();
            for (int row = 0; row < BOARD_LIMIT; row++) {
                int expected = solutionInfo[row][col]; // Invertido row/col pq array java é row-major

                // Lógica simples: Fixa alguns numeros aleatoriamente para teste
                // Aqui fixamos se a soma de row+col for par (apenas exemplo)
                boolean isFixed = (row + col) % 2 == 0;

                colList.add(new Space(expected, isFixed));
            }
            spaces.add(colList);
        }
        return new Board(spaces);
    }

    public static void main(String[] args) {
        // Iniciar na Thread de Eventos do Swing (padrão)
        SwingUtilities.invokeLater(() -> {
            new SudokuGUI().setVisible(true);
        });
    }
}