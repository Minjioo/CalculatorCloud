import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalculatorClient {
    public static void main(String[] args) {
        String cfgPath = "server_info.dat";          // default config path
        if (args.length >= 1) cfgPath = args[0];

        ServerConfig cfg = ServerConfig.load(cfgPath);

        try (Socket socket = new Socket(cfg.getHost(), cfg.getPort());
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("[Client] Connected to " + cfg.getHost() + ":" + cfg.getPort());
            System.out.println("Enter request in format: CALC OP A B  (e.g., CALC ADD 10 20)");
            System.out.println("Type QUIT to exit.");

            while (true) {
                System.out.print("> ");
                String line = sc.nextLine();
                if (line == null) break;
                out.println(line);
                if (line.equalsIgnoreCase("QUIT")) break;

                String resp = in.readLine();
                if (resp == null) {
                    System.out.println("[Client] Server closed.");
                    break;
                }
                System.out.println(resp);
            }
        } catch (IOException e) {
            System.err.println("[Client] IO error: " + e.getMessage());
        }
    }
}
