/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comp3334.proje;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;



public class LoadBalancer {
    private static final int SERVER_PORT = 5000;  // Sunucu kayıt portu
    private static final int CLIENT_PORT = 4000;  // İstemci bağlantı portu
    private static final int TIMEOUT_MS = 5000;   // Sunucuya bağlantı süresi


    private static final List<ServerInfo> staticServers = new ArrayList<>();
    private static int rrIndex = 0; // round-robin için

    public static void main(String[] args) throws IOException {
        ExecutorService pool = Executors.newFixedThreadPool(10);

        // 1. Sunuculardan gelen JOIN mesajlarını dinleme
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {
                System.out.println("Listening for server JOINs on port " + SERVER_PORT);
                while (true) {
                    Socket socket = serverSocket.accept();
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String line = in.readLine(); // örn: JOIN 127.0.0.1 6000 static
                    System.out.println("Received: " + line);
                    handleJoin(line);
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();

        // 2. İstemcilerden gelen bağlantıyı dinleme
        try (ServerSocket clientSocket = new ServerSocket(CLIENT_PORT)) {
            System.out.println("Listening for clients on port " + CLIENT_PORT);
            while (true) {
                Socket socket = clientSocket.accept();
                pool.execute(() -> handleClient(socket));
            }
        }
    }

    private static void handleJoin(String line) {
        try {
            String[] parts = line.split(" ");
            if (!parts[0].equals("JOIN")) return;

            String ip = parts[1];
            int port = Integer.parseInt(parts[2]);
            String strategy = parts[3];

            }

            System.out.println("Server joined: " + ip + ":" + port + " [" + strategy + "]");

        } catch (Exception e) {
            System.err.println("Invalid JOIN message.");
        }
    }

    private static void handleClient(Socket clientSocket) {

            try (
                Socket serverSocket = new Socket();
            ) {
                serverSocket.connect(new InetSocketAddress(server.ip, server.port), TIMEOUT_MS);

                // istemci bağlantısını sunucuya yönlendirme
                forwardConnection(clientSocket, serverSocket);

            } catch (IOException e) {
                System.out.println("Server unreachable. Removing: " + server.ip + ":" + server.port);
                synchronized (staticServers) {
                    staticServers.remove(server);
                }
                clientSocket.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static void forwardConnection(Socket clientSocket, Socket serverSocket) {
        try {
            // Veri yönlendirme (çift yönlü)
            Thread t1 = new Thread(() -> pipe(clientSocket, serverSocket));
            Thread t2 = new Thread(() -> pipe(serverSocket, clientSocket));
            t1.start();
            t2.start();
            t1.join();
            t2.join();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void pipe(Socket inSocket, Socket outSocket) {
        try (
            InputStream in = inSocket.getInputStream();
            OutputStream out = outSocket.getOutputStream()
        ) {
            byte[] buffer = new byte[4096];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
                out.flush();
            }
        } catch (IOException e) {
            
        }
    }
}

