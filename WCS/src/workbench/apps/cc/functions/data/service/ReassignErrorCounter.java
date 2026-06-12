package workbench.apps.cc.functions.data.service;


/*
 * @author KevinWong
 */

public class ReassignErrorCounter {
	private int max;
	private int count;
	private int maxBatchToSingle = 2;
	private Object batchToSingleLock = new Object();
	private int batchToSingleCounter = 0;
	private int bc = 0;
	private Object bcLock = new Object();
	public int getMax() {
		return max;
	}
	public void setMax(int max) {
		this.max = max;
	}
	public synchronized int getCount() {
		return count;
	}
	public synchronized void setCount(int count) {
		this.count = count;
	}
	
	public synchronized int addCount(){
		return ++this.count;
	}
	public int getBatchToSingleCounter() {
		synchronized (batchToSingleLock) {
			return batchToSingleCounter;
		}
	}
	public void setBatchToSingleCounter(int batchToSingleCounter) {
		synchronized (batchToSingleLock) {
			this.batchToSingleCounter = batchToSingleCounter;			
		}
	}
	public int addBatchToSingleCounter() {
		synchronized (batchToSingleLock) {
			return ++this.batchToSingleCounter;
		}
	}
	public int getMaxBatchToSingle() {
		return maxBatchToSingle;
	}
	public void setMaxBatchToSingle(int maxBatchToSingle) {
		this.maxBatchToSingle = maxBatchToSingle;
	}
	public int getBc() {
		synchronized (bcLock) {
			return bc;
		}
	}
	public void setBc(int bc) {
		synchronized (bcLock) {
			this.bc = bc;
		}
	}
	public int addBc() {
		synchronized (bcLock) {
			return ++this.bc;
		}
	}
	
	

}


