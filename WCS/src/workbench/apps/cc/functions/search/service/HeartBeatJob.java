package workbench.apps.cc.functions.search.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.MessageHeaderHelper;
import workbench.functions.infmodule.message.KeyBuilder;
import workbench.functions.infmodule.online.OnlineSearchManager;
import workbench.functions.infmodule.online.query.OLQueryEntity;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

/*
 * @author KevinWong
 */

public class HeartBeatJob extends JobTask {

	Logger log = Logger.getLogger(HeartBeatJob.class);

	private String caseTypeId = null;

	private static boolean isRunning = false;

	private static MessageHeader msh = null;

	private static OLQueryEntity ol = null;

	public static boolean isRunning() {
		return isRunning;
	}

	public synchronized MessageHeader getMessageHeader(String id) {
		if (msh == null) {
			Map paras = MessageHeaderHelper.getInstance().forMessageValueMap(id,"App Master");
			msh = OnlineSearchManager.getInstance().getMessageHeaderByName(
					"_0000_", paras);
			return msh;
		}
		
		String time = DateUtils.getSysTime("HHmmss");
		msh.setValueByName("LocalTransactionDate", DateUtils
				.getSysDate("yyyyMMdd"));
		msh.setValueByName("LocalTransactionTime", time);
		msh.setValueByName("TraceNumber", "App Master" + time);
		msh.setValueByName("ResponseCode", null);
		/*
		 * if(!msh.getValueByName("TraceNumber").equals("App Master" + time)){
		 * System.out.println("ERROR:"+msh.getValueByName("TraceNumber")+"|"+"App
		 * Master" + time); }else{
		 * System.out.println(msh.getValueByName("TraceNumber")+"|"+"App Master" +
		 * time); }
		 */
		return msh;
	}

	public synchronized OLQueryEntity getOLQueryEntity() {
		if (ol == null) {
			ol = OnlineSearchManager.getInstance().getQueryByName("0000",
					new HashMap(0));

			return ol;
		}
		return ol;
	}

	public synchronized static void setRunning(boolean isRunning) {
		HeartBeatJob.isRunning = isRunning;
	}

	public String getCaseTypeId() {
		return caseTypeId;
	}

	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public void run(JobExecutionContext context) throws Exception {
		if (!isRunning()) {
			setRunning(true);
		} else {
			// System.out.println("it is running !");
			return;
		}
		/*
		 * OLQueryEntity ol = OnlineSearchManager.getInstance().getQueryByName(
		 * "0000", new HashMap(0)); Map paras =
		 * this.forMessageValueMap(ol.getId()); MessageHeader msh =
		 * OnlineSearchManager.getInstance() .getMessageHeaderByName("_0000_",
		 * paras);
		 */
		OLQueryEntity olqueryEntity = getOLQueryEntity();
		MessageHeader msh = getMessageHeader(olqueryEntity.getId());
		if (msh == null) {
			return;
		}
		OnlineSearchManager.getInstance().Query(olqueryEntity, msh);
		checkConnection(msh);
		setRunning(false);
	}

	/*
	 * public void runForTest(JobExecutionContext context) throws Exception {
	 * List list=new ArrayList(1000); for(int i=0;i<1000;i++){ TestThread
	 * tt=new TestThread(""+i); tt.start(); list.add(tt); } for(int i=0;i<1000;i++){
	 * TestThread tt=(TestThread)list.get(i); if(tt.isAlive()){ i=0; } }
	 * System.out.println("it is ok"); }
	 */
	public Map forMessageValueMap(String transCode) {
		Map paras = new HashMap();
		paras.put("OperatorID", "SYST");
		paras.put("TransCode", transCode);
		String time = DateUtils.getSysTime("HHmmss");
		paras.put("LocalTransactionDate", DateUtils.getSysDate("yyyyMMdd"));
		paras.put("LocalTransactionTime", time);
		paras.put("TraceNumber", "App Master" + time);
		paras.put("TerminalID", "AppMaste");
		return paras;
	}

	public boolean checkConnection(MessageHeader msh) {
		RandomAccessFile raf = null;
		try {
			raf = new RandomAccessFile("d:/workbench/State.txt", "rw");
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (msh.getValueByName("ResponseCode") != null) {
			try {
				raf.write(KeyBuilder.formatNumberL(5, "0").getBytes());
				raf.write(DateUtils.format(new Date(), "yyyyMMddHHmmss")
						.getBytes());
				raf.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				log.info(e.toString());
				e.printStackTrace();
			}
			return true;
		} else {
			try {
				raf.write(KeyBuilder.formatNumberL(5, "1").getBytes());
				raf.write(DateUtils.format(new Date(), "yyyyMMddHHmmss")
						.getBytes());
				raf.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				log.info(e.toString());
				e.printStackTrace();
			}
			return false;
		}
	}

	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {
		// TODO Auto-generated method stub

	}

	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		setRunning(false);
		// System.out.println("running is "+isRunning());
	}

}
