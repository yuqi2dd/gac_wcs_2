<%@ page import="net.atos.wcs.entity.pbc.BasicInfo" %>
<%@ page import="net.atos.wcs.entity.pbc.CreditInfo" %>
<%@ page import="net.atos.wcs.entity.pbc.PublicInfo" %>
<%--<%@ include file="/basepage/module/datalist_header.jsp" %>--%>
<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script src="<%=basePath%>ui/scripts/watermark.js" type="text/javascript"></script>
	<style type="text/css">
		td{border:1px solid #ddd;}
		#myTitle{background-color:#F1F1F1;}
	</style>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body oncontextmenu="return false;" onselectstart="return false;">

<div class="page-content">
	<!-- BEGIN portlet -->
	<div class="portlet colors">
		<!-- BEGIN Category Title-->
		<div class="portlet-title">
			<div class="caption"><i class="fa-home"></i><span id="table_title"></span></div>
		</div>
		<!-- END Category Title-->
		<div class="portlet-row">
<script>
	var TABLE_NAME ="报告查询";
	watermark({watermark_txt:'<%=session.getAttribute("username")%> '+getCurrTime()});

	function getCurrTime() {
		var date = new Date();
		this.year = date.getFullYear();
		this.month = date.getMonth() + 1;
		this.date = date.getDate();
		this.hour = date.getHours() < 10 ? "0" + date.getHours() : date.getHours();
		this.minute = date.getMinutes() < 10 ? "0" + date.getMinutes() : date.getMinutes();
		this.second = date.getSeconds() < 10 ? "0" + date.getSeconds() : date.getSeconds();
		var currentTime = this.year+'-'+this.month + '-' + this.date + ' ' + this.hour + ':' + this.minute + ':' + this.second;
		return currentTime;
	}
	window.document.oncontextmenu = function(){return false;}
</script>
<%--					个人基本信息					--%>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th colspan="6" style="text-align:center">个人基本信息</th>
		</tr>
	</thead>
	<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((BasicInfo)request.getAttribute("basicInfo")).getPhoneMap().keySet().size()+7%>">车主<br>信息</td>
			<td width="19%">姓名</td>
			<td width="19%">证件类型</td>
			<td width="19%">证件号码</td>
			<td width="19%">出身日期</td>
			<td>婚姻状态</td>
		</tr>
		<tr>
			<td><c:out value="${basicInfo.custName}" /></td>
			<td><c:out value="${basicInfo.idType}" /></td>
			<td><c:out value="${basicInfo.idNumber}" /></td>
			<td><c:out value="${basicInfo.birthday}" /></td>
			<td><c:out value="${basicInfo.spouseStatus}" /></td>
		</tr>
		<tr id="myTitle">
			<td>学历</td>
			<td>学位</td>
			<td>就业状况</td>
			<td>国籍</td>
			<td>电子邮箱</td>
		</tr>
		<tr>
			<td><c:out value="${basicInfo.education}" /></td>
			<td><c:out value="${basicInfo.qualification}" /></td>
			<td><c:out value="${basicInfo.workStatus}" /></td>
			<td><c:out value="${basicInfo.nationality}" /></td>
			<td><c:out value="${basicInfo.email}" /></td>
		</tr>
		<tr id="myTitle">
			<td colspan="2">通信地址</td>
			<td colspan="3">户籍地址</td>
		</tr>
		<tr>
			<td colspan="2"><c:out value="${basicInfo.contactAddress}" /></td>
			<td colspan="3"><c:out value="${basicInfo.hukouAddress}" /></td>
		</tr>
		<tr id="myTitle">
			<td>手机号码</td>
			<td>信息更新日期</td>
			<td>&nbsp;</td>
			<td>&nbsp;</td>
			<td>&nbsp;</td>
		</tr>
		<c:forEach var="phone" items="${basicInfo.phoneMap}" varStatus="vt">
			<tr>
				<td><c:out value="${phone.key}" /></td>
				<td><c:out value="${phone.value}" /></td>
				<td>&nbsp;</td>
				<td>&nbsp;</td>
				<td>&nbsp;</td>
			</tr>
		</c:forEach>
	</tbody>
</table>
<br/>
<c:if test="${(basicInfo.spouseName!=null&&basicInfo.spouseName!='')||(basicInfo.spouseIdType!=null&&basicInfo.spouseIdType!='')
            ||(basicInfo.spouseIdNumber!=null&&basicInfo.spouseIdNumber!='')||(basicInfo.spouseWorkCompany!=null&&basicInfo.spouseWorkCompany!='')
            ||(basicInfo.spousePhone!=null&&basicInfo.spousePhone!='')}">
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="2">配偶<br>信息</td>
		<td width="19%">姓名</td>
		<td width="19%">证件类型</td>
		<td width="19%">证件号码</td>
		<td width="19%">工作单位</td>
		<td>联系电话</td>
	</tr>
	<tr>
		<td><c:out value="${basicInfo.spouseName}" /></td>
		<td><c:out value="${basicInfo.spouseIdType}" /></td>
		<td><c:out value="${basicInfo.spouseIdNumber}" /></td>
		<td><c:out value="${basicInfo.spouseWorkCompany}" /></td>
		<td><c:out value="${basicInfo.spousePhone}" /></td>
	</tr>
	</tbody>
</table>
</c:if>
<br/>
            <%if(((BasicInfo)request.getAttribute("basicInfo")).getAddressInfoList().size()>0){%>
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="<%=((BasicInfo)request.getAttribute("basicInfo")).getAddressInfoList().size()+1%>">住宅<br>地址</td>
		<td width="21%">居住地址</td>
		<td width="21%">住宅电话</td>
		<td width="21%">居住状况</td>
		<td>信息更新日期</td>
	</tr>
	<c:forEach var="addressInfo" items="${basicInfo.addressInfoList}" varStatus="vt">
		<tr>
			<td><c:out value="${addressInfo.address}" /></td>
			<td><c:out value="${addressInfo.phone}" /></td>
			<td><c:out value="${addressInfo.situation}" /></td>
			<td><c:out value="${addressInfo.updateDate}" /></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
            <%}%>
