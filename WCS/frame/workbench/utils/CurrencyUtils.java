package workbench.utils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.model.ds.EnumLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.sys.SysParamHandler;

public class CurrencyUtils {
	
	public static final String LOCAL_CURRENCY_CODE = "LOCAL_CURRENCY_CODE";
	public static final int LOCAL_CURRENCY_PERCISION = 2;

	private static String localCode = null;

	private static Map localRate = null;

	public static String getLocalCurrencySymbol() {
		if (localCode == null) {
			localCode = SysParamHandler.getInstance().getParamValue(LOCAL_CURRENCY_CODE);
		}
		return getCurrencySymbol(localCode);
	}

	public static String getCurrencySymbol(String currencyCode) {
		return (String) EnumLoader.getInstance().loadByName("list",
				"currencyType").getDataMap().get(currencyCode);
	}

/*	public static BigDecimal getLocalCurrencyAmount(String currencyCode,
			BigDecimal amount) {
		if (localCode == null) {
			localCode = SysParamHandler.getInstance().getParamValue(LOCAL_CURRENCY_CODE);
		}
		if (currencyCode.equals(localCode))
			return amount;
		Number rate = (Number) getLocalRateMap().get(currencyCode);
		if(amount==null){
			return amount;
		}
		return amount.multiply(new BigDecimal(rate.doubleValue())).setScale(LOCAL_CURRENCY_PERCISION, BigDecimal.ROUND_HALF_UP);
	}*/
	public static BigDecimal getLocalCurrencyAmount(String currencyCode,
			BigDecimal amount) {
		if (localCode == null) {
			localCode = SysParamHandler.getInstance().getParamValue(LOCAL_CURRENCY_CODE);
		}
		if (currencyCode.equals(localCode))
			return amount;
		BigDecimal rate=(BigDecimal) EnumLoader.getInstance().loadByName("exchangeRateList").getItemValueObj(currencyCode,"value");
	    if(rate==null){
	    	throw Exceptions.code("rate_is_missing").param(currencyCode);
	    }
		if(amount==null){
			return amount;
		}
		return amount.multiply(rate).setScale(LOCAL_CURRENCY_PERCISION, BigDecimal.ROUND_HALF_UP);
	}
	public static double getLocalCurrencyAmount(String currencyCode,
			double amount) {
		if (localCode == null) {
			localCode = SysParamHandler.getInstance().getParamValue(LOCAL_CURRENCY_CODE);
		}
		if (currencyCode.equals(localCode))
			return amount;
		Number rate = (Number) getLocalRateMap().get(currencyCode);
		return amount * rate.doubleValue();
	}

	private static Map getLocalRateMap() {
		if (localRate == null) {
			localRate = new HashMap();
			
			List list = EnumLoader.getInstance().loadByName("exchangeRateList")
					.getData();
			for (Iterator it = list.iterator(); it.hasNext();) {
				Map map = (Map) it.next();
				if (localCode.equals(map.get("to_"))) {
					synchronized (localRate) {
						localRate.put(map.get("from_"), map.get("rate_"));
					}
				}
			}
		}
		return localRate;
	}

	public static double getLocalRate(String currencyCode) {
		if (localCode == null) {
			localCode = SysParamHandler.getInstance().getParamValue(LOCAL_CURRENCY_CODE);
		}
		Map map = getLocalRateMap();
		Number rate = (Number)map.get(currencyCode);
		return rate.doubleValue();
	}
}
