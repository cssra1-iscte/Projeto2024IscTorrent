package gui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import messages.WordSearchMessage;



public class Server extends Thread{

	private Node node;
	private int port;
	private ServerSocket ss;
	
	public Server (Node node, int port) {
		this.node=node;
		this.port=port;
	}
	
	

	@Override
	public void run() {
		try {
			ss = new ServerSocket(port); //criar o socket do servidor - aceita pedidos clientes
		 
			while (!isInterrupted()) { //enquando os serviodr não for interrompido (salvaguarda)- wait for new connection
				Socket socket = ss.accept(); //aceita ligações dos clientes
				System.out.println("New client connected");
				node.createPassiveConnection(socket); 
			}
		} catch (IOException e) {
			try {
				ss.close();
			} catch (IOException e1) {
			}
		}
	}
	
	
	
}
