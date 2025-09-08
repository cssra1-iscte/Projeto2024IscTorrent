package coordination;

import java.util.LinkedList;
import java.util.Queue;

public class BlockingQueue<T> {

	private Queue<T> queue = new LinkedList<>();

	// retirar elementos

	public synchronized T poll() { //fila de mensagens
		
		while(queue.isEmpty()) {
			
			try {
				wait();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			
		}
		return queue.poll();
	}
	// inserir elementos
	
	public synchronized void add(T e) {
		queue.add(e);
		notifyAll();
	}
	
}
