import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.io.*;
import java.net.Socket;

public class Form1 extends JFrame {
    private JButton sendButton;
    private JTextArea textArea1;
    private JTextField txtMessage;
    private JTextField txtName;
    private JPanel MainPanel;
    private JButton connectButton;
    private JLabel characterCounterLabel;
    private final Socket socket;
    private final BufferedReader bufferedReader;
    private final BufferedWriter bufferedWriter;
    private String username;

    public Form1() throws IOException {
        socket = new Socket("localhost", 7000);
        this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

        sendButton.addActionListener(e -> {
            try {
                sendMessage();
                receiveMessage();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }

        });
        connectButton.addActionListener(e -> {
            try {
                receiveMessage();
                if (socket.isConnected()){
                    if (!txtName.getText().isEmpty()){
                        username = txtName.getText();
                        bufferedWriter.write(username);
                        bufferedWriter.newLine();
                        bufferedWriter.flush();
                    }
                    else {
                        JOptionPane.showMessageDialog(null, "you must enter a username!");
                    }
                }
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            txtName.setEnabled(false);
            connectButton.setEnabled(false);
        });

        txtMessage.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateCharactersCount();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateCharactersCount();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateCharactersCount();
            }
        });
    }

    private void updateCharactersCount() {
        final int MAXIMUM_NUMBER_OF_CHARACTERS = 50;
        int remainingCharacters = MAXIMUM_NUMBER_OF_CHARACTERS - txtMessage.getText().length();
        remainingCharacters = Math.max(0, remainingCharacters);
        characterCounterLabel.setText(remainingCharacters + "/50");
    }

    private void sendMessage() throws IOException {
        if (socket.isConnected()){
            if (!txtMessage.getText().isEmpty()){
                if (txtMessage.getText().length() <= 50){
                    String word = txtMessage.getText();
                    bufferedWriter.write(word);
                    bufferedWriter.newLine();
                    bufferedWriter.flush();
                    txtMessage.setText("");
                }
                else {
                    JOptionPane.showMessageDialog(null, "you exceeded the maximum amount of characters");
                }
            }
            else {
                JOptionPane.showMessageDialog(null, "the text field is empty!");
            }
        }
    }
    private void receiveMessage() {
        new Thread(() -> {
            while (socket.isConnected()){
                try {
                    String updatedStoryFromUser = bufferedReader.readLine();
                    textArea1.append(" " + updatedStoryFromUser + " " + "\n");
                    txtMessage.setText("");

                    if (updatedStoryFromUser.equals("(server): we will notify you when your turn has come")){
                        txtMessage.setEnabled(false);
                        sendButton.setEnabled(false);
                    }
                    else if (updatedStoryFromUser.equals("(server): its your turn now")) {
                        JOptionPane.showMessageDialog(null, "your turn");
                        txtMessage.setEnabled(true);
                        sendButton.setEnabled(true);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    public static void main(String[] args) throws IOException {
        Form1 form1 = new Form1();
        form1.setContentPane(form1.MainPanel);
        form1.setTitle("Client");
        form1.setSize(800,600);
        form1.setVisible(true);
        form1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form1.receiveMessage();
    }
}
