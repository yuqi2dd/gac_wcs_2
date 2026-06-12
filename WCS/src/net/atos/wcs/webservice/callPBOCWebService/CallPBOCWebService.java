package net.atos.wcs.webservice.callPBOCWebService;

import java.util.Iterator;

import net.atos.wcs.entity.pboc.PbocQueryConditionInfo;
import net.atos.wcs.entity.pboc.PbocReturnInfo;
import net.atos.wcs.pbocwebservice.NetsolAppService;
import net.atos.wcs.pbocwebservice.NetsolAppServiceSoap;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;

public class CallPBOCWebService
{

	public PbocReturnInfo callInterface(final String inLicense,
			PbocQueryConditionInfo queryConditionInfo) throws Exception
	{
		NetsolAppService service = new NetsolAppService();
		NetsolAppServiceSoap portType = service.getNetsolAppServiceSoap();

		// 测试用，正式部署时，请注释。
	//	queryConditionInfo.setUserAccount("liangjj");
	//	queryConditionInfo.setIdTypeNumber("360729198911023713");

		String dataStr = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
				+ "<Inputs>" + "<Input>" + "<NO>"
				+ queryConditionInfo.getNo()
				+ "</NO>"
				+ "<Application_Number>"
				+ queryConditionInfo.getApplicationNumber()
				+ "</Application_Number>"
				+ "<Query_Sequence_Number>"
				+ queryConditionInfo.getQuerySeqNumber()
				+ "</Query_Sequence_Number>"
				+ "<Query_Target_Number>"
				+ queryConditionInfo.getQueryTargetNumber()
				+ "</Query_Target_Number>"
				+ "<Lender_Type>"
				+ queryConditionInfo.getLenderType()
				+ "</Lender_Type>"
				+ "<Customer_Name>"
				+ queryConditionInfo.getCustomerName()
				+ "</Customer_Name>"
				+ "<IDCard_Type_Code>"
				+ queryConditionInfo.getIdTypeCode()
				+ "</IDCard_Type_Code>"
				+ "<IDCard_Number>"
				+ queryConditionInfo.getIdTypeNumber()
				+ "</IDCard_Number>"
				+ "<User_Account>"
				+ queryConditionInfo.getUserAccount().toLowerCase()
				+ "</User_Account>"
				+ "<Query_Identity>collection</Query_Identity></Input>" + "</Inputs>";

		PbocReturnInfo returnInfo = null;
		System.out.println(dataStr);
		try
		{
			String pboc = portType.pbocAutoInquire(inLicense, dataStr);

		//	System.out.println(pboc);

			returnInfo = readStringXml(pboc);
		}
		catch (Exception e)
		{
			e.printStackTrace();
			throw e;
		}
		
		return returnInfo;

	}

