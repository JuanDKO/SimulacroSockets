import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClienteHandler extends Thread {
    private String nick;
    private int mensajes;
    private Socket cliente;
    private boolean haRespondido;
    private String respuestaActual;
    private Double puntos;

    private BufferedReader in;
    private PrintWriter out;

    public ClienteHandler(Socket socket) throws Exception {
        this.cliente = socket;
        this.puntos = 0.0;
        respuestaActual = null;
        this.in = new BufferedReader(
                new InputStreamReader(cliente.getInputStream()));
        this.out = new PrintWriter(
                cliente.getOutputStream(), true);
    }

    @Override
    public void run() {
        try {

            this.nick = in.readLine();
            Servidor.enviarTodos("[" + this.nick + "] se ha conectado");
            while (true) {
                String mensaje = in.readLine();
                if (mensaje.startsWith("/privado")) {
                    String[] partes = mensaje.split("", 3);
                    if (partes.length == 3) {
                        boolean exito = Servidor.enviarPrivado(partes[1], partes[2]);
                        if (!exito) {
                            enviarMensaje("El usuario " + partes[1] + " no existe o no está conectado");
                        }
                    }
                } else {
                    Servidor.enviarTodos("[" + this.nick + "]: " + mensaje);
                }
                this.mensajes++;
            }
        } catch (IOException e) {
            System.err.println("Error de conexión");
        }
    }

    public void enviarMensaje(String msg) {
        System.out.println("mensaje enviado a " + cliente.getInetAddress() + " " + msg);
        out.println(msg);
    }

    public String getNick() {
        return nick;
    }

    public int getMensajes() {
        return mensajes;
    }
}