<br/>
            <%if(((BasicInfo)request.getAttribute("basicInfo")).getOccupationInfoList().size()>0){%>
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="<%=((BasicInfo)request.getAttribute("basicInfo")).getOccupationInfoList().size()+1%>">单位<br>地址</td>
		<td width="21%">工作单位</td>
		<td width="21%">单位性质</td>
		<td width="21%">单位地址</td>
		<td>单位电话</td>
	</tr>
	<c:forEach var="occupationInfo" items="${basicInfo.occupationInfoList}" varStatus="vt">
		<tr>
			<td><c:out value="${occupationInfo.company}" /></td>
			<td><c:out value="${occupationInfo.industry}" /></td>
			<td><c:out value="${occupationInfo.address}" /></td>
			<td><c:out value="${occupationInfo.phone}" /></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
            <%}%>

<%--					信息概要					--%>
<br/>
<c:if test="${(infoSumm.score!=null&&infoSumm.score!='')||(infoSumm.position!=null&&infoSumm.position!='')
            ||(infoSumm.factor!=null&&infoSumm.factor!='')}">
<table class="dataTable table-striped table-hover">
	<thead>
	<tr id="myTitle">
		<th colspan="5" style="text-align:center">信息概要</th>
	</tr>
	</thead>
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="2">风险<br>评分</td>
		<td width="21%">风险评分</td>
		<td width="21%">相对位置</td>
		<td width="21%">说明</td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.score}" /></td>
		<td><c:out value="${infoSumm.position}" /></td>
		<td><c:out value="${infoSumm.factor}" /></td>
		<td>&nbsp;</td>
	</tr>
	</tbody>
</table>
</c:if>
<br/>
<c:if test="${(infoSumm.houseLoanBits!=null&&infoSumm.houseLoanBits!='')||(infoSumm.hlFirstMonth!=null&&infoSumm.hlFirstMonth!='')
            ||(infoSumm.commercialHouseLoanBits!=null&&infoSumm.commercialHouseLoanBits!='')||(infoSumm.chlFirstMonth!=null&&infoSumm.chlFirstMonth!='')
            ||(infoSumm.otherLoanBits!=null&&infoSumm.otherLoanBits!='')||(infoSumm.olFirstMonth!=null&&infoSumm.olFirstMonth!='')
            ||(infoSumm.creditAccNum!=null&&infoSumm.creditAccNum!='')||(infoSumm.caFirstMonth!=null&&infoSumm.caFirstMonth!='')
            ||(infoSumm.debitAccNum!=null&&infoSumm.debitAccNum!='')||(infoSumm.daFirstMonth!=null&&infoSumm.daFirstMonth!='')
            ||(infoSumm.otherCategoryLoanBits!=null&&infoSumm.otherCategoryLoanBits!='')||(infoSumm.oclFirstMonth!=null&&infoSumm.oclFirstMonth!='')
            ||(infoSumm.sumOfAbove!=null&&infoSumm.sumOfAbove!='')||(infoSumm.minimumOfAbove!=null&&infoSumm.minimumOfAbove!='')}">
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="8">其他<br>信息</td>
		<td width="21%">业务类型</td>
		<td width="21%">&nbsp;</td>
		<td width="21%">账户数</td>
		<td>首笔业务发放月份</td>
	</tr>
	<tr>
		<td id="myTitle" rowspan="3">贷款</td>
		<td id="myTitle">个人住房贷款</td>
		<td><c:out value="${infoSumm.houseLoanBits}" /></td>
		<td><c:out value="${infoSumm.hlFirstMonth}" /></td>
	</tr>
	<tr>
		<td id="myTitle">个人商用房贷款</td>
		<td><c:out value="${infoSumm.commercialHouseLoanBits}" /></td>
		<td><c:out value="${infoSumm.chlFirstMonth}" /></td>
	</tr>
	<tr>
		<td id="myTitle">其他类型贷款</td>
		<td><c:out value="${infoSumm.otherLoanBits}" /></td>
		<td><c:out value="${infoSumm.olFirstMonth}" /></td>
	</tr>
	<tr>
		<td id="myTitle" rowspan="2">信用卡</td>
		<td id="myTitle">贷记卡</td>
		<td><c:out value="${infoSumm.creditAccNum}" /></td>
		<td><c:out value="${infoSumm.caFirstMonth}" /></td>
	</tr>
	<tr>
		<td id="myTitle">准贷记卡</td>
		<td><c:out value="${infoSumm.debitAccNum}" /></td>
		<td><c:out value="${infoSumm.daFirstMonth}" /></td>
	</tr>
	<tr>
		<td id="myTitle">其他</td>
		<td>--</td>
		<td><c:out value="${infoSumm.otherCategoryLoanBits}" /></td>
		<td><c:out value="${infoSumm.oclFirstMonth}" /></td>
	</tr>
	<tr>
		<td id="myTitle" colspan="2">合计</td>
		<td><c:out value="${infoSumm.sumOfAbove}" /></td>
		<td><c:out value="${infoSumm.minimumOfAbove}" /></td>
	</tr>
	</tbody>
