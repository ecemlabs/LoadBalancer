
package comp3334.proje;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


public class Server {
    private static final String LOAD_BALANCER_HOST = "localhost";
    private static final int LOAD_BALANCER_PORT = 5000;

    private static List<String> files = Arrays.asList("file1.txt", "file2.txt", "file3.txt");

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java Server <port> -v <static|dynamic>");
            return;
        }

        int serverPort = Integer.parseInt(args[0]);
        String strategy = args[2]; // -v static or -v dynamic

        try {
            // 1. Load Balancer'a "join" mesajı gönderme
            Socket lbSocket = new Socket(LOAD_BALANCER_HOST, LOAD_BALANCER_PORT);
            PrintWriter lbOut = new PrintWriter(lbSocket.getOutputStream(), true);
            lbOut.println("JOIN " + InetAddress.getLocalHost().getHostAddress() + " " + serverPort + " " + strategy);
            lbSocket.close();
            System.out.println("Joined load balancer using strategy: " + strategy);

            // 2. Server socket oluşturma, client'ları dinleme
            ServerSocket serverSocket = new ServerSocket(serverPort);
            System.out.println("Server listening on port " + serverPort);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String request = in.readLine();
            System.out.println("Received request: " + request);

            if (request.equals("LIST")) {
                for (String file : files) {
                    out.println(file);
                }
                out.println("END");

            } else if (request.startsWith("GET ")) {
                String fileName = request.substring(4).trim();
                if (files.contains(fileName)) {
                    out.println("FILE_CONTENT of " + fileName);
                } else {
                    out.println("ERROR: File not found");
                }

            } else if (request.startsWith("COMP ")) {
                int seconds = Integer.parseInt(request.substring(5).trim());
                out.println("STARTING COMP for " + seconds + " seconds");
                Thread.sleep(seconds * 1000);
                out.println("COMPLETE");

            } else if (request.equals("STREAM")) {
                for (int i = 0; i < 10; i++) {
                    out.println("Streaming data chunk " + (i + 1));
                    Thread.sleep(1000); // 1 saniye arayla veri gönderme
                }
                out.println("STREAM END");

            } else {
                out.println("ERROR: Unknown request");
            }

        } catch (IOException | InterruptedException e) {
        }
    }
}
