<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
		<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
	<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>

<script language="JavaScript">
var TABLE_NAME = "";

function SetCwinHeight(iframeid){
	try{
		var iframe = document.getElementById(iframeid);
		var bHeight = iframe.contentWindow.document.body.clientHeight;
		var dHeight = iframe.contentWindow.document.documentElement.scrollHeight;
		var height = 0;
		if(iframeid != "cdmsFrm"){
			height = Math.min(bHeight,dHeight);
		}else{
			height = Math.max(bHeight,dHeight);
		}
		iframe.height = height;
	}catch(e){
	}
}
function changeFrameHeight(iframeid){
    var ifm= document.getElementById(iframeid); 
    ifm.height=document.documentElement.clientHeight;
}
window.onresize=function(){  
	changeFrameHeight('repossWin');  
} 
function reloadInfo(contract){
	var url = "<%=basePath%>base/repossession/SMECCarTaskHandle.jsp?objectName=SMEReposs&objectEvent=TaskHandle&&caseId=<c:out value="${caseId}"/>&contractNo="+contract.CONTRACT_NO;
	var repossWin=document.getElementById("repossWin");
	repossWin.src=url;
}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  <div class="page-content">
		<!-- BEGIN CONTRACT list info-->
		<div style="width:100%">
			<IFRAME id="ContractListWin" name="ContractListWin" FRAMEBORDER=0
				SCROLLING=AUTO width=100% height="100%" onload="Javascript:SetCwinHeight('ContractListWin')"
				SRC='<%=basePath%>base/contractquery/SMEContractList.jsp?objectName=SMEContractQuery&objectEvent=QueryContractList&caseId=<c:out value="${caseId}"/>&query_obj=repossStatus'>
			</IFRAME>
		</div>
		<!-- END CONTRACT list info-->
		<!-- BEGIN SMECCarTaskHandle.jsp info-->
		<div style="width:100%">
			<IFRAME id="repossWin" name="repossWin" FRAMEBORDER=0
				SCROLLING=AUTO width=100% height="100%" onload="Javascript:changeFrameHeight('repossWin')"
				SRC='<%=basePath%>base/repossession/SMECCarTaskHandle.jsp?objectName=SMEReposs&objectEvent=TaskHandle&caseId=<c:out value="${caseId}"/>&contractNo=<c:out value="${contractNo}"/>'>
			</IFRAME>
		</div>
		<!-- END SMECCarTaskHandle.jsp info-->
</div>
<div style="height:30%"></div>
</body>
<!-- END BODY -->
</html>