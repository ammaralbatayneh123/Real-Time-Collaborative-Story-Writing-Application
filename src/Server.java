import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class Server {
    private final ServerSocket serverSocket;
    private final Map<String, ClientHandler> connectedClients = new HashMap<>();
    private final StringBuilder story = new StringBuilder();
    private String currentActiveClient;

    public Server(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }

    public synchronized void addConnectedClient(ClientHandler clientHandler) {
        connectedClients.put(clientHandler.getUsername(), clientHandler);
        if (connectedClients.size() == 1) {
            currentActiveClient = clientHandler.getUsername();
        }
    }

    public synchronized void removeConnectedClient(ClientHandler clientHandler) {
        connectedClients.remove(clientHandler.getUsername());
    }

    public synchronized ClientHandler getCurrentActiveClient() {
        return connectedClients.get(currentActiveClient);
    }

    public synchronized void assignNextClientTurn() {
        String[] clientUsernames = connectedClients.keySet().toArray(new String[0]);
        int currentClientIndex = getCurrentClientIndex(clientUsernames, currentActiveClient);
        int nextClientIndex = (currentClientIndex + 1) % clientUsernames.length;
        currentActiveClient = clientUsernames[nextClientIndex];
    }

    private int getCurrentClientIndex(String[] clientUsernames, String clientUsername) {
        for (int clientIndex = 0; clientIndex < clientUsernames.length; clientIndex++) {
            if (clientUsernames[clientIndex].equals(clientUsername)) {
                return clientIndex;
            }
        }
        return -1;
    }

    public synchronized String getStory() {
        return story.toString();
    }

    public synchronized void setStory(String story) {
        this.story.append(story).append(" ");
    }

    public synchronized Map<String, ClientHandler> getConnectedClients() {
        return connectedClients;
    }

    public void startServer() {
        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected");
                ClientHandler clientHandler = new ClientHandler(socket, this);
                Thread clientThread = new Thread(clientHandler);
                clientThread.start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
