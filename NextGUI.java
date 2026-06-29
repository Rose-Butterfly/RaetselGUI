import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import java.util.StringJoiner;

public class NextGUI extends JFrame {
    private static final String DEFAULT_KEY = "952700";
    private static final String SYMBOLS = ".,?!'\"-;:()[]{} _/\\*&%$#@+=<>~^|0123456789";

    private JTabbedPane tabbedPane;
    private JTextArea decryptInputTextArea;

    public NextGUI() {
        setTitle("[NextGUI] 全面文字动态加密系统");
        setSize(680, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("  🔑 文本加密端 (TryA)  ", createEncryptPanel());
        tabbedPane.addTab("  🔓 密文解密端 (TryB)  ", createDecryptPanel());

        add(tabbedPane);
    }

    private JPanel createEncryptPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel inputLabel = new JLabel("请输入原文 (支持数字、大小写、常用标点，可直接按Enter换行):");
        inputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(inputLabel);
        panel.add(Box.createVerticalStrut(5));

        JTextArea inputTextArea = new JTextArea(6, 50);
        inputTextArea.setLineWrap(true);
        inputTextArea.setWrapStyleWord(true);
        JScrollPane inputScroll = new JScrollPane(inputTextArea);
        inputScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        panel.add(inputScroll);
        panel.add(Box.createVerticalStrut(12));

        JLabel keyLabel = new JLabel("请输入数字密钥 (留空则使用默认密钥 " + DEFAULT_KEY + "):");
        keyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(keyLabel);
        panel.add(Box.createVerticalStrut(5));

        JTextField keyTextField = new JTextField();
        keyTextField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        keyTextField.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(keyTextField);
        panel.add(Box.createVerticalStrut(12));

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton copyButton = new JButton("一键复制密文");
        JButton copyToDecryptButton = new JButton("复制转去解密");
        copyButton.setEnabled(false);
        copyToDecryptButton.setEnabled(false);
        leftButtons.add(copyButton);
        leftButtons.add(Box.createHorizontalStrut(10));
        leftButtons.add(copyToDecryptButton);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton encryptButton = new JButton("执行内容加密");
        rightButtons.add(encryptButton);

        controlPanel.add(leftButtons, BorderLayout.WEST);
        controlPanel.add(rightButtons, BorderLayout.EAST);
        panel.add(controlPanel);
        panel.add(Box.createVerticalStrut(12));

        JLabel outputLabel = new JLabel("生成的综合混淆密文:");
        outputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(outputLabel);
        panel.add(Box.createVerticalStrut(5));

        JTextArea outputTextArea = new JTextArea(6, 50);
        outputTextArea.setLineWrap(true);
        outputTextArea.setEditable(false);
        outputTextArea.setBackground(new Color(245, 245, 245));
        JScrollPane outputScroll = new JScrollPane(outputTextArea);
        outputScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        outputScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        panel.add(outputScroll);

        encryptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String plainText = inputTextArea.getText();
                String inputKey = keyTextField.getText().trim();
                String finalKey = inputKey.isEmpty() ? DEFAULT_KEY : inputKey;

                if (plainText == null || plainText.isEmpty()) {
                    JOptionPane.showMessageDialog(NextGUI.this, "提示：输入不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (!plainText.matches("[a-zA-Z0-9 .,?!'\"\\-;:()\\[\\]{}_/\\\\*&%$#@+=<>~^|\n]+")) {
                    JOptionPane.showMessageDialog(NextGUI.this, "错误：包含未备案的非法字符，请重新输入！", "安全拦截", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (!finalKey.matches("\\d+")) {
                    JOptionPane.showMessageDialog(NextGUI.this, "错误：密钥必须是纯数字！", "密钥错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String cipherText = encrypt(plainText, finalKey);
                outputTextArea.setText(cipherText);
                copyButton.setEnabled(true);
                copyToDecryptButton.setEnabled(true);
            }
        });

        copyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String cipherText = outputTextArea.getText();
                if (!cipherText.isEmpty()) {
                    StringSelection stringSelection = new StringSelection(cipherText);
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
                    JOptionPane.showMessageDialog(NextGUI.this, "密文已成功复制到系统剪贴板！", "复制成功", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        copyToDecryptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String cipherText = outputTextArea.getText();
                if (!cipherText.isEmpty()) {
                    StringSelection stringSelection = new StringSelection(cipherText);
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
                    decryptInputTextArea.setText(cipherText);
                    tabbedPane.setSelectedIndex(1);
                }
            }
        });

        return panel;
    }

    private JPanel createDecryptPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel inputLabel = new JLabel("请输入待解密的密文段落 (以连字符 '-' 分割的数据流):");
        inputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(inputLabel);
        panel.add(Box.createVerticalStrut(5));

        decryptInputTextArea = new JTextArea(6, 50);
        decryptInputTextArea.setLineWrap(true);
        JScrollPane cipherScroll = new JScrollPane(decryptInputTextArea);
        cipherScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        cipherScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        panel.add(cipherScroll);
        panel.add(Box.createVerticalStrut(12));

        JLabel keyLabel = new JLabel("请输入匹配的数字密钥 (留空则使用默认密钥 " + DEFAULT_KEY + "):");
        keyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(keyLabel);
        panel.add(Box.createVerticalStrut(5));

        JTextField keyTextField = new JTextField();
        keyTextField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        keyTextField.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(keyTextField);
        panel.add(Box.createVerticalStrut(12));

        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton copyPlainButton = new JButton("复制解密内容");
        copyPlainButton.setEnabled(false);
        leftButtons.add(copyPlainButton);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton decryptButton = new JButton("执行反向解密");
        rightButtons.add(decryptButton);

        controlPanel.add(leftButtons, BorderLayout.WEST);
        controlPanel.add(rightButtons, BorderLayout.EAST);
        panel.add(controlPanel);
        panel.add(Box.createVerticalStrut(12));

        JLabel outputLabel = new JLabel("解密还原的明文原文:");
        outputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(outputLabel);
        panel.add(Box.createVerticalStrut(5));

        JTextArea plainTextArea = new JTextArea(6,