</table>
</c:if>
<br/>
<c:if test="${(infoSumm.assetAccNum!=null&&infoSumm.assetAccNum!='')||(infoSumm.assetBal!=null&&infoSumm.assetBal!='')
            ||(infoSumm.advancesAccNum!=null&&infoSumm.advancesAccNum!='')||(infoSumm.advancesBal!=null&&infoSumm.advancesBal!='')
            ||(infoSumm.badDebtsBits!=null&&infoSumm.badDebtsBits!='')||(infoSumm.badDebtsBal!=null&&infoSumm.badDebtsBal!='')
            ||(infoSumm.noCyclicODAccNum!=null&&infoSumm.noCyclicODAccNum!='')||(infoSumm.noCyclicODMonthNum!=null&&infoSumm.noCyclicODMonthNum!='')
            ||(infoSumm.noCyclicODMaxAmt!=null&&infoSumm.noCyclicODMaxAmt!='')||(infoSumm.noCyclicODMaxNum!=null&&infoSumm.noCyclicODMaxNum!='')
            ||(infoSumm.cyclicODAccNum!=null&&infoSumm.cyclicODAccNum!='')||(infoSumm.cyclicODMonthNum!=null&&infoSumm.cyclicODMonthNum!='')
            ||(infoSumm.cyclicODMaxAmt!=null&&infoSumm.cyclicODMaxAmt!='')||(infoSumm.cyclicODMaxNum!=null&&infoSumm.cyclicODMaxNum!='')
            ||(infoSumm.cyclicQuotaODAccNum!=null&&infoSumm.cyclicQuotaODAccNum!='')||(infoSumm.cyclicQuotaODMonthNum!=null&&infoSumm.cyclicQuotaODMonthNum!='')
            ||(infoSumm.cyclicQuotaODMaxAmt!=null&&infoSumm.cyclicQuotaODMaxAmt!='')||(infoSumm.cyclicQuotaODMaxNum!=null&&infoSumm.cyclicQuotaODMaxNum!='')
            ||(infoSumm.creditODAccNum!=null&&infoSumm.creditODAccNum!='')||(infoSumm.minimumOfAbove!=null&&infoSumm.minimumOfAbove!='')
            ||(infoSumm.creditODMaxAmt!=null&&infoSumm.creditODMaxAmt!='')||(infoSumm.creditODMaxNum!=null&&infoSumm.creditODMaxNum!='')
            ||(infoSumm.debitODAccNum!=null&&infoSumm.debitODAccNum!='')||(infoSumm.debitODMonthNum!=null&&infoSumm.debitODMonthNum!='')
            ||(infoSumm.debitODMaxAmt!=null&&infoSumm.debitODMaxAmt!='')||(infoSumm.debitODMaxNum!=null&&infoSumm.debitODMaxNum!='')}">
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="14">逾期<br>违约<br>信息<br>汇总</td>
		<td colspan="5" style="text-align:center">被追偿信息汇总</td>
	</tr>
	<tr id="myTitle">
		<td width="19%">业务类型</td>
		<td colspan="2">账户数</td>
		<td colspan="2">余额</td>
	</tr>
	<tr>
		<td id="myTitle">资产处置业务</td>
		<td colspan="2"><c:out value="${infoSumm.assetAccNum}" /></td>
		<td colspan="2"><c:out value="${infoSumm.assetBal}" /></td>
	</tr>
	<tr>
		<td id="myTitle">垫款业务</td>
		<td colspan="2"><c:out value="${infoSumm.advancesAccNum}" /></td>
		<td colspan="2"><c:out value="${infoSumm.advancesBal}" /></td>
	</tr>
	<tr id="myTitle">
		<td colspan="5" style="text-align:center">呆账信息汇总</td>
	</tr>
	<tr id="myTitle">
		<td>账户数</td>
		<td width="19%">余额</td>
		<td colspan="3">&nbsp;</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.badDebtsBits}" /></td>
		<td><c:out value="${infoSumm.badDebtsBal}" /></td>
		<td colspan="3">&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="5" style="text-align:center">逾期（透支）信息汇总</td>
	</tr>
	<tr id="myTitle">
		<td>账户类型</td>
		<td>账户数</td>
		<td width="19%">月份数</td>
		<td width="19%">单月最高逾期/ 透支总额</td>
		<td>最长逾期/ 透支月数</td>
	</tr>
	<tr>
		<td id="myTitle">银行卡类业务</td>
		<td><c:out value="${infoSumm.noCyclicODAccNum}" /></td>
		<td><c:out value="${infoSumm.noCyclicODMonthNum}" /></td>
		<td><c:out value="${infoSumm.noCyclicODMaxAmt}" /></td>
		<td><c:out value="${infoSumm.noCyclicODMaxNum}" /></td>
	</tr>
	<tr>
		<td id="myTitle">银行卡类业务</td>
		<td><c:out value="${infoSumm.cyclicODAccNum}" /></td>
		<td><c:out value="${infoSumm.cyclicODMonthNum}" /></td>
		<td><c:out value="${infoSumm.cyclicODMaxAmt}" /></td>
		<td><c:out value="${infoSumm.cyclicODMaxNum}" /></td>
	</tr>
	<tr>
		<td id="myTitle">银行卡类业务</td>
		<td><c:out value="${infoSumm.cyclicQuotaODAccNum}" /></td>
		<td><c:out value="${infoSumm.cyclicQuotaODMonthNum}" /></td>
		<td><c:out value="${infoSumm.cyclicQuotaODMaxAmt}" /></td>
		<td><c:out value="${infoSumm.cyclicQuotaODMaxNum}" /></td>
	</tr>
	<tr>
		<td id="myTitle">银行卡类业务</td>
		<td><c:out value="${infoSumm.creditODAccNum}" /></td>
		<td><c:out value="${infoSumm.creditODMonthNum}" /></td>
		<td><c:out value="${infoSumm.creditODMaxAmt}" /></td>
		<td><c:out value="${infoSumm.creditODMaxNum}" /></td>
	</tr>
	<tr>
		<td id="myTitle">银行卡类业务</td>
		<td><c:out value="${infoSumm.debitODAccNum}" /></td>
		<td><c:out value="${infoSumm.debitODMonthNum}" /></td>
		<td><c:out value="${infoSumm.debitODMaxAmt}" /></td>
		<td><c:out value="${infoSumm.debitODMaxNum}" /></td>
	</tr>
	</tbody>
