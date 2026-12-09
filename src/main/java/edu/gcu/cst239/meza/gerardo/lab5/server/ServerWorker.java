package edu.gcu.cst239.meza.gerardo.lab5.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import edu.gcu.cst239.meza.gerardo.lab5.service.ParserService;

public class ServerWorker implements Runnable {
    private final Socket socket;
    private final ParserService parserService;

    public ServerWorker(Socket socket, ParserService parserService) {
        this.socket = socket;
        this.parserService = parserService;
    }

    @Override
    public void run() {
        System.out.println("Client connected: " + socket.getRemoteSocketAddress());

        try (socket;
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter output = new PrintWriter(
                     socket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            String message;
            while ((message = input.readLine()) != null) {
                if (message.equals(".")) {
                    output.println("Goodbye");
                    break;
                }

                output.println(parserService.processMessage(message));
            }
        } catch (IOException ex) {
            System.err.println("Client error: " + ex.getMessage());
        } finally {
            System.out.println("Client disconnected: " + socket.getRemoteSocketAddress());
        }
    }
}