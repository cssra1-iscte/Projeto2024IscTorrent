package messages;

import java.io.Serializable;

public class FileBlockRequestMessage implements Message, Serializable{

	
	private int offset;
	private int length;
	private String hash;
	
	public FileBlockRequestMessage(int offset, int length, String hash) {
		super();
		this.offset = offset;
		this.length = length;
		this.hash = hash;
	}

	public int getOffset() {
		return offset;
	}

	public int getLength() {
		return length;
	}

	public String getHash() {
		return hash;
	}
	
	
}
