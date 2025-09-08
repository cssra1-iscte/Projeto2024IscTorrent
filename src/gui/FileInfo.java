package gui;

import java.util.LinkedList;
import java.util.List;

public class FileInfo {
	
	private String fileName;
	
	private long size;
	
	private String hash;
	
	private List<String> connections = new LinkedList<>();

	public FileInfo(String fileName, long size, String hash) {
		super();
		this.fileName = fileName;
		this.size = size;
		this.hash = hash;
	}

	public String getFileName() {
		return fileName;
	}

	public long getSize() {
		return size;
	}

	public String getHash() {
		return hash;
	}

	public List<String> getConnections() {
		return connections;
	}
	
	@Override
	public String toString() {
		
		return fileName+" <"+connections.size()+">";
	}
	
	public void addConnection (String id) {
		connections.add(id);
	}
	
}
