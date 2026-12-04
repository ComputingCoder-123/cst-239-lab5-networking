package edu.gcu.cst239.kabwe.elijah.lab6.server;

import edu.gcu.cst239.kabwe.elijah.lab6.service.ParserService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ServerWorker implements Runnable {
    private final Socket clientSocket;
    private final ParserService parserService;

    public ServerWorker(Socket clientSocket, ParserService parserService) {
        this.clientSocket = clientSocket;
        this.parserService = parserService;
    }

    @Override
    public void run() {
        try (
                Socket socket = clientSocket;
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                if (".".equals(line.trim())) {
                    out.println("BYE");
                    break;
                }
                String response = parserService.handleCommand(line);
                out.println(response);
            }
        } catch (IOException exception) {
            System.err.println("Client session failed: " + exception.getMessage());
        }
    }
}
