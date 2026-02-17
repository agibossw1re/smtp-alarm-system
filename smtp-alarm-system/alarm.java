import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class alarm {

    private static final String SMTP_SERVER = "localhost";
    private static final int SMTP_PORT = 1025;  // MailHog uses port 1025
    private static final String FROM_EMAIL = "alarm@example.com";
    private static final String TO_EMAIL = "user@example.com";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Alarm System - Email Notifications");
        System.out.println("Press 'm' (motion), 'd' (door), or 'q' (quit)");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim().toLowerCase();
            
            if (input.equals("q")) {
                System.out.println("Exiting system...");
                break;
            }

            String subject = "";
            String body = "";
            
            switch (input) {
                case "m":
                    subject = "ALARM: Motion Detected!";
                    body = "Security system alert: Movement detected in restricted area!";
                    break;
                case "d":
                    subject = "ALARM: Door Opened!";
                    body = "Security system alert: Main entry door has been opened!";
                    break;
                default:
                    System.out.println("Invalid input. Use m/d/q");
                    continue;
            }

            if (!subject.isEmpty()) {
                sendAlertEmail(subject, body);
            }
        }
        scanner.close();
    }

    private static void sendAlertEmail(String subject, String body) {
        try (Socket socket = new Socket(SMTP_SERVER, SMTP_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            // Verify server connection
            String response = in.readLine();
            if (!response.startsWith("220")) {
                System.err.println("SMTP Error: " + response);
                return;
            }

            // SMTP Protocol Handshake
            sendCommand(out, in, "HELO localhost", 250);
            sendCommand(out, in, "MAIL FROM: <" + FROM_EMAIL + ">", 250);
            sendCommand(out, in, "RCPT TO: <" + TO_EMAIL + ">", 250);
            sendCommand(out, in, "DATA", 354);

            // Email Headers
            out.write("From: Security System <" + FROM_EMAIL + ">\r\n");
            out.write("To: Homeowner <" + TO_EMAIL + ">\r\n");
            out.write("Subject: " + subject + "\r\n");
            out.write("\r\n");  // Empty line before body
            
            // Email Body
            out.write(body + "\r\n");
            out.write(".\r\n");  // End of data
            out.flush();

            // Verify data acceptance
            response = in.readLine();
            if (!response.startsWith("250")) {
                System.err.println("Message rejected: " + response);
                return;
            }

            sendCommand(out, in, "QUIT", 221);
            System.out.println("Alert email sent successfully!");

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void sendCommand(BufferedWriter out, BufferedReader in, String command, int expectedCode) 
            throws IOException {
        out.write(command + "\r\n");
        out.flush();
        String response = in.readLine();
        if (response == null || !response.startsWith(String.valueOf(expectedCode))) {
            throw new IOException("Command failed: " + command + "\nResponse: " + response);
        }
    }
}
