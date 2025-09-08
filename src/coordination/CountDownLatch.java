package coordination;

public class CountDownLatch {

	
	private int countdown;

	
	public CountDownLatch(int countdown) {
		this.countdown = countdown;
	}
	
	// abre uma porta  quando a contagem descrescente chegar a 0
	public synchronized void await () {
		while (countdown>0) {
			try {
				wait();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	public synchronized void countdown () {
		countdown--;
		notifyAll();
		System.out.println(countdown);
	}
}
