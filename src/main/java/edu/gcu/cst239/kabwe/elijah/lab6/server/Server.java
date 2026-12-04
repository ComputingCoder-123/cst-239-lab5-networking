package edu.gcu.cst239.kabwe.elijah.lab6.server;

import edu.gcu.cst239.kabwe.elijah.lab6.service.DataService;
import edu.gcu.cst239.kabwe.elijah.lab6.service.ParserService;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private final ParserService parserService;

    public Server(DataService dataService, ParserService parserService) {
        this.parserService = parserService;
    }

    public void start(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                Runnable worker = new ServerWorker(clientSocket, parserService);
                new Thread(worker).start();
            }
        } catch (IOException e) {
            System.err.println("Server stopped: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        int port = 5050;
        DataService sharedDataService = new DataService();
        ParserService parserService = new ParserService(sharedDataService);
        new Server(sharedDataService, parserService).start(port);
    }
}
