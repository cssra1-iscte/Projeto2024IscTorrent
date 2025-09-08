
// Obejtivo: estabelecer ligações e enviar/receber mensagens de diferentes tipos. 

package gui;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import coordination.BlockingQueue;
import messages.FileBlockAnswerMessage;
import messages.FileBlockRequestMessage;
import messages.FileSearchResult;
import messages.Message;
import messages.NewConnectionRequest;
import messages.SearchResults;
import messages.WordSearchMessage;

public class Connection extends Thread {

	private String address; // ip ligação
	private int port; // porto ligação
	private Socket socket;
	private ObjectInputStream in; // canal de input/leitura de escrita do cliente (leitura de teclas)
	private ObjectOutputStream out; // canal envio de objetos para o cliente
	private boolean isActiveConnection; // indica se a ligação é ativa ou passiva
	private Node node; // representa o nó associado à ligação
	private BlockingQueue<Message> messageQueue = new BlockingQueue<>(); // fila que guarda todas as mensagens recebidas
																			// para serem processadas por uma thread
																			// separada (Worker).

	// construtor passivo (passivo)
	public Connection(Node node, Socket socket) {
		this.node = node;
		this.socket = socket;
		isActiveConnection = false;

	}

	// construtor ativo (Cliente)
	public Connection(Node node, String address, int port) {
		this.node = node;
		this.address = address;
		this.port = port;
		isActiveConnection = true;
	}

	// procedimento ligação passiva (servidor)
	private void passiveConnection() throws IOException, ClassNotFoundException { // get i/o streams - to communicate
		// Create communication channels
		out = new ObjectOutputStream(socket.getOutputStream());
		in = new ObjectInputStream(socket.getInputStream());
		NewConnectionRequest request = (NewConnectionRequest) in.readObject();
		address = request.getAddress();
		port = request.getPort();
		System.out.println("Connected to " + address + ":" + port);
	}

	// procedimento ligação ativa (cliente)
	private void activeConnection() throws IOException { // get i/o streams to communicate
		// Do connections with server
		InetAddress endereco = InetAddress.getByName(null); // para obter o localhost (conexao ao servidor)
		socket = new Socket(endereco, port);

		// Get in and out channels to communicate with server (more precisely, the
		// client handlers)
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());
		out.writeObject(new NewConnectionRequest(node.getAddress(), node.getPort()));
		System.out.println("Connected to " + address + ":" + port);
		// TODO: validação de ligação repetida
	}

	private void receiveMessages() throws ClassNotFoundException, IOException {
		for (int i = 0; i < 5; i++) {
			new Worker().start();
		}
		while (!isInterrupted()) {
			Message msg = (Message) in.readObject();
			messageQueue.add(msg);
		}
	}

	@Override
	public void run() {
		try {
			if (isActiveConnection) {
				activeConnection();
			} else {
				passiveConnection();
			}
			receiveMessages();
		} catch (IOException e) {
		} catch (ClassNotFoundException e) {
		} finally {
			try {
				if (socket != null)
					socket.close();
			} catch (IOException e) {
			}
		}

	}

	public synchronized void sendMessage(Object msg) {
		try {
			out.writeObject(msg);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	@Override
	public String toString() {
		return getNodeId ();
	}
	
	public String getNodeId() {
		return address + ":" + port;
	}

	// gere os pedidos de um cliente 
	private class Worker extends Thread {

		@Override
		public void run() {
			while (!isInterrupted()) {
				Message msg = messageQueue.poll();
				System.out.println(msg);
				if (msg instanceof FileBlockRequestMessage) {
					try {
						sendFileBlock((FileBlockRequestMessage) msg);
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				} else if (msg instanceof FileBlockAnswerMessage) {
					node.insertBlock((FileBlockAnswerMessage) msg, getNodeId());
				} else if (msg instanceof SearchResults) {
					node.updateSearchResult((SearchResults) msg);
				} else if (msg instanceof WordSearchMessage) {
					search((WordSearchMessage) msg);
				}
			}
		}

		private void search(WordSearchMessage msg) {
			List<FileSearchResult> results = new LinkedList<>();
			for (Map.Entry<String, File> e : node.getFiles().entrySet()) {
				File f = e.getValue();
				String hash = e.getKey();
				if (f.getName().contains(msg.getSearchWord())) {
					results.add(new FileSearchResult(msg, f.getName(), hash, f.length(), node.getAddress(),
							node.getPort()));
				}
			}
			sendMessage(new SearchResults(results));
		}

		private void sendFileBlock(FileBlockRequestMessage msg) throws IOException {
			File f = node.getFiles().get(msg.getHash());
			byte[] blockBytes = new byte[msg.getLength()];
			byte[] totalBytes = Files.readAllBytes(f.toPath());
			for (int i = 0; i < blockBytes.length; i++) {
				blockBytes[i] = totalBytes[i + msg.getOffset()];
			}
			FileBlockAnswerMessage answer = new FileBlockAnswerMessage(msg.getHash(), msg.getOffset(), blockBytes);
			sendMessage(answer);
		}

	}

}