	public PbocReturnInfo readStringXml(String xml)
	{
		PbocReturnInfo returnInfo = new PbocReturnInfo();
		Document doc = null;
		try
		{
			// 读取并解析XML文档
			// SAXReader就是一个管道，用一个流的方式，把xml文件读出来
			// SAXReader reader = new SAXReader(); //User.hbm.xml表示你要解析的xml文档
			// Document document = reader.read(new File("User.hbm.xml"));
			// 下面的是通过解析xml字符串的
			doc = DocumentHelper.parseText(xml); // 将字符串转为XML
			Element rootElt = doc.getRootElement(); // 获取根节点
			System.out.println("根节点：" + rootElt.getName()); // 拿到根节点的名称

			Iterator pathIter = rootElt.elementIterator("PBOC_Path"); // 获取根节点下的子节点PBOC_Path
			// 遍历PBOC_Path节点
			while (pathIter.hasNext())
			{
				Element subElt = (Element) pathIter.next();
				System.out.println("子根节点：" + subElt.getName()); // 拿到根节点的名称
				System.out.println("子根节点：" + subElt.getText()); // 拿到根节点的名称
				returnInfo.setPbocPath(subElt.getText());

			}
			Iterator detailsIter = rootElt.elementIterator("Details"); // 获取根节点下的子节点Output
			// 遍历PBOC_Path节点
			while (detailsIter.hasNext())
			{
				Element detailsElt = (Element) detailsIter.next();
				System.out.println("子根节点：" + detailsElt.getName()); // 拿到根节点的名称

				Iterator detailIters = detailsElt.elementIterator("Detail"); // 获取子节点Output下的子节点Variables
				// 遍历Header节点下的Response节点
				while (detailIters.hasNext())
				{
					Element detailElt = (Element) detailIters.next();
					System.out.println("子根节点：" + detailElt.getName()); // 拿到根节点的名称
					Iterator outPutIters = detailElt.elementIterator("Output");
					while (outPutIters.hasNext())
					{
						Element outPutElt = (Element) outPutIters.next();
						System.out.println("子根节点：" + outPutElt.getName()); // 拿到根节点的名称

						Iterator valIters = outPutElt
								.elementIterator("Variables");
						/*
						 * while (valIters.hasNext()) { Element valElt =
						 * (Element) valIters.next(); System.out.println("子根节点："
						 * + valElt.getName()); // 拿到根节点的名称
						 * 
						 * Iterator openTradeNumIters =
						 * valElt.elementIterator("Open_Trade_Num"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历开户数节点 while
						 * (openTradeNumIters.hasNext()) { Element
						 * openTradeNumElt = (Element) openTradeNumIters.next();
						 * System.out.println("子根节点：" +
						 * openTradeNumElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * openTradeNumElt.getText()); // 拿到根节点的名称
						 * returnInfo.setOpenTradeNum
						 * (openTradeNumElt.getText());
						 * 
						 * } Iterator openCreditCardIters =
						 * valElt.elementIterator("Open_CreditCard_Num"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历信用卡开户数节点 while
						 * (openCreditCardIters.hasNext()) { Element
						 * openCreditCardElt = (Element)
						 * openCreditCardIters.next();
						 * System.out.println("子根节点：" +
						 * openCreditCardElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * openCreditCardElt.getText()); // 拿到根节点的名称
						 * returnInfo.setOpenCreditCardNum(
						 * openCreditCardElt.getText()); } Iterator
						 * residentialMortgageNumIter =
						 * valElt.elementIterator("Residential_Mortgage_Num");
						 * // 获取根节点下的子节点PBOC_Path // 遍历房产抵押贷款数节点 while
						 * (residentialMortgageNumIter.hasNext()) { Element
						 * residentialMortgageNumElt = (Element)
						 * residentialMortgageNumIter.next();
						 * System.out.println("子根节点：" +
						 * residentialMortgageNumElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * residentialMortgageNumElt.getText()); // 拿到根节点的名称
						 * returnInfo
						 * .setResidentialMortgageNum(residentialMortgageNumElt
						 * .getText()); }
						 * 
						 * Iterator overDue30DayNumIter =
						 * valElt.elementIterator("Overdue_30day_Num"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历逾期30天以上的次数节点 while
						 * (overDue30DayNumIter.hasNext()) { Element
						 * overDue30DayNumElt = (Element)
						 * overDue30DayNumIter.next();
						 * System.out.println("子根节点：" +
						 * overDue30DayNumElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * overDue30DayNumElt.getText()); // 拿到根节点的名称
						 * returnInfo.
						 * setOverdue30dayNum(overDue30DayNumElt.getText()); }
						 * Iterator overDue60DayNumIter =
						 * valElt.elementIterator("Overdue_60day_Num"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历逾期60天以上的次数节点 while
						 * (overDue60DayNumIter.hasNext()) { Element
						 * overDue60DayNumElt = (Element)
						 * overDue60DayNumIter.next();
						 * System.out.println("子根节点：" +
						 * overDue60DayNumElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * overDue60DayNumElt.getText()); // 拿到根节点的名称
						 * returnInfo.setOverdue60dayNum(
						 * overDue60DayNumElt.getText()); } Iterator
						 * residentialMorOverDue60DayNumIter =
						 * valElt.elementIterator
						 * ("Residential_Mortgage_Overdue_60day_Num"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历房产抵押按揭还款逾期60天以上次数节点 while
						 * (residentialMorOverDue60DayNumIter.hasNext()) {
						 * Element residentialMorOverDue60DayNumElt = (Element)
						 * residentialMorOverDue60DayNumIter.next();
						 * System.out.println("子根节点：" +
						 * residentialMorOverDue60DayNumElt.getName()); //
						 * 拿到根节点的名称 System.out.println("子根节点：" +
						 * residentialMorOverDue60DayNumElt.getText()); //
						 * 拿到根节点的名称
						 * returnInfo.setResidentialMortgageOverdue60dayNum
						 * (residentialMorOverDue60DayNumElt.getText()); }
						 * Iterator creditUsedLimitIter =
						 * valElt.elementIterator("Credit_Used_limit"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历信用卡使用额度节点 while
						 * (creditUsedLimitIter.hasNext()) { Element
						 * creditUsedLimitElt = (Element)
						 * creditUsedLimitIter.next();
						 * System.out.println("子根节点：" +
						 * creditUsedLimitElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * creditUsedLimitElt.getText()); // 拿到根节点的名称
						 * returnInfo.
						 * setCreditUsedlimit(creditUsedLimitElt.getText()); }
						 * Iterator loansMonthlyPaymentIter =
						 * valElt.elementIterator("Loans_Monthly_Payment"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历个人贷款月供额节点 while
						 * (loansMonthlyPaymentIter.hasNext()) { Element
						 * loansMonthlyPaymentElt = (Element)
						 * loansMonthlyPaymentIter.next();
						 * System.out.println("子根节点：" +
						 * loansMonthlyPaymentElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * loansMonthlyPaymentElt.getText()); // 拿到根节点的名称
						 * returnInfo
						 * .setLoansMonthlyPayment(loansMonthlyPaymentElt
						 * .getText()); }
						 * 
						 * Iterator creditTotalLimitIter =
						 * valElt.elementIterator("Credit_Total_Limit"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历信用卡总额度节点 while
						 * (creditTotalLimitIter.hasNext()) { Element
						 * creditTotalLimitElt = (Element)
						 * creditTotalLimitIter.next();
						 * System.out.println("子根节点：" +
						 * creditTotalLimitElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * creditTotalLimitElt.getText()); // 拿到根节点的名称
						 * returnInfo
						 * .setCreditTotalLimit(creditTotalLimitElt.getText());
						 * }
						 * 
						 * Iterator personalLoanNumIter =
						 * valElt.elementIterator("Personal_Loan_Num"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历个人贷款笔数节点 while
						 * (personalLoanNumIter.hasNext()) { Element
						 * personalLoanNumElt = (Element)
						 * personalLoanNumIter.next();
						 * System.out.println("子根节点：" +
						 * personalLoanNumElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * personalLoanNumElt.getText()); // 拿到根节点的名称
						 * returnInfo.setPersonalLoanNum(
						 * personalLoanNumElt.getText()); } Iterator
						 * personalLoanTotalBalanceIter =
						 * valElt.elementIterator(
						 * "Personal_Loan_Total_Balance"); //
						 * 获取根节点下的子节点PBOC_Path // 遍历个人贷款总余额节点 while
						 * (personalLoanTotalBalanceIter.hasNext()) { Element
						 * personalLoanTotalBalanceElt = (Element)
						 * personalLoanTotalBalanceIter.next();
						 * System.out.println("子根节点：" +
						 * personalLoanTotalBalanceElt.getName()); // 拿到根节点的名称
						 * System.out.println("子根节点：" +
						 * personalLoanTotalBalanceElt.getText()); // 拿到根节点的名称
						 * returnInfo.setPersonalLoanTotalBalance(
						 * personalLoanTotalBalanceElt.getText()); }
						 * 
						 * }
						 */
						// 遍历SearchInfo信息
						Iterator searchInfoIters = outPutElt
								.elementIterator("SearchInfo");
						while (searchInfoIters.hasNext())
						{
							Element searchInfoElt = (Element) searchInfoIters
									.next();
							System.out.println("子根节点："
									+ searchInfoElt.getName()); // 拿到根节点的名称
							// 遍历pboc报告地址信息
							Iterator pbocReportPathIters = searchInfoElt
									.elementIterator("PBOC_Report_Path");
							while (pbocReportPathIters.hasNext())
							{
								Element pbocReportPathElt = (Element) pbocReportPathIters
										.next();
								System.out.println("子根节点："
										+ pbocReportPathElt.getName()); // 拿到根节点的名称
								System.out.println("子根节点："
										+ pbocReportPathElt.getText()); // 拿到根节点的名称
								returnInfo.setPbocReportPath(pbocReportPathElt
										.getText());
							}

							// 遍历SearchType信息
							Iterator searchTypeIters = searchInfoElt
									.elementIterator("SearchType");
							while (searchTypeIters.hasNext())
							{
								Element searchTypeElt = (Element) searchTypeIters
										.next();
								System.out.println("子根节点："
										+ searchTypeElt.getName()); // 拿到根节点的名称
								System.out.println("子根节点："
										+ searchTypeElt.getText()); // 拿到根节点的名称
								returnInfo.setSearchType(searchTypeElt
										.getText());
							}
							// 遍历SearchType信息
							Iterator searchDateIters = searchInfoElt
									.elementIterator("SearchDate");
							while (searchDateIters.hasNext())
							{
								Element searchDateElt = (Element) searchDateIters
										.next();
								System.out.println("子根节点："
										+ searchDateElt.getName()); // 拿到根节点的名称
								System.out.println("子根节点："
										+ searchDateElt.getText()); // 拿到根节点的名称
								returnInfo.setSearchDate(searchDateElt
										.getText());
							}

						}

						// 遍历returnInfo信息
						Iterator returnInfoIters = outPutElt
								.elementIterator("ReturnInfo");
						while (returnInfoIters.hasNext())
						{
							Element returnInfoElt = (Element) returnInfoIters
									.next();
							System.out.println("子根节点："
									+ returnInfoElt.getName()); // 拿到根节点的名称
							// 遍历returnCode信息
							Iterator returnCodeIters = returnInfoElt
									.elementIterator("Return_Code");
							while (returnCodeIters.hasNext())
							{
								Element returnCodeElt = (Element) returnCodeIters
										.next();
								System.out.println("子根节点："
										+ returnCodeElt.getName()); // 拿到根节点的名称
								System.out.println("子根节点："
										+ returnCodeElt.getText()); // 拿到根节点的名称
								returnInfo.setReturnMessage(returnCodeElt
										.getText());
							}
							// 遍历Return_Message信息
							Iterator returnMsgIters = returnInfoElt
									.elementIterator("Return_Message");
							while (returnMsgIters.hasNext())
							{
								Element returnMsgElt = (Element) returnMsgIters
										.next();
								System.out.println("子根节点："
										+ returnMsgElt.getName()); // 拿到根节点的名称
								System.out.println("子根节点："
										+ returnMsgElt.getText()); // 拿到根节点的名称
								returnInfo.setReturnMessage(returnMsgElt
										.getText());
							}
						}
					}

				}

			}
		}
		catch (DocumentException e)
		{
			e.printStackTrace();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return returnInfo;
	}

}