</table>
</c:if>
<br/>
<c:if test="${(infoSumm.normalNoCyclicOrgNum!=null&&infoSumm.normalNoCyclicOrgNum!='')||(infoSumm.normalNoCyclicAccNum!=null&&infoSumm.normalNoCyclicAccNum!='')
            ||(infoSumm.normalNoCyclicMaxAmt!=null&&infoSumm.normalNoCyclicMaxAmt!='')||(infoSumm.normalNoCyclicBal!=null&&infoSumm.normalNoCyclicBal!='')
            ||(infoSumm.normalNoCyclicAvgAmt!=null&&infoSumm.normalNoCyclicAvgAmt!='')||(infoSumm.normalCyclicQuotaOrgNum!=null&&infoSumm.normalCyclicQuotaOrgNum!='')
            ||(infoSumm.normalCyclicQuotaAccNum!=null&&infoSumm.normalCyclicQuotaAccNum!='')||(infoSumm.normalCyclicQuotaMaxAmt!=null&&infoSumm.normalCyclicQuotaMaxAmt!='')
            ||(infoSumm.normalCyclicQuotaBal!=null&&infoSumm.normalCyclicQuotaBal!='')||(infoSumm.normalCyclicQuotaAvgAmt!=null&&infoSumm.normalCyclicQuotaAvgAmt!='')
            ||(infoSumm.normalCyclicOrgNum!=null&&infoSumm.normalCyclicOrgNum!='')||(infoSumm.normalCyclicAccNum!=null&&infoSumm.normalCyclicAccNum!='')
            ||(infoSumm.normalCyclicMaxAmt!=null&&infoSumm.normalCyclicMaxAmt!='')||(infoSumm.normalCyclicBal!=null&&infoSumm.normalCyclicBal!='')
            ||(infoSumm.normalCyclicAvgAmt!=null&&infoSumm.normalCyclicAvgAmt!='')||(infoSumm.normalCreditOrgNum!=null&&infoSumm.normalCreditOrgNum!='')
            ||(infoSumm.normalCreditAccNum!=null&&infoSumm.normalCreditAccNum!='')||(infoSumm.normalCreditMaxAmt!=null&&infoSumm.normalCreditMaxAmt!='')
            ||(infoSumm.normalCreditBal!=null&&infoSumm.normalCreditBal!='')||(infoSumm.normalCreditAvgAmt!=null&&infoSumm.normalCreditAvgAmt!='')
            ||(infoSumm.normalDebitOrgNum!=null&&infoSumm.normalDebitOrgNum!='')||(infoSumm.normalDebitAccNum!=null&&infoSumm.normalDebitAccNum!='')
            ||(infoSumm.normalDebitMaxAmt!=null&&infoSumm.normalDebitMaxAmt!='')||(infoSumm.normalDebitBal!=null&&infoSumm.normalDebitBal!='')
            ||(infoSumm.normalDebitAvgAmt!=null&&infoSumm.normalDebitAvgAmt!='')||(infoSumm.srdPersonalAccNum!=null&&infoSumm.srdPersonalAccNum!='')
            ||(infoSumm.srdPersonalAmt!=null&&infoSumm.srdPersonalAmt!='')||(infoSumm.srdPersonalBal!=null&&infoSumm.srdPersonalBal!='')
            ||(infoSumm.otherPersonalAccNum!=null&&infoSumm.otherPersonalAccNum!='')||(infoSumm.otherPersonalAmt!=null&&infoSumm.otherPersonalAmt!='')
            ||(infoSumm.otherPersonalBal!=null&&infoSumm.otherPersonalBal!='')||(infoSumm.srdEnterpriseAccNum!=null&&infoSumm.srdEnterpriseAccNum!='')
            ||(infoSumm.srdEnterpriseAmt!=null&&infoSumm.srdEnterpriseAmt!='')||(infoSumm.srdEnterpriseBal!=null&&infoSumm.srdEnterpriseBal!='')
            ||(infoSumm.otherEnterpriseAccNum!=null&&infoSumm.otherEnterpriseAccNum!='')||(infoSumm.otherEnterpriseAmt!=null&&infoSumm.otherEnterpriseAmt!='')
            ||(infoSumm.otherEnterpriseBal!=null&&infoSumm.otherEnterpriseBal!='')}">
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="29">负债<br>信息</td>
		<td colspan="6">账户类型一</td>
	</tr>
	<tr id="myTitle">
		<td width="15%">管理机构数</td>
		<td width="15%">账户数</td>
		<td width="15%">授信总额</td>
		<td width="15%">余额</td>
		<td width="15%">最近6个月平均应还款</td>
		<td width="15%">&nbsp;</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.normalNoCyclicOrgNum}" /></td>
		<td><c:out value="${infoSumm.normalNoCyclicAccNum}" /></td>
		<td><c:out value="${infoSumm.normalNoCyclicMaxAmt}" /></td>
		<td><c:out value="${infoSumm.normalNoCyclicBal}" /></td>
		<td><c:out value="${infoSumm.normalNoCyclicAvgAmt}" /></td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td colspan="6">&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="6">账户类型二</td>
	</tr>
	<tr id="myTitle">
		<td>管理机构数</td>
		<td>账户数</td>
		<td>授信总额</td>
		<td>余额</td>
		<td>最近6个月平均应还款</td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.normalCyclicQuotaOrgNum}" /></td>
		<td><c:out value="${infoSumm.normalCyclicQuotaAccNum}" /></td>
		<td><c:out value="${infoSumm.normalCyclicQuotaMaxAmt}" /></td>
		<td><c:out value="${infoSumm.normalCyclicQuotaBal}" /></td>
		<td><c:out value="${infoSumm.normalCyclicQuotaAvgAmt}" /></td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td colspan="6">&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="6">账户类型三</td>
	</tr>
	<tr id="myTitle">
		<td>管理机构数</td>
		<td>账户数</td>
		<td>授信总额</td>
		<td>余额</td>
		<td>最近6个月平均应还款</td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.normalCyclicOrgNum}" /></td>
		<td><c:out value="${infoSumm.normalCyclicAccNum}" /></td>
		<td><c:out value="${infoSumm.normalCyclicMaxAmt}" /></td>
		<td><c:out value="${infoSumm.normalCyclicBal}" /></td>
		<td><c:out value="${infoSumm.normalCyclicAvgAmt}" /></td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td colspan="6">&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="6">账户类型四</td>
	</tr>
	<tr id="myTitle">
		<td>管理机构数</td>
		<td>账户数</td>
		<td>授信总额</td>
		<td>已用额度</td>
		<td>最近6个月平均使用额度</td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.normalCreditOrgNum}" /></td>
		<td><c:out value="${infoSumm.normalCreditAccNum}" /></td>
		<td><c:out value="${infoSumm.normalCreditMaxAmt}" /></td>
		<td><c:out value="${infoSumm.normalCreditBal}" /></td>
		<td><c:out value="${infoSumm.normalCreditAvgAmt}" /></td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td colspan="6">&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="6">账户类型五</td>
	</tr>
	<tr id="myTitle">
		<td>管理机构数</td>
		<td>账户数</td>
		<td>授信总额</td>
		<td>透支余额</td>
		<td>最近6个月平均透支余额</td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.normalDebitOrgNum}" /></td>
		<td><c:out value="${infoSumm.normalDebitAccNum}" /></td>
		<td><c:out value="${infoSumm.normalDebitMaxAmt}" /></td>
		<td><c:out value="${infoSumm.normalDebitBal}" /></td>
		<td><c:out value="${infoSumm.normalDebitAvgAmt}" /></td>
		<td>&nbsp;</td>
	</tr>
	<tr>
		<td colspan="6">&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="6">其他负债信息</td>
	</tr>
	<tr id="myTitle">
		<td colspan="6">为个人</td>
	</tr>
	<tr id="myTitle">
		<td colspan="3">担保责任</td>
		<td colspan="3">其他相关还款责任</td>
	</tr>
	<tr id="myTitle">
		<td>账户数</td>
		<td>担保金额</td>
		<td>余额</td>
		<td>账户数</td>
		<td>还款责任金额</td>
		<td>余额</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.srdPersonalAccNum}" /></td>
		<td><c:out value="${infoSumm.srdPersonalAmt}" /></td>
		<td><c:out value="${infoSumm.srdPersonalBal}" /></td>
		<td><c:out value="${infoSumm.otherPersonalAccNum}" /></td>
		<td><c:out value="${infoSumm.otherPersonalAmt}" /></td>
		<td><c:out value="${infoSumm.otherPersonalBal}" /></td>
	</tr>
	<tr id="myTitle">
		<td colspan="6">为企业</td>
	</tr>
	<tr id="myTitle">
		<td colspan="3">担保责任</td>
		<td colspan="3">其他相关还款责任</td>
	</tr>
	<tr id="myTitle">
		<td>账户数</td>
		<td>担保金额</td>
		<td>余额</td>
		<td>账户数</td>
		<td>还款责任金额</td>
		<td>余额</td>
	</tr>
	<tr>
		<td><c:out value="${infoSumm.srdEnterpriseAccNum}" /></td>
		<td><c:out value="${infoSumm.srdEnterpriseAmt}" /></td>
		<td><c:out value="${infoSumm.srdEnterpriseBal}" /></td>
		<td><c:out value="${infoSumm.otherEnterpriseAccNum}" /></td>
		<td><c:out value="${infoSumm.otherEnterpriseAmt}" /></td>
		<td><c:out value="${infoSumm.otherEnterpriseBal}" /></td>
	</tr>
	</tbody>
</table>
</c:if>
<br/>
<c:if test="${(infoSumm.taxInfoNum!=null&&infoSumm.taxInfoNum!='')||(infoSumm.taxInfoAmt!=null&&infoSumm.taxInfoAmt!='')
            ||(infoSumm.judgInfoNum!=null&&infoSumm.judgInfoNum!='')||(infoSumm.judgInfoAmt!=null&&infoSumm.judgInfoAmt!='')
            ||(infoSumm.enforcementInfoNum!=null&&infoSumm.enforcementInfoNum!='')||(infoSumm.enforcementInfoAmt!=null&&infoSumm.enforcementInfoAmt!='')
            ||(infoSumm.penaltyInfoNum!=null&&infoSumm.penaltyInfoNum!='')||(infoSumm.penaltyInfoAmt!=null&&infoSumm.penaltyInfoAmt!='')}">
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="6">公共<br>信息<br>概要</td>
		<td colspan="3" style="text-align:center">公共信息汇总</td>
	</tr>
	<tr id="myTitle">
		<td width="31%">信息类型</td>
		<td width="31%">记录数</td>
		<td>涉及金额</td>
	</tr>
	<tr>
		<td id="myTitle">欠税信息</td>
		<td><c:out value="${infoSumm.taxInfoNum}" /></td>
		<td><c:out value="${infoSumm.taxInfoAmt}" /></td>
	</tr>
	<tr>
		<td id="myTitle">民事判决信息</td>
		<td><c:out value="${infoSumm.judgInfoNum}" /></td>
		<td><c:out value="${infoSumm.judgInfoAmt}" /></td>
	</tr>
	<tr>
		<td id="myTitle">强制执行信息</td>
		<td><c:out value="${infoSumm.enforcementInfoNum}" /></td>
		<td><c:out value="${infoSumm.enforcementInfoAmt}" /></td>
	</tr>
	<tr>
		<td id="myTitle">行政处罚信息</td>
		<td><c:out value="${infoSumm.penaltyInfoNum}" /></td>
		<td><c:out value="${infoSumm.penaltyInfoAmt}" /></td>
	</tr>
	</tbody>
</table>
</c:if>
<br/>
<c:if test="${(infoSumm.lastQueryDate!=null&&infoSumm.lastQueryDate!='')||(infoSumm.lastOrgCode!=null&&infoSumm.lastOrgCode!='')
            ||(infoSumm.lastReason!=null&&infoSumm.lastReason!='')}">
