import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class Main {
    private static final long STEP_MILLIS = 4_000;

    public static void main(String[] args) throws IOException, InterruptedException {
        String host = System.getenv().getOrDefault("STATSD_HOST", "127.0.0.1");
        int port = Integer.parseInt(System.getenv().getOrDefault("STATSD_PORT", "18125"));
        boolean repeat = args.length == 1 && args[0].equals("--loop");
        if (args.length != 0 && !repeat) {
            throw new IllegalArgumentException("Usage: java Main [--loop]");
        }

        InetAddress destination = InetAddress.getByName(host);
        System.out.printf("Sending StatsD metrics to %s:%d%n", host, port);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(destination, port);
            do {
                runScenario(socket);
            } while (repeat);
        }
    }

    private static void runScenario(DatagramSocket socket) throws IOException, InterruptedException {
        sendStep(socket, 12, 0, 0);
        sendStep(socket, 20, 3, 0);
        sendStep(socket, 16, 2, 0);
        sendStep(socket, 7, -1, 0);
        sendStep(socket, 11, 0, 4);
        sendStep(socket, 9, 0, -2);
    }

    private static void sendStep(DatagramSocket socket, int queueDepth, int deltaE001, int deltaE002)
            throws IOException, InterruptedException {
        String payload = "homework_queue_depth:" + queueDepth + "|g\n"
                + "homework_errors,code=E001:" + deltaE001 + "|c\n"
                + "homework_errors,code=E002:" + deltaE002 + "|c";
        byte[] bytes = payload.getBytes(StandardCharsets.US_ASCII);
        socket.send(new DatagramPacket(bytes, bytes.length));
        System.out.printf("queue=%d  E001 delta=%+d  E002 delta=%+d%n", queueDepth, deltaE001, deltaE002);
        Thread.sleep(STEP_MILLIS);
    }
}
