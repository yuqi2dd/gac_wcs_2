package workbench.functions.report.services;

import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

public class ReportManager {
	private static IReportEngineInterface iReportEngineImpl;

	public static IReportEngineInterface getInstance() {
		if (iReportEngineImpl == null){
			iReportEngineImpl = (IReportEngineInterface) BeanLoader
					.getBean("reportManager");
		}
		if (iReportEngineImpl == null)
			throw Exceptions.code("report.err_missing_ReportManager Setting");
		return iReportEngineImpl;
	}

	/**
	 * @return Returns the iReportManagerImpl.
	 */
	public static IReportEngineInterface getIReportManagerImpl() {
		return iReportEngineImpl;
	}

	/**
	 * @param reportManagerImpl
	 *            The iReportManagerImpl to set.
	 */
	public static void setIReportManagerImpl(
			IReportEngineInterface reportManagerImpl) {
		iReportEngineImpl = reportManagerImpl;
	}



}
