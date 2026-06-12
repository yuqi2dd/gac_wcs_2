package workbench.apps.cc.functions.triad;

import java.sql.Timestamp;
import java.util.Date;

public class TriadCounter {

	private Date busndate;

	private Timestamp sendtime;

	private long sendrows;

	private long sendsize;

	private long sendCount;

	private long readCount;

	private long readError;

	private long parseCount;

	private long parseError;

	private long saveCount;

	private long updateCount;

	private long saveOrUpdateError;

	public long getReadError() {
		return readError;
	}

	public long getParseError() {
		return parseError;
	}

	public long getSaveOrUpdateError() {
		return saveOrUpdateError;
	}

	public synchronized void addReadNum(int readNum) {
		this.readCount += readNum;
	}

	public synchronized void addParseNum(int parseNum) {
		this.parseCount += parseNum;
	}

	public synchronized void addSaveNum(int saveNum) {
		this.saveCount += saveNum;
	}

	public synchronized void addUpdateNum(int updateNum) {
		this.updateCount += updateNum;
	}

	public synchronized void addReadError(int readErr) {
		this.readError += readErr;
	}

	public synchronized void addParseError(int parseErr) {
		this.parseError += parseErr;
	}

	public synchronized void addSaveOrUpdateError(int saveOrUpdateErr) {
		this.saveOrUpdateError += saveOrUpdateErr;
	}

	public Date getBusndate() {
		return busndate;
	}

	public void setBusndate(Date busndate) {
		this.busndate = busndate;
	}

	public Timestamp getSendtime() {
		return sendtime;
	}

	public void setSendtime(Timestamp sendtime) {
		this.sendtime = sendtime;
	}

	public long getSendrows() {
		return sendrows;
	}

	public void setSendrows(long sendrows) {
		this.sendrows = sendrows;
	}

	public long getSendsize() {
		return sendsize;
	}

	public void setSendsize(long sendsize) {
		this.sendsize = sendsize;
	}

	public long getSendCount() {
		return sendCount;
	}

	public void setSendCount(long sendCount) {
		this.sendCount = sendCount;
	}

	public long getReadCount() {
		return readCount;
	}

	public long getParseCount() {
		return parseCount;
	}

	public long getSaveCount() {
		return saveCount;
	}

	public long getUpdateCount() {
		return updateCount;
	}

}
