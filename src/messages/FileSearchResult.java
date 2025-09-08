package messages;

import java.io.Serializable;

public class FileSearchResult implements Message, Serializable{

	private WordSearchMessage msg;
	
	private String hash;
	
	private long fileSize;
	
	private String ip;
	
	private int port;
	
	private String name;

	public FileSearchResult(WordSearchMessage msg, String name, String hash, long fileSize, String ip, int port) {
		super();
		this.msg = msg;
		this.hash = hash;
		this.fileSize = fileSize;
		this.ip = ip;
		this.port = port;
		this.name = name;
	}

	public WordSearchMessage getMsg() {
		return msg;
	}

	public String getHash() {
		return hash;
	}

	public long getFileSize() {
		return fileSize;
	}

	public String getIp() {
		return ip;
	}

	public int getPort() {
		return port;
	}
	
	public String getSenderId() {
		return ip+":"+port;
	}

	public String getName() {
		return name;
	}


	
	
	
	
	
	
}
