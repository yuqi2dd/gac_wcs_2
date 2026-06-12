<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@page contentType="text/html;charset=GBK" %>


<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  
  <div class="page-content">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-row">


<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
//<fmt:message key="OD30Count"/>
 var TABLE_NAME = "<fmt:message key="CMSHisnfo"/>";

 
</script>


<div style="height:350px float:left;width:100%">
<IFRAME id="CollectionFollowInfoWin" name="CollectionFollowInfoWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100% height="340px"
	SRC='<%=basePath%>base/cmshistory/collectionFollowInfo.jsp?objectName=CollectionFollowInfoQuery&objectEvent=ViewCollectionFollowInfo&contractId=<c:out value="${contractId}"/>'
	>
</IFRAME>
</div>
<div style="height:20px float:left;width:100%"></div>

<div style="height:350px float:left;width:100%">
<IFRAME id="transDetailInfoWin" name="transDetailInfoWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100% height="340px"
	SRC='<%=basePath%>base/cmshistory/transDetailInfo.jsp?objectName=TransDetailInfoQuery&objectEvent=ViewTransDetailInfo&contractId=<c:out value="${contractId}"/>'
	>
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="respossInfoWin" name="respossInfoWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100% height="340px"
	SRC='<%=basePath%>base/cmshistory/respossInfo.jsp?objectName=RespossInfoQuery&objectEvent=ViewRespossInfo&contractId=<c:out value="${contractId}"/>'
	>
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="respossAgentInfoWin" name="respossAgentInfoWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100% height="340px"
	SRC='<%=basePath%>base/cmshistory/respossAgentInfo.jsp?objectName=RespossAgentInfoQuery&objectEvent=ViewRespossAgentInfo&contractId=<c:out value="${contractId}"/>'
	>
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="feildHisInfoWin" name="feildHisInfoWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100% height="340px"
	SRC='<%=basePath%>base/cmshistory/feildHisInfo.jsp?objectName=FeildHisInfoDetailQuery&objectEvent=ViewFeildHisInfo&contractId=<c:out value="${contractId}"/>'
	>
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="litHearWin" name="litHearWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100% height="340px"
	SRC='<%=basePath%>base/cmshistory/lithearhis.jsp?objectName=CMSHisQuery&objectEvent=ViewCMSLitHis&contractId=<c:out value="${contractId}"/>'
></IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="litHearDetailWin" name="litHearDetailWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC='<%=basePath%>base/cmshistory/lithearDetailhis.jsp?objectName=CMSLitDetailHisQuery&objectEvent=ViewCMSDetailLitHis&contractId=<c:out value="${contractId}"/>'
></IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="agentReceivableWin" name="agentReceivableWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC='<%=basePath%>base/cmshistory/agentReceivable.jsp?objectName=CMSAgentReceivableQuery&objectEvent=ViewAgentReceivable&contractNo=<c:out value="${contractNo}"/>'
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="agentRespossessWin" name="agentRespossessWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC='<%=basePath%>base/cmshistory/agentResposs.jsp?objectName=CMSAgentRespossessQuery&objectEvent=ViewAgentResposs&contractNo=<c:out value="${contractNo}"/>'
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="disposalVehicleTypeWin" name="disposalVehicleTypeWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC='<%=basePath%>base/cmshistory/disposalVehicleType.jsp?objectName=DisposalVehicleTypeDataQuery&objectEvent=ViewDisposalVehicleType&contractNo=<c:out value="${contractNo}"/>'
</IFRAME>
</div>


<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="disposalVehicleDetailWin" name="disposalVehicleDetailWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC='<%=basePath%>base/cmshistory/disposalVehicleDetail.jsp?objectName=DisposalVehicleDetailQuery&objectEvent=ViewDisposalVehicleDetail&contractNo=<c:out value="${contractNo}"/>'
</IFRAME>
</div>


<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="litHisRecordDetailWin" name="litHisRecordDetailWin" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC='<%=basePath%>base/cmshistory/litHisRecordDetail.jsp?objectName=LitHisRecordDetailQuery&objectEvent=ViewLitHisRecordDetail&contractNo=<c:out value="${contractNo}"/>'
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="blank" name="blank" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC=''
</IFRAME>
</div>

<div style="height:20px float:left;width:100%"></div>
<div style="height:350px float:left;width:100%">
<IFRAME id="listCMSMemo" name="listCMSMemo" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC='<%=basePath%>base/cmshistory/listCMSMemo.jsp?objectName=CMSHisQuery&objectEvent=ViewLitCMSMemo&contractId=<c:out value="${contractId}"/>'
</IFRAME>
</div>
<div style="height:350px float:left;width:100%">
<IFRAME id="blank" name="blank" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC=''
</IFRAME>
</div>
<div style="height:350px float:left;width:100%">
<IFRAME id="blank" name="blank" FRAMEBORDER=0 
	SCROLLING=AUTO width=100%  height="340px"
	SRC=''
</IFRAME>
</div>


</div>
</div>
</div>
</body>
</html>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>