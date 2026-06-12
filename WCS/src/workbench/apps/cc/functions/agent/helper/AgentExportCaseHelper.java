package workbench.apps.cc.functions.agent.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AgentExportCaseHelper {

	
/*	static public   List createDetailHeader(){
		List list = new ArrayList();
		list.add("催收索引号");
		list.add("外包序号");
		list.add("手别");
		list.add("委外公司号");
		list.add("持卡人号");
		list.add("姓名");
		list.add("身份证号");
		list.add("住宅电话");
		list.add("公司电话");
		list.add("持卡人手机");
		list.add("联系人公司电话");
		list.add("住宅地址1");
		list.add("住宅地址2");
		list.add("住宅地址3");
		list.add("单位名称");
		list.add("持卡人公司地址1");
		list.add("持卡人公司地址2");
		list.add("持卡人公司地址3");
		list.add("持卡人通讯地址1");
		list.add("持卡人通讯地址2");
		list.add("持卡人通讯地址3");
		list.add("持卡人通讯城市");
		list.add("持卡人通讯省");
		list.add("职业详情-城市");
		list.add("职业详情-省名");
		list.add("持卡人通讯邮政编码");
		list.add("备注");
		list.add("电邮地址");
		list.add("联系人姓名");
		list.add("联系人与持卡人关系");
		list.add("联系人地址1");   
		list.add("联系人地址2");
		list.add("联系人公司名称 ");
		list.add("联系人公司地址1");
		list.add("联系人公司地址2");
		list.add("联系人手机号码");
		list.add("联系人证件号");
		list.add("联系人住宅电话");
		list.add("分行号");
		list.add("帐号");
		list.add("支行号 ");
		list.add("户标");
		list.add("卡类");
		list.add("户口未被对消余额");
		list.add("超限金额");
		list.add("最后缴款金额");
		list.add("最后还款日");
		list.add("最后消费日");
		list.add("最后提现日");
		list.add("最后延滞日");
		list.add("卡号");
		list.add("卡标");
		list.add("保证金");
		list.add("卡片状态");
		list.add("币别");
		list.add("实际追收额");
		list.add("折合人民币");
		list.add("案件费用(RMB)");
		
		//add by gavin for extend field
		list.add("备用联系电话");
		list.add("直系亲属关系");
		list.add("直系亲属联系电话");
		list.add("直系亲属手机号码");
		list.add("小灵通号码");
		list.add("紧急联系人手机域");
		list.add("户籍地址-省名");
		list.add("户籍地址-城市");
		list.add("户籍地址-地址");
		list.add("催收备注栏");
		//end of add
		
		return list;
	}
	
	static public   List createAcctDetailHeader(){
		List list = new ArrayList();
		list.add("催收索引号");
		list.add("外包序号");
		list.add("手别");
		list.add("委外公司号");
		list.add("持卡人号");
		list.add("姓名");
		list.add("身份证号");
		list.add("住宅电话");
		list.add("公司电话");
		list.add("持卡人手机");
		list.add("联系人公司电话");
		list.add("住宅地址1");
		list.add("住宅地址2");
		list.add("住宅地址3");	
		list.add("单位名称");
		list.add("持卡人公司地址1");
		list.add("持卡人公司地址2");
		list.add("持卡人公司地址3");
		list.add("持卡人通讯地址1");
		list.add("持卡人通讯地址2");
		list.add("持卡人通讯地址3");
		list.add("持卡人通讯城市");
		list.add("持卡人通讯省");
		list.add("职业详情-城市");
		list.add("职业详情-省名");
		list.add("持卡人通讯邮政编码");
		list.add("备注");
		list.add("电邮地址");
		list.add("联系人姓名");
		list.add("联系人与持卡人关系");
		list.add("联系人地址1");   
		list.add("联系人地址2");
		list.add("联系人公司名称 ");
		list.add("联系人公司地址1");
		list.add("联系人公司地址2");
		list.add("联系人手机号码");
		list.add("联系人证件号");
		list.add("联系人住宅电话");
		list.add("分行号");
		list.add("帐号");
		list.add("支行号 ");
		list.add("户标");
		list.add("卡类");
		list.add("户口未被对消余额");
		list.add("超限金额");
		list.add("最后缴款金额");
		list.add("最后还款日");
		list.add("最后消费日");
		list.add("最后提现日");
		list.add("最后延滞日");
		list.add("卡号");
		list.add("卡标");
		list.add("保证金");
		list.add("卡片状态");
		list.add("币别");
		list.add("实际追收额");
		list.add("折合人民币");
		list.add("案件费用(RMB)");
		
		list.add("活动订货数");
		list.add("最后委外备注");
		// by derek 解决带出详细资料表头缺失问题
		list.add("备用联系电话");
		list.add("直系亲属关系");
		list.add("直系亲属联系电话");
		list.add("直系亲属手机号码");
		list.add("小灵通号码");
		list.add("紧急联系人手机");
		list.add("户籍地址-省名");
		list.add("户籍地址-城市");
		list.add("户籍地址-地址");
		list.add("催收备注");
		//end

		return list;
	}
*/	
	static public   List createDetailHeader(){
		List list = new ArrayList();
		list.add("催收索引号");
		list.add("外包序号");
		list.add("手别");
		list.add("委外公司号");
		list.add("持卡人号");
		list.add("姓名");
		list.add("身份证号");
		list.add("住宅电话");
		list.add("公司电话");
		list.add("持卡人手机");
		list.add("联系人公司电话");
		list.add("住宅地址1");
		list.add("住宅地址2");
		list.add("住宅地址3");
		list.add("单位名称");
		list.add("持卡人公司地址1");
		list.add("持卡人公司地址2");
		list.add("持卡人公司地址3");
		list.add("持卡人通讯地址1");
		list.add("持卡人通讯地址2");
		list.add("持卡人通讯地址3");
		list.add("持卡人通讯城市");
		list.add("持卡人通讯省");
		list.add("职业详情-城市");
		list.add("职业详情-省名");
		list.add("持卡人通讯邮政编码");
		list.add("备注");
		list.add("电邮地址");
		list.add("联系人姓名");
		list.add("联系人与持卡人关系");
		list.add("联系人地址1");   
		list.add("联系人地址2");
		list.add("联系人公司名称 ");
		list.add("联系人公司地址1");
		list.add("联系人公司地址2");
		list.add("联系人手机号码");
		list.add("联系人证件号");
		list.add("联系人住宅电话");
		list.add("分行号");
		list.add("帐号");
		list.add("支行号 ");
		list.add("户标");
		list.add("卡类");
		list.add("户口未被对消余额");
		list.add("超限金额");
		list.add("最后缴款金额");
		list.add("最后还款日");
		list.add("最后消费日");
		list.add("最后提现日");
		list.add("最后延滞日");
		list.add("卡号");
		list.add("卡标");
		list.add("保证金");
		list.add("卡片状态");
		list.add("币别");
		list.add("实际追收额");
		list.add("折合人民币");
		list.add("案件费用(RMB)");
		
		//add by gavin for extend field
		list.add("备用联系电话");
		list.add("直系亲属关系");
		list.add("直系亲属联系电话");
		list.add("直系亲属手机号码");
		list.add("小灵通号码");
		list.add("紧急联系人手机域");
		list.add("户籍地址-省名");
		list.add("户籍地址-城市");
		list.add("户籍地址-地址");
		list.add("催收备注栏");
		//end of add
		
		return list;
	}

	static public   List createAcctDetailHeader(){
		List list = new ArrayList();
		list.add("催收索引号");
		list.add("外包序号");
		list.add("手别");
		list.add("委外公司号");
		list.add("持卡人号");
		list.add("姓名");
		list.add("身份证号");
		list.add("住宅电话");
		list.add("公司电话");
		list.add("持卡人手机");
		list.add("联系人公司电话");
		list.add("住宅地址1");
		list.add("住宅地址2");
		list.add("住宅地址3");	
		list.add("单位名称");
		list.add("持卡人公司地址1");
		list.add("持卡人公司地址2");
		list.add("持卡人公司地址3");
		list.add("持卡人通讯地址1");
		list.add("持卡人通讯地址2");
		list.add("持卡人通讯地址3");
		list.add("持卡人通讯城市");
		list.add("持卡人通讯省");
		list.add("职业详情-城市");
		list.add("职业详情-省名");
		list.add("持卡人通讯邮政编码");
		list.add("备注");
		list.add("电邮地址");
		list.add("联系人姓名");
		list.add("联系人与持卡人关系");
		list.add("联系人地址1");   
		list.add("联系人地址2");
		list.add("联系人公司名称 ");
		list.add("联系人公司地址1");
		list.add("联系人公司地址2");
		list.add("联系人手机号码");
		list.add("联系人证件号");
		list.add("联系人住宅电话");
		list.add("分行号");
		list.add("帐号");
		list.add("支行号 ");
		list.add("户标");
		list.add("卡类");
		list.add("户口未被对消余额");
		list.add("超限金额");
		list.add("最后缴款金额");
		list.add("最后还款日");
		list.add("最后消费日");
		list.add("最后提现日");
		list.add("最后延滞日");
		list.add("卡号");
		list.add("卡标");
		list.add("保证金");
		list.add("卡片状态");
		list.add("币别");
		list.add("实际追收额");
		list.add("折合人民币");
		list.add("案件费用(RMB)");
		
		list.add("活动订货数");
		list.add("最后委外备注");
		// by derek 解决带出详细资料表头缺失问题
		list.add("备用联系电话");
		list.add("直系亲属关系");
		list.add("直系亲属联系电话");
		list.add("直系亲属手机号码");
		list.add("小灵通号码");
		list.add("紧急联系人手机");
		list.add("户籍地址-省名");
		list.add("户籍地址-城市");
		list.add("户籍地址-地址");
		list.add("催收备注");
		//end

		return list;
	}

//	暂时这样完成，以后需要变成XML的配置文件
	// 名单的表头
	static public   List createSummaryColumnHeader(){
		List  titleList = new ArrayList();

		titleList.add("序号");titleList.add("外包序号");titleList.add("姓名");titleList.add("身份证号");
		titleList.add("帐号");titleList.add("最后延滞日");titleList.add("卡号");titleList.add("保证金");
		titleList.add("币别");titleList.add("实际追收额");titleList.add("折合人民币");

		return titleList;
	}
	
	
/*	static public List createCustActionHeader(){
		List list = new ArrayList();
		//list.add("委外序号");
		list.add("催收索引号");list.add("客户号");
		list.add("行动日期");list.add("行动结果");list.add("行动备注"); list.add("联系人关系");
		list.add("行动地点");list.add("行动联系人");list.add("承诺日期");list.add("承诺金额");
		list.add("行动方法类型");list.add("行动代码");		 
		return list;
	}
*/
	static public List createCustActionHeader(){
		List list = new ArrayList();
		//list.add("委外序号");
		list.add("催收索引号");list.add("客户号");
		list.add("行动日期");list.add("行动结果");list.add("行动备注"); list.add("联系人关系");
		list.add("行动地点");list.add("行动联系人");list.add("承诺日期");list.add("承诺金额");
		list.add("行动方法类型");list.add("行动代码");		 
		return list;
	}

	
	static public  List findSummaryFromDetail(List detailList){

		List  sumList = new ArrayList();
		int size = detailList.size();
		for (int i = 0; i < size; i++) {
			Map map = (Map)detailList.get(i);
			List list = new ArrayList();
			list.add(String.valueOf(i+1));
			list.add(map.get("agent_seq"));
			list.add(map.get("custlname"));
			list.add(map.get("CUSTIDNBR"));
			list.add(map.get("acctnbr"));
			list.add(map.get("ACCTDTLDLQ"));
			list.add(map.get("crdnbr"));
			list.add(map.get("CRDGUAR"));
			list.add(map.get("ACCTCURR"));
			list.add(map.get("plac_amt"));
			list.add(map.get("finalamt"));
			sumList.add(list);
		}
		return sumList;
	}


}