<table class="dataTable table-striped table-hover">
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="2">查询<br>记录<br>概要</td>
		<td colspan="3" style="text-align:center">上一次查询记录</td>
	</tr>
	<tr>
		<td width="31%"><c:out value="${infoSumm.lastQueryDate}" /></td>
		<td width="31%"><c:out value="${infoSumm.lastOrgCode}" /></td>
		<td><c:out value="${infoSumm.lastReason}" /></td>
	</tr>
	</tbody>
</table>
</c:if>

<!--					信贷交易信息明细					-->
<br/>
                <%if((((CreditInfo)request.getAttribute("creditInfo")).getDisposalAssets().size()+((CreditInfo)request.getAttribute("creditInfo")).getCompensatoryDebts().size())>0){%>
<table class="dataTable table-striped table-hover">
	<thead>
	<tr id="myTitle">
		<th colspan="7" style="text-align:center">被追偿信息</th>
	</tr>
	</thead>
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="<%=((CreditInfo)request.getAttribute("creditInfo")).getDisposalAssets().size()+((CreditInfo)request.getAttribute("creditInfo")).getCompensatoryDebts().size()+5%>">被追偿<br>信息</td>
		<td colspan="4">资产处置账户1</td>
	</tr>
	<tr id="myTitle">
		<td width="21%">管理机构</td>
		<td width="21%">业务种类</td>
		<td width="21%">债权金额</td>
		<td>债权转移时的划款状态</td>
	</tr>
	<c:forEach var="disposalAsset" items="${creditInfo.disposalAssets}" varStatus="vt">
		<tr>
			<td><c:out value="${disposalAsset.org}" /></td>
			<td><c:out value="${disposalAsset.busType}" /></td>
			<td><c:out value="${disposalAsset.loanAmt}" /></td>
			<td><c:out value="${disposalAsset.repaymentStatus}" /></td>
		</tr>
	</c:forEach>
	<tr>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="4">代偿债务账户2</td>
	</tr>
	<tr id="myTitle">
		<td>管理机构</td>
		<td>业务种类</td>
		<td>债权金额</td>
		<td>债权转移时的划款状态</td>
	</tr>
	<c:forEach var="compensatoryDebt" items="${creditInfo.compensatoryDebts}" varStatus="vt">
		<tr>
			<td><c:out value="${compensatoryDebt.org}" /></td>
			<td><c:out value="${compensatoryDebt.busType}" /></td>
			<td><c:out value="${compensatoryDebt.loanAmt}" /></td>
			<td><c:out value="${compensatoryDebt.repaymentStatus}" /></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
                <%}%>
<br/>
                <%if((((CreditInfo)request.getAttribute("creditInfo")).getPerLoansRepays().size()+((CreditInfo)request.getAttribute("creditInfo")).getCorLoansRepays().size())>0){%>
<table class="dataTable table-striped table-hover">
	<tr id="myTitle">
		<td width="5%" rowspan="<%=((CreditInfo)request.getAttribute("creditInfo")).getPerLoansRepays().size()*7+((CreditInfo)request.getAttribute("creditInfo")).getCorLoansRepays().size()*7+3%>">相关<br>还款<br>责任<br>信息</td>
		<td colspan="5">有相关还款责任的个人贷款</td>
	</tr>
	<c:forEach var="perLoansRepay" items="${creditInfo.perLoansRepays}" varStatus="vt">
		<tr id="myTitle">
			<td colspan="5">账户<c:out value="${vt.index+1}" /></td>
		</tr>
		<tr id="myTitle">
			<td width="19%">管理机构</td>
			<td width="19%">业务种类</td>
			<td width="19%">开立日期</td>
			<td width="19%">到期日期</td>
			<td>责任人类型</td>
		</tr>
		<tr>
			<td><c:out value="${perLoansRepay.org}" /></td>
			<td><c:out value="${perLoansRepay.busType}" /></td>
			<td><c:out value="${perLoansRepay.issuanceDate}" /></td>
			<td><c:out value="${perLoansRepay.dueDate}" /></td>
			<td><c:out value="${perLoansRepay.dutyType}" /></td>
		</tr>
		<tr id="myTitle">
			<td>还款责任金额</td>
			<td>币种</td>
			<td>保证合同编号</td>
			<td>&nbsp;</td>
			<td>&nbsp;</td>
		</tr>
		<tr>
			<td><c:out value="${perLoansRepay.dutyAmt}" /></td>
			<td><c:out value="${perLoansRepay.currency}" /></td>
			<td><c:out value="${perLoansRepay.guarContractCode}" /></td>
			<td>&nbsp;</td>
			<td>&nbsp;</td>
		</tr>
		<tr id="myTitle">
			<td>截至</td>
			<td>余额</td>
			<td>五级分类</td>
			<td>还款状态</td>
			<td>&nbsp;</td>
		</tr>
		<tr>
			<td><c:out value="${perLoansRepay.updateDate}" /></td>
			<td><c:out value="${perLoansRepay.balance}" /></td>
			<td><c:out value="${perLoansRepay.fiveClass}" /></td>
			<td><c:out value="${perLoansRepay.repaymentStatus}" /></td>
			<td>&nbsp;</td>
		</tr>
	</c:forEach>
	<tr>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
		<td>&nbsp;</td>
	</tr>
	<tr id="myTitle">
		<td colspan="5">有相关还款责任的企业借款</td>
	</tr>
	<c:forEach var="corLoansRepay" items="${creditInfo.corLoansRepays}" varStatus="vt">
		<tr id="myTitle">
			<td colspan="5">账户<c:out value="${vt.index+1}" /></td>
		</tr>
		<tr id="myTitle">
			<td>管理机构</td>
			<td>业务种类</td>
			<td>开立日期</td>
			<td>到期日期</td>
			<td>责任人类型</td>
		</tr>
		<tr>
			<td><c:out value="${corLoansRepay.org}" /></td>
			<td><c:out value="${corLoansRepay.busType}" /></td>
			<td><c:out value="${corLoansRepay.issuanceDate}" /></td>
			<td><c:out value="${corLoansRepay.dueDate}" /></td>
			<td><c:out value="${corLoansRepay.dutyType}" /></td>
		</tr>
		<tr id="myTitle">
			<td>还款责任金额</td>
			<td>币种</td>
			<td>保证合同编号</td>
			<td>&nbsp;</td>
			<td>&nbsp;</td>
		</tr>
		<tr>
			<td><c:out value="${corLoansRepay.dutyAmt}" /></td>
			<td><c:out value="${corLoansRepay.currency}" /></td>
			<td><c:out value="${corLoansRepay.guarContractCode}" /></td>
			<td>&nbsp;</td>
			<td>&nbsp;</td>
		</tr>
		<tr id="myTitle">
			<td>截至</td>
			<td>余额</td>
			<td>五级分类</td>
			<td>还款状态</td>
			<td>&nbsp;</td>
		</tr>
		<tr>
			<td><c:out value="${corLoansRepay.updateDate}" /></td>
			<td><c:out value="${corLoansRepay.balance}" /></td>
			<td><c:out value="${corLoansRepay.fiveClass}" /></td>
			<td><c:out value="${corLoansRepay.dueMonthNum}" /></td>
			<td>&nbsp;</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
                <%}%>

