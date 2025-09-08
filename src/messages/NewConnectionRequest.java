package messages;

import java.io.Serializable;

public class NewConnectionRequest implements Message, Serializable{

	private String address;
	private int port;
	
	
	public NewConnectionRequest(String address, int port) {
		this.address = address;
		this.port = port;
	}
	
	public String getAddress() {
		return address;
	}
	
	public int getPort() {
		return port;
	}
	
}
