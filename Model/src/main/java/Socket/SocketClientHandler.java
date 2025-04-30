package Socket;

import Controller.Controller;
import Message.Message;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.io.IOException;


/**rappresenta un client che ascolta i messaggi in arrivo dal client e quando riceve
 * un message chiama il controller e ha un metodo per inviare il messaggio a quel client
 */
public class SocketClientHandler extends Thread {
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Controller controller;

    /**

    public SocketClientHandler(Socket socket, Controller controller) {
        this.socket = socket;
        this.controller = controller;

        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            System.out.println("Errore nella creazione degli stream");
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            while (true) {
                Message message = (Message) in.readObject(); // Leggiamo il messaggio dal client
                System.out.println("Ricevuto messaggio: " + message.getType());

                controller.onMessageReceived(message); // Passiamo il messaggio al controller
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Errore nella comunicazione con il client");
            e.printStackTrace();
            close();

            //non so se è giusto me dava errore
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void sendMessage(Message message) {
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.out.println("Errore nell'invio del messaggio al client");
            e.printStackTrace();
            close();
        }
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Errore nella chiusura del socket");
            e.printStackTrace();
        }
    }

    **/
}

