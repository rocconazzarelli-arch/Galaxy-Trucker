package Network.socket;

import Controller.Controller;
import Message.Message;
import Network.ClientConnection;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;


/**rappresenta un client che ascolta i messaggi in arrivo dal server e quando riceve
 * un message chiama il controller e ha un metodo per inviare il messaggio a quel client
 */
public class SocketClientConnection extends Thread implements ClientConnection {
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Controller controller;
    private String nickname;




    public SocketClientConnection(Socket socket, String nickname, Controller controller) throws IOException {
        this.socket = socket;
        this.nickname = nickname;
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

                controller.onMessageReceived(message, this); // Passiamo il messaggio al controller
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

    @Override
    public String getNickname() {
        return nickname;

    }

    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("Errore nella chiusura del socket");
            e.printStackTrace();
        }
    }


}

