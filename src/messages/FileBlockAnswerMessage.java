package messages;

import java.io.Serializable;

public class FileBlockAnswerMessage implements Message, Serializable{
	
	private String hash;
	private int offset;
	private byte[] blockBytes;
	
	
	public FileBlockAnswerMessage(String hash, int offset, byte[] blockBytes) {
		this.hash = hash;
		this.offset = offset;
		this.blockBytes = blockBytes;
	}


	public String getHash() {
		return hash;
	}


	public int getOffset() {
		return offset;
	}


	public byte[] getBlockBytes() {
		return blockBytes;
	}
	
	
	
}
