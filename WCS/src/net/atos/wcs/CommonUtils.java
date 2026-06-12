package net.atos.wcs;

import net.atos.wcs.batch.GacBatchConstants;

import org.apache.commons.lang.StringUtils;

public class CommonUtils {
	/**
	 * 判断是否web程序
	 * 
	 * @return
	 */
	public static boolean isWebApp() {
		//本地IDEA启动批次，需要加载配置，打开注释
		// return false;
		if (StringUtils.equals(GacBatchConstants.APP_TYPE_SHELL,
				GacBatchConstants.APP_TYPE)) {
			return false;
		}

		return true;
	}
}
