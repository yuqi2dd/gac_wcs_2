package workbench.apps.cc.functions.infmodule.RegionInfo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import workbench.app.cc.entities.generated.RegionInfo;

public class RegionInfoService {
	
	private final static String COMMA = ",";
	private Map<String, String> errMsgHshMap;
	
	private static final String DATA_ERROR = "1";
	private static final String UPLOAD_ERROR = "2";
	private static final String COLUMN_ERROR = "3";
	private static final String FILE_TYPE_ERROR = "4";
	
	/**
	 * 读取上传文件所有数据，解析并存入数据库
	 * 
	 * @param upLoadedfile
	 * @return
	 * @throws Exception
	 */
	public List<String> uploadAllRegionInfo(File upLoadedfile) throws Exception {
		List<RegionInfo> regionInfoList = new ArrayList<RegionInfo>();
		List<String> errMsgList = new ArrayList<String>();
		if (upLoadedfile == null) {
			errMsgList.add(errMsgHshMap.get(UPLOAD_ERROR));
			return errMsgList;
		}
		if (upLoadedfile.getName().indexOf("csv") == -1) {
			errMsgList.add(errMsgHshMap.get(FILE_TYPE_ERROR));
			return errMsgList;
		}
		try {
			FileInputStream fileStream = new FileInputStream(upLoadedfile);
			BufferedReader reader = new BufferedReader(new InputStreamReader(fileStream));
			String line = "";
			int count = 0;
			while((line = reader.readLine()) != null) {
				count++;
				String[] regionInfoArray = line.split(COMMA);
				if (regionInfoArray.length != 7) {
					errMsgList.add(errMsgHshMap.get(COLUMN_ERROR) + count);
					return errMsgList;
				}
				RegionInfo regionInfo = new RegionInfo();
				for (String str : regionInfoArray) {
					if (str == null || str.trim().length() <= 0) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
					regionInfo.setCode(regionInfoArray[0].trim());
					if (regionInfoArray[0].trim().getBytes().length != 4) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
					regionInfo.setDorm(regionInfoArray[1].trim());
					if (regionInfoArray[1].trim().getBytes().length != 6) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
					regionInfo.setProvince(regionInfoArray[2].trim());
					if (regionInfoArray[2].trim().getBytes().length > 50) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
					regionInfo.setCity(regionInfoArray[3].trim());
					if (regionInfoArray[3].trim().getBytes().length > 50) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
					regionInfo.setCityAgent(regionInfoArray[4].trim());
					if (regionInfoArray[4].trim().getBytes().length > 50) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
					regionInfo.setCityBranch(regionInfoArray[5].trim());
					if (regionInfoArray[5].trim().getBytes().length > 50) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
					regionInfo.setCityBranchCode(regionInfoArray[6].trim());
					if (regionInfoArray[6].trim().getBytes().length != 5) {
						errMsgList.add(errMsgHshMap.get(DATA_ERROR) + count);
						return errMsgList;
					}
				}
				regionInfoList.add(regionInfo);
			}
			fileStream.close();
			reader.close();
		} catch (FileNotFoundException e) {
//			throw e;
			errMsgList.add(errMsgHshMap.get(UPLOAD_ERROR));
			return errMsgList;
		} catch (IOException e) {
//			throw e;
			errMsgList.add(errMsgHshMap.get(UPLOAD_ERROR));
			return errMsgList;
		}
		if (regionInfoList.size() > 0) {
			RegionInfoHibernateSaver saver = new RegionInfoHibernateSaver();
			try {
				saver.deleteAllData();
				saver.saveData(regionInfoList);
			} catch (Exception e) {
//				throw e;
				errMsgList.add(errMsgHshMap.get(UPLOAD_ERROR));
				saver.deleteAllData();
				return errMsgList;
			}
		}
		return errMsgList;
	}

	public String queryCityBranchCode (String zipCode) {
		if (zipCode == null) {
			return null;
		}
		RegionInfoHibernateSaver saver = new RegionInfoHibernateSaver();
		return saver.queryCityBranchCode(zipCode);
	}
	
	public Map<String, String> queryAllRegionInfo() {
		RegionInfoHibernateSaver saver = new RegionInfoHibernateSaver();
		return saver.allRegionInfo();
	}

	public void setErrMsgHshMap(Map<String, String> errMsgHshMap) {
		this.errMsgHshMap = errMsgHshMap;
	}
	
}
