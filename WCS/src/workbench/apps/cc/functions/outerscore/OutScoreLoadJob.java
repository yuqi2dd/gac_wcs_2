/**
 * Created on 2008-1-16
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.outerscore;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Properties;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.filefilter.PrefixFileFilter;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;

import workbench.app.cc.entities.generated.LoadLog;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.EntityManager;
import workbench.functions.quartznew.JobTask;
import workbench.utils.PropertiesFileUtil;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2008-1-16
 */
public class OutScoreLoadJob extends JobTask {
	protected final Log logger = LogFactory.getLog(getClass());
//	private static final String FILE_SUFFIX = ".t";
	private static final String MANUAL_FILE_PREFIX="1";
	private static final String AUTO_FILE_PREFIX="0";
	File manualDirectory;
	File loadDirectory;

	OutScoreLoader loader;
	public void run(JobExecutionContext context) throws Exception {
		loader = new OutScoreLoader();
//		for (Iterator iter = getBizDates().iterator(); iter.hasNext();) {
//		Date bizDate = (Date) iter.next();
		initDirectory(getBizDate(),getPreBizDate());
		handleManualFile();
		loader.setDirectory(loadDirectory);
		loader.init();
		loader.load();
		Counter parseCounter = loader.getParseCounter();
		Counter saveCounter = loader.getSaveCounter();
		Counter matchCounter = loader.getMatchCounter();

		addMessage("Process OuterScore File under directory:"+loader.getDirectory());

		addMessage("Parsed Total:"+parseCounter.getTotal());
		addMessage("Parsed Error:"+parseCounter.getError());
		addMessage("Parsed Sucess:"+parseCounter.getSuccess());

		addMessage("Match Total:"+matchCounter.getTotal());
		addMessage("Match Error:"+matchCounter.getError());
		addMessage("Match Sucess:"+matchCounter.getSuccess());

		addMessage("Saved Total:"+saveCounter.getTotal());
		addMessage("Saved Error:"+saveCounter.getError());
		addMessage("Saved Sucess:"+saveCounter.getSuccess());

		String info ="ParsedTotal:["+parseCounter.getTotal()+
				"];ParsedError:["+parseCounter.getError()+
				"];ParsedSuccess:["+parseCounter.getSuccess()+
				"];MatchTotal:["+matchCounter.getTotal()+
				"];MatchError:["+matchCounter.getError()+
				"];MatchSuccess:["+matchCounter.getSuccess()+
				"];SavedTotal:["+saveCounter.getTotal()+
				"];SavedError:["+saveCounter.getError()+
				"];SavedSuccess:["+saveCounter.getSuccess()+"]";
		saveLoadLog(info);
		logger.warn(info);
		loader.close();
	}

	void saveLoadLog(String info) {
		LoadLog log = new LoadLog();
		log.setBizLogDate(getBizDate());
		log.setSysLogDate(new Date());
		log.setMessageCategory("OUTSCORE");
		log.setMessageText(info);
		EntityManager.getInstance().save(log);
	}

	void initDirectory(Date bizDate, Date preBizDate) {
		String datePattern = "yyyyMMdd";
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(datePattern);
		String bizDateStr = simpleDateFormat.format(bizDate);
		String preBizDateStr = simpleDateFormat.format(preBizDate);
		Properties intefaceProperties = PropertiesFileUtil.loadProperties("Interface.properties", 5);
		loadDirectory = new File(WorkbenchConfig.getWorkbenchPath(intefaceProperties.getProperty("CRFFilePath") + bizDateStr));
		manualDirectory = new File(WorkbenchConfig.getWorkbenchPath(intefaceProperties.getProperty("CRFFilePathTemp") + preBizDateStr));
	}

	void handleManualFile() {
		File[] fileArray = manualDirectory.listFiles((FilenameFilter)new PrefixFileFilter(MANUAL_FILE_PREFIX));
		if (fileArray==null) 
			return;
//		File[] fileArray = manualDirectory.listFiles((FilenameFilter)new SuffixFileFilter(FILE_SUFFIX));
		Arrays.sort(fileArray,new Comparator() {
			private int compare(File arg0, File arg1) {
				return arg1.getName().compareTo(arg0.getName());
			}
			public int compare(Object o1, Object o2) {
				return compare((File)o1, (File)o2);
			}
		});
		Arrays.asList(fileArray);
		for (int i = 0; i < fileArray.length; i++) {
			try {
				if(i==0) {
					FileUtils.copyFileToDirectory(fileArray[i], loadDirectory);
					FileUtils.forceDelete(fileArray[i]);
				}
			} catch (IOException e) {
				// TODO Auto-generated catch block
				logger.error("Error handling manual File",e);
			}

		}
	}

	public void rollBack(JobExecutionContext context) throws Exception {
		//ignore ,just rerun.
	}
	public OutScoreLoader getLoader() {
		return loader;
	}

	public void setLoader(OutScoreLoader loader) {
		this.loader = loader;
	}

}
