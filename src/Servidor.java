import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Scanner;

public class Servidor {

    public static ArrayList<ClienteHandler> clientes = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Servidor arrancado y esperando...");

        try {
            ServerSocket server = new ServerSocket(5000);

            Thread hiloFin = new Thread(new Runnable() {
                @Override
                public void run() {
                    Scanner validar = new Scanner(System.in);
                    while (true) {
                        String comando = validar.nextLine();
                        if (comando.equalsIgnoreCase("fin")) {
                            clienteSpammer();
                            System.exit(0);
                        }
                    }
                }
            });

            while (true) {
                Socket cliente = server.accept();
                ClienteHandler cl = new ClienteHandler(cliente);
                cl.start();
                clientes.add(cl);
            }

        } catch (Exception e) {
            System.err.println("Error de conexión");
        }
    }

    public static void enviarTodos(String msg) {
        // System.out.println("Enviar todos");
        for (ClienteHandler cl : clientes) {
            cl.enviarMensaje(msg);
        }
    }

    public static void clienteSpammer() {
        int spammer = 0;
        String spammerNombre = "";
        for (ClienteHandler cl : clientes) {
            if (cl.getMensajes() > spammer) {
                spammerNombre = cl.getNick();
                spammer = cl.getMensajes();
            }
        }

        System.out.println("El usuario spammer ha sido: " + spammerNombre + " con: " + spammer + " mensajes");
    }

    public static boolean enviarPrivado(String nick, String mensaje) {
        for (ClienteHandler cl : clientes) {
            if (cl.getNick().equalsIgnoreCase(nick)) {
                cl.enviarMensaje(mensaje);
                return true;
            }
        }
        return false;
    }

}
