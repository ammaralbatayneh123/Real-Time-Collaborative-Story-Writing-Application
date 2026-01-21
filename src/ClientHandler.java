import java.io.*;
import java.net.Socket;
import java.util.Map;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Server server;
    private final BufferedReader bufferedReader;
    private final BufferedWriter bufferedWriter;
    private String username;
    private boolean isTheClientNotified = false;

    public ClientHandler(Socket socket, Server server) {
        try {
            this.socket = socket;
            this.server = server;
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getUsername() {
        return username;
    }

    private void sendMessageToSingleClient(String message) throws IOException {
        bufferedWriter.write(message);
        bufferedWriter.newLine();
        bufferedWriter.flush();
    }

    private void sendMessageToAllClients(String message) {
        Map<String, ClientHandler> connectedClients = server.getConnectedClients();
        for (ClientHandler connectedClient : connectedClients.values()) {
            try {
                connectedClient.sendMessageToSingleClient(message);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void run() {
        try {

            username = bufferedReader.readLine();
            server.addConnectedClient(this);
            sendMessageToAllClients("(server): " + username + " has connected\n" + server.getStory());

            if (server.getCurrentActiveClient() != this) {
                sendMessageToSingleClient("(server): we will notify you when your turn has come");
            }

            while (socket.isConnected()) {
                ClientHandler currentClient = server.getCurrentActiveClient();
                if (currentClient == this) {
                    if (!isTheClientNotified) {
                        sendMessageToSingleClient("(server): its your turn now");
                        isTheClientNotified = true;
                    }

                    String receivedWord = bufferedReader.readLine();
                    server.setStory(receivedWord);
                    sendMessageToAllClients("(story updated by " + username + "): " + server.getStory() + " ");
                    server.assignNextClientTurn();
                }
                else {
                    if (isTheClientNotified) {
                        sendMessageToSingleClient("(server): we will notify you when your turn has come");
                        isTheClientNotified = false;
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            server.removeConnectedClient(this);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