<!--					公共信息明细					-->
<br/>
<table class="dataTable table-striped table-hover">
	<thead>
	<tr id="myTitle">
		<th colspan="4" style="text-align:center">公共信息明细</th>
	</tr>
	</thead>
	<tbody>
	<tr id="myTitle">
		<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getTaxOwingRecList().size()+1%>">欠税<br>记录</td>
		<td width="31%">主管税务机关</td>
		<td width="31%">欠税总额</td>
		<td>欠税统计日期</td>
	</tr>
	<c:forEach var="taxOwingRec" items="${publicInfo.taxOwingRecList}" varStatus="vt">
		<tr>
			<td><c:out value="${taxOwingRec.taxAuthority}" /></td>
			<td><c:out value="${taxOwingRec.taxAmt}" /></td>
			<td><c:out value="${taxOwingRec.taxDate}" /></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<c:if test="${publicInfo.judgmentRecList!=null}">
	<br/>
	<table class="dataTable table-striped table-hover">
		<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getJudgmentRecList().size()*5%>">民事<br>判决<br>记录</td>
			<td colspan="4">案件1</td>
		</tr>
		<c:forEach var="judgmentRec" items="${publicInfo.judgmentRecList}" varStatus="vt">
			<c:if test="${vt.index!=0}">
				<tr id="myTitle">
					<td colspan="4">案件<c:out value="${vt.index+1}" /></td>
				</tr>
			</c:if>
			<tr id="myTitle">
				<td width="21%">立案法院</td>
				<td width="21%">案由</td>
				<td width="21%">立案日期</td>
				<td>结案方式</td>
			</tr>
			<tr>
				<td><c:out value="${judgmentRec.initiateCourt}" /></td>
				<td><c:out value="${judgmentRec.cause}" /></td>
				<td><c:out value="${judgmentRec.initiateDate}" /></td>
				<td><c:out value="${judgmentRec.settlementType}" /></td>
			</tr>
			<tr id="myTitle">
				<td>判决/ 调解结果</td>
				<td>判决/ 调解生效日期</td>
				<td>诉讼标的</td>
				<td>诉讼标的金额</td>
			</tr>
			<tr>
				<td><c:out value="${judgmentRec.mediationResult}" /></td>
				<td><c:out value="${judgmentRec.effectiveDate}" /></td>
				<td><c:out value="${judgmentRec.actionObject}" /></td>
				<td><c:out value="${judgmentRec.objectAmt}" /></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<c:if test="${publicInfo.enforcementRecList!=null}">
	<br/>
	<table class="dataTable table-striped table-hover">
		<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getEnforcementRecList().size()*5%>">强制<br>执行<br>记录</td>
			<td colspan="5">案件1</td>
		</tr>
		<c:forEach var="enforcementRec" items="${publicInfo.enforcementRecList}" varStatus="vt">
			<c:if test="${vt.index!=0}">
				<tr id="myTitle">
					<td colspan="5">案件<c:out value="${vt.index+1}" /></td>
				</tr>
			</c:if>
			<tr id="myTitle">
				<td width="19%">执行法院</td>
				<td width="19%">执行案由</td>
				<td width="19%">立案日期</td>
				<td width="19%">结案日期</td>
				<td>案件状态</td>
			</tr>
			<tr>
				<td><c:out value="${enforcementRec.executionCourt}" /></td>
				<td><c:out value="${enforcementRec.executionCause}" /></td>
				<td><c:out value="${enforcementRec.initiateDate}" /></td>
				<td><c:out value="${enforcementRec.settlementDate}" /></td>
				<td><c:out value="${enforcementRec.caseStatus}" /></td>
			</tr>
			<tr id="myTitle">
				<td>申请执行标的</td>
				<td>申请执行标的价值</td>
				<td>已执行标的</td>
				<td>已执行标的金额</td>
				<td>结案方式</td>
			</tr>
			<tr>
				<td><c:out value="${enforcementRec.applyExecution}" /></td>
				<td><c:out value="${enforcementRec.executionWorth}" /></td>
				<td><c:out value="${enforcementRec.executionSubject}" /></td>
				<td><c:out value="${enforcementRec.executionSubjectAmt}" /></td>
				<td><c:out value="${enforcementRec.settlementType}" /></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<c:if test="${publicInfo.penaltyRecList!=null}">
	<br/>
	<table class="dataTable table-striped table-hover">
		<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getPenaltyRecList().size()+1%>">行政<br>处罚<br>记录</td>
			<td width="15%">处罚机构</td>
			<td width="15%">处罚内容</td>
			<td width="15%">处罚金额</td>
			<td width="15%">生效日期</td>
			<td width="15%">截止日期</td>
			<td>行政复议结果</td>
		</tr>
		<c:forEach var="penaltyRec" items="${publicInfo.penaltyRecList}" varStatus="vt">
			<tr>
				<td><c:out value="${penaltyRec.org}" /></td>
				<td><c:out value="${penaltyRec.penaltyContent}" /></td>
				<td><c:out value="${penaltyRec.penaltyAmt}" /></td>
				<td><c:out value="${penaltyRec.effectiveDate}" /></td>
				<td><c:out value="${penaltyRec.expirationDate}" /></td>
				<td><c:out value="${penaltyRec.reconsiderationResult}" /></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<c:if test="${publicInfo.providentFundRecList!=null}">
	<br/>
	<table class="dataTable table-striped table-hover">
		<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getProvidentFundRecList().size()*5%>">住房<br>公积金<br>参缴<br>记录</td>
			<td colspan="6">记录1</td>
		</tr>
		<c:forEach var="providentFundRec" items="${publicInfo.providentFundRecList}" varStatus="vt">
			<c:if test="${vt.index!=0}">
				<tr id="myTitle">
					<td colspan="6">案件<c:out value="${vt.index+1}" /></td>
				</tr>
			</c:if>
			<tr id="myTitle">
				<td width="15%">缴费单位</td>
				<td width="15%">参缴地</td>
				<td width="15%">参缴日期</td>
				<td width="15%">初缴月份</td>
				<td width="15%">缴至月份</td>
				<td>缴费状态</td>
			</tr>
			<tr>
				<td><c:out value="${providentFundRec.paymentCompany}" /></td>
				<td><c:out value="${providentFundRec.paymentPlace}" /></td>
				<td><c:out value="${providentFundRec.paymentDate}" /></td>
				<td><c:out value="${providentFundRec.beginPayMonth}" /></td>
				<td><c:out value="${providentFundRec.payToMonth}" /></td>
				<td><c:out value="${providentFundRec.paymentStatus}" /></td>
			</tr>
			<tr id="myTitle">
				<td>月缴存额</td>
				<td>个人缴存比例(%)</td>
				<td>单位缴存比例(%)</td>
				<td>信息更新日期</td>
				<td>&nbsp;</td>
				<td>&nbsp;</td>
			</tr>
			<tr>
				<td><c:out value="${providentFundRec.paymentAmt}" /></td>
				<td><c:out value="${providentFundRec.personPercent}" /></td>
				<td><c:out value="${providentFundRec.companyPercent}" /></td>
				<td><c:out value="${providentFundRec.updateDate}" /></td>
				<td>&nbsp;</td>
				<td>&nbsp;</td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<c:if test="${publicInfo.securityRecList!=null}">
	<br/>
	<table class="dataTable table-striped table-hover">
		<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getSecurityRecList().size()+1%>">低保<br>救助<br>记录</td>
			<td width="14%">人员类型</td>
			<td width="13%">所在地</td>
			<td width="14%">工作单位</td>
			<td width="13%">家庭月收入</td>
			<td width="14%">申请日期</td>
			<td width="13%">批准日期</td>
			<td>信息更新日期</td>
		</tr>
		<c:forEach var="securityRec" items="${publicInfo.securityRecList}" varStatus="vt">
			<tr>
				<td><c:out value="${securityRec.personType}" /></td>
				<td><c:out value="${securityRec.location}" /></td>
				<td><c:out value="${securityRec.workCompany}" /></td>
				<td><c:out value="${securityRec.familyIncome}" /></td>
				<td><c:out value="${securityRec.applyDate}" /></td>
				<td><c:out value="${securityRec.approvalDate}" /></td>
				<td><c:out value="${securityRec.updateDate}" /></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<c:if test="${publicInfo.professionalRecList!=null}">
	<br/>
	<table class="dataTable table-striped table-hover">
		<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getProfessionalRecList().size()+1%>">职业<br>资格<br>记录</td>
			<td width="14%">职业资格名称</td>
			<td width="13%">等级</td>
			<td width="14%">获得日期</td>
			<td width="13%">到期日期</td>
			<td width="14%">吊销日期</td>
			<td width="13%">颁发机构</td>
			<td>机构所在地</td>
		</tr>
		<c:forEach var="professionalRec" items="${publicInfo.professionalRecList}" varStatus="vt">
			<tr>
				<td><c:out value="${professionalRec.qualifyName}" /></td>
				<td><c:out value="${professionalRec.grade}" /></td>
				<td><c:out value="${professionalRec.getDate}" /></td>
				<td><c:out value="${professionalRec.dueDate}" /></td>
				<td><c:out value="${professionalRec.revocationDate}" /></td>
				<td><c:out value="${professionalRec.authority}" /></td>
				<td><c:out value="${professionalRec.institutionLocated}" /></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<c:if test="${publicInfo.rewardRecList!=null}">
	<br/>
	<table class="dataTable table-striped table-hover">
		<tbody>
		<tr id="myTitle">
			<td width="5%" rowspan="<%=((PublicInfo)request.getAttribute("publicInfo")).getRewardRecList().size()+1%>">行政<br>奖励<br>记录</td>
			<td width="25%">奖励机构</td>
			<td>奖励内容</td>
			<td width="20%">生效日期</td>
			<td width="20%">截止日期</td>
		</tr>
		<c:forEach var="rewardRec" items="${publicInfo.rewardRecList}" varStatus="vt">
			<tr>
				<td><c:out value="${rewardRec.awardOrg}" /></td>
				<td><c:out value="${rewardRec.awardContent}" /></td>
				<td><c:out value="${rewardRec.effectiveDate}" /></td>
				<td><c:out value="${rewardRec.expirationDate}" /></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>