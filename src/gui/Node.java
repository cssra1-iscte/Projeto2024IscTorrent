package gui;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Formatter;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import javax.swing.JOptionPane;

import coordination.CountDownLatch;
import messages.FileBlockAnswerMessage;
import messages.FileBlockRequestMessage;
import messages.Message;
import messages.SearchResults;

public class Node {

	public String dir;
	private IscTorrentGUI gui;
	private Server server;
	private String address;
	private int port;
	private List<Connection> connections = new LinkedList<>();
	public static final int BLOCK_SIZE = 10240;
	private Map<String, File> fileMap = new HashMap<>();
	private DownloadTasksManager manager;

	public Node(String ip, int port, String dir) {
		this.dir = dir;
		gui = new IscTorrentGUI(this);
		address = ip;
		this.port = port;
		try {
			readfiles();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		server = new Server(this, port);
		server.start();

	}

	public String getAddress() {
		return address;
	}

	public int getPort() {
		return port;
	}

	public void createActiveConnection(String ip, int port) {
		Connection connection = new Connection(this, ip, port);
		connection.start();
		connections.add(connection);
	}

	public void createPassiveConnection(Socket socket) {
		Connection connection = new Connection(this, socket);
		connection.start();
		connections.add(connection);
	}

	public void readfiles() throws NoSuchAlgorithmException, IOException { // asumimos que a diretoria existe, e que so
																			// existem files
		File dirFile = new File(dir);
		for (File f : dirFile.listFiles()) {
			String hash = calculateSHA256(f);
			fileMap.put(hash, f);
		}
	}

	public Map<String, File> getFiles() {
		return fileMap;
	}

	public static void main(String[] args) {
		new Node(args[0], Integer.parseInt(args[1]), args[2]);
	}

	public void broadcast(Message msg) {
		for (Connection c : connections) {
			c.sendMessage(msg);
		}
	}

	public void updateSearchResult(SearchResults result) {
		gui.addResult(result);
	}

	private static String bytesToHex(byte[] bytes) {
		try (Formatter formatter = new Formatter()) {
			for (byte b : bytes) {
				formatter.format("%02x", b);
			}
			return formatter.toString();
		}
	}

	public static String calculateSHA256(File file) throws IOException, NoSuchAlgorithmException {
		// Instanciar o MessageDigest com o algoritmo SHA-256
		MessageDigest digest = MessageDigest.getInstance("SHA-256");

		// Criar um buffer para ler o ficheiro em blocos
		byte[] buffer = new byte[8192];
		int bytesRead;

		// Ler o ficheiro
		try (FileInputStream fis = new FileInputStream(file)) {
			while ((bytesRead = fis.read(buffer)) != -1) {
				digest.update(buffer, 0, bytesRead);
			}
		}

		// Obter o hash em bytes
		byte[] hashBytes = digest.digest();

		// Converter os bytes do hash para uma string hexadecimal
		return bytesToHex(hashBytes);
	}

	public void startDownload(FileInfo info) {
		System.out.println(info.getSize());
		System.out.println(processFile(info.getHash(), info.getSize()).size());
		manager = new DownloadTasksManager(info);
		manager.start();

		
	}

	public static Queue<FileBlockRequestMessage> processFile(String hash, long fileSize) {
		Queue<FileBlockRequestMessage> fileBlocks = new LinkedList<>();

		for (int i = 0; i < fileSize; i += BLOCK_SIZE) {
			int length = BLOCK_SIZE;
			if (i + BLOCK_SIZE > fileSize) {
				length = (int) (fileSize - i);
			}
			fileBlocks.add(new FileBlockRequestMessage(i, length, hash));
			// System.out.println(i);
			// System.out.println(length);
		}

		return fileBlocks;
	}

	public List<Connection> getConnections(List<String> ids) {
		List<Connection> connectionsList = new LinkedList<>();
		for (Connection c : connections) {
			for (String id : ids) {
				if (id.equals(c.toString())) {
					connectionsList.add(c);
				}
			}
		}
		return connections;

	}

	public void insertBlock(FileBlockAnswerMessage msg, String nodeId) {
		manager.insertBlock(msg, nodeId);
	}

	
	// Classe Interna 
	
	public class DownloadTasksManager extends Thread {

		private FileInfo file;
		private CountDownLatch latch;
		private byte[] totalBytes;
		private Map<String, Integer> blocksNode = new HashMap<>();

		public DownloadTasksManager(FileInfo file) {
			this.file = file;
			totalBytes = new byte[(int) file.getSize()];
		}

		@Override
		public void run() {
			Queue<FileBlockRequestMessage> blockRequests = Node.processFile(file.getHash(), file.getSize());
			latch = new CountDownLatch((int) blockRequests.size());
			int i = 0;
			List<Connection> connections = getConnections(file.getConnections());
			while (blockRequests.size() > 0) {
				FileBlockRequestMessage block = blockRequests.poll();
				connections.get(i).sendMessage(block);
				// iterador circular
				i = (i + 1) % file.getConnections().size();
			}
			long startTime = System.currentTimeMillis();
			latch.await();
			Path filePath = new File(dir + "/" + file.getFileName()).toPath();
			try {
				Files.write(filePath, totalBytes);
				File downloadedFile = filePath.toFile();
				int time = (int) ((System.currentTimeMillis() - startTime)/1000);
				if (calculateSHA256(downloadedFile).equals(file.getHash()))
					
					JOptionPane.showMessageDialog(null, "File " + file.getFileName() + " downloaded" + "\n" + getBlockNodeString() + "\nTime: " + time + "s");
				else 
					JOptionPane.showMessageDialog(null, "File " + file.getFileName() + " corrupted");
				
			} catch (IOException | NoSuchAlgorithmException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

		public synchronized void insertBlock(FileBlockAnswerMessage msg, String nodeId) {
			byte[] bytes = msg.getBlockBytes();
			for (int i = 0; i < bytes.length; i++) {
				totalBytes[i + msg.getOffset()] = bytes[i];
			}
			if(blocksNode.containsKey(nodeId)){
				blocksNode.put(nodeId, blocksNode.get(nodeId)+1);
			} 
			else {
				blocksNode.put(nodeId, 1);
			}
			latch.countdown();
		}
		
		private String getBlockNodeString() {
			String result = "";
			for (Map.Entry<String, Integer> e : blocksNode.entrySet()) {
				result+="Fornecedor [" + e.getKey()+"]: " + e.getValue() + "\n";
			}
			return result;
		}

	}

}
