import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class CalculatorServer {
    private final int port;
    private final ExecutorService pool;

    public CalculatorServer(int port, int poolSize) {
        this.port = port;
        this.pool = Executors.newFixedThreadPool(poolSize);
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[Server] Listening on port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                pool.execute(new ClientHandler(client));
            }
        } finally {
            pool.shutdown();
        }
    }

    public static void main(String[] args) throws IOException {
        int port = 1234;      // default port
        int poolSize = 8;     // default thread pool size
        if (args.length >= 1) port = Integer.parseInt(args[0]);
        if (args.length >= 2) poolSize = Integer.parseInt(args[1]);
        new CalculatorServer(port, poolSize).start();
    }

    // Protocol: request "CALC OP A B" -> response "RESULT value" or "ERROR TYPE"
    static class ClientHandler implements Runnable {
        private final Socket socket;

        ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            String remote = socket.getRemoteSocketAddress().toString();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {

                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equalsIgnoreCase("QUIT")) break;      // optional: allow client to end
                    String response = process(line);
                    out.println(response);
                    System.out.println("[Server] " + remote + " :: " + line + " -> " + response);
                }
            } catch (Exception e) {
                System.err.println("[Server] Error handling " + remote + " : " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignore) {}
            }
        }

        private String process(String line) {
            try {
                String[] toks = line.trim().split("\\s+");
                if (toks.length != 4) return "ERROR INVALID_ARGUMENT_COUNT";
                if (!toks[0].equalsIgnoreCase("CALC")) return "ERROR UNKNOWN_COMMAND";

                String op = toks[1].toUpperCase();
                double a = Double.parseDouble(toks[2]);
                double b = Double.parseDouble(toks[3]);

                double result;
                switch (op) {
                    case "ADD": result = a + b; break;
                    case "SUB": result = a - b; break;
                    case "MUL": result = a * b; break;
                    case "DIV":
                        if (b == 0.0) return "ERROR DIV_BY_ZERO";
                        result = a / b; break;
                    default: return "ERROR UNKNOWN_OPERATION";
                }
                return "RESULT " + formatNumber(result);
            } catch (NumberFormatException nfe) {
                return "ERROR NAN";
            } catch (Exception e) {
                return "ERROR INTERNAL";
            }
        }

        private String formatNumber(double v) {
            if (Math.abs(v - Math.rint(v)) < 1e-9) return String.valueOf((long) Math.rint(v));
            return String.valueOf(v);
        }
    }
}
