import java.io.*;
import java.net.*;

class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String clientName;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("Digite seu nome:");
            clientName = in.readLine();
            
            if (clientName == null || clientName.trim().isEmpty()) {
                clientName = "Anônimo";
            }

            System.out.println(clientName + " conectou-se ao chat");
            ChatServer.broadcast(clientName + " entrou no chat", this);

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("sair")) {
                    break;
                }
                System.out.println(clientName + ": " + message);
                ChatServer.broadcast(clientName + ": " + message, this);
            }
        } catch (IOException e) {
            System.err.println("Erro com cliente " + clientName + ": " + e.getMessage());
        } finally {
            disconnect();
        }
    }

    void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private void disconnect() {
        try {
            ChatServer.removeClient(this);
            System.out.println(clientName + " desconectou-se");
            ChatServer.broadcast(clientName + " saiu do chat", this);
            
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Erro ao desconectar: " + e.getMessage());
        }
    }
}
