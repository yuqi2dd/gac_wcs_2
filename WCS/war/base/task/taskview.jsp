<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<%@page import="java.text.SimpleDateFormat"%>
<%@page import="java.util.Date"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">

<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link href="<%=basePath%>ui/css/task.css" rel="stylesheet" type="text/css"/>
	<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
	<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
	<script src="<%=basePath%>ui/scripts/taskview.js" type="text/javascript"></script>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
	<script>
	jQuery(function(){
	$("#categoryList").hover(function(){
		$(this).addClass("selected");
		$(this).children("a:eq(0)").addClass("h2-tit");
		$(this).children("ul").show();
	},function(){
		$(this).removeClass("selected");
		$(this).children(".tit").removeClass("h2-tit");
		$(this).children("ul").hide();
	})

})

function goPage(taskId,otherParams)
{
	var url = "taskview.jsp?objectName=TaskManager&objectEvent=QueryTask";
    window.location = url;
}

var frameHtml = "<div id='dialog_frame'><iframe style='border:0px;width:100%;height:98%;' frameBorder='0' scrolling='auto' hideFocus='' name='framDialog' id='framDialog' src=''></iframe>"
	+"</div><div class='dialog_bar'>"
	+"<input type='button' class='btn btnSmall colors' onclick='ok(this);' value='<fmt:message key="OK" />'/>"
	+"<input type='button' class='btn btnSmall colors' onclick='closeDialog();' value='<fmt:message key="Cancel" />'/>"
	+"</div>";
var dialogOpener;
var dialogParentOpener;
function showDialog(opener,width,height,title,url){
	dialogOpener = opener;
	document.getElementById("win_dialog").style.display = "";
	
	var top=(screen.height-height)/2-50;  
	var left=(screen.width-width)/2;
	$('#win_dialog').window({  
	    width:width,  
	    height:height,  
	    modal:true,
	    minimizable:false,
	    title:title,
	    resizable:false,
	    top:top,
	    left:left
	});
	
	$('#win_dialog').html(frameHtml);
	$('#dialog_frame').css("height","94%");
		if(url.indexOf("<%=basePath%>")>=0){
  	document.getElementById("framDialog").src= url;
	}
	else
	{
   	document.getElementById("framDialog").src= "<%=basePath%>" + url;	
	}
	$('#win_dialog').window('open');
}
function closeDialog(){
	/*rDrag.close("div_dialog");*/
	$('#win_dialog').window('close');
}
function closeDialogRefresh(page){
	$('#win_dialog').window('close');
	top.framMain.location.href=page;
}
function ok(obj){
	var popWin=document.getElementById("framDialog");
	if(typeof popWin.contentWindow.getReturnData!='undefined'){
		var data = popWin.contentWindow.getReturnData();
		if(data != false){
			obj.disabled = true;
		}
		if(data != null && typeof dialogOpener.handleReturnData != 'undefined')
			dialogOpener.handleReturnData(data);
	}
	
}
function handleReturn(rtv){
	dialogOpener.handleReturnData(rtv);
}

function handleParentReturn(rtv){
	if(typeof dialogParentOpener != 'undefined')
	dialogParentOpener.handleReturnData(rtv);
	else
	dialogOpener.handleReturnData(rtv);
}

function trim(str){   
    return str.replace(/^(\s|\u00A0)+/,'').replace(/(\s|\u00A0)+$/,'');   
}
	</script>
	
	<script>
var path = "<%=basePath%>";
var params = "&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&contractNo=<c:out value="${contractNo}" />&fromPage=taskview&yy="+Math.random();
var intIndex=0, btnList = new Array();
<c:forEach var="ope" items="${operateList}">
btnList[intIndex++] =  new Array("<fmt:message key='${ope.operateCode}'/>","<c:out value="${ope.buttonIcon}"/>","invokeBar('<c:out value="${ope.operateCode}"/>','<fmt:message key='${ope.operateCode}'/>','<c:out value="${ope.operateScript}"/>')");
</c:forEach>
<%--
btnList[intIndex++] =  new Array("备注","button0.png","openWin('0001','备注','"+params+"')");
--%>
//tabs
var intTabIndex =0, tabList=new Array();
var preActivityTab ="";

<c:forEach var="tabPage" items="${tabPageList}">
tabList[intTabIndex++] =  new Array("<c:out value="${tabPage.tabPageName}"/>",
							"<c:out value="${tabPage.tabPageNameEn}"/>","0",
							"<%=basePath%>"+"<c:url value="${tabPage.tabPageUrl}"/>"+params);
</c:forEach>
//title, id, default height,href
<%-- <c:if test="${taskCategory.caseTypeId=='LITIG_COLL'&&taskCategory.taskCategoryId!='PRE_LITIGA'&&taskCategory.taskCategoryId!='LIT_CLOSED'&&isCaseView!='Y'}">
tabList[intTabIndex++] = new Array("<fmt:message key='tab_litigaInfo'/>","litigaInfo","0","<%=basePath%>collection/lawsuit/lawcase.jsp?objectName=LitigaDetail&objectEvent=ViewCase"+params);
</c:if>
tabList[intTabIndex++] = new Array("<fmt:message key='tab_collectionInfo'/>","case","500","<%=basePath%>base/caseinfo/ViewCollectionInfo.jsp?objectName=Case&objectEvent=ViewCaseInfo"+params);
//tabList[intTabIndex++] = new Array("<fmt:message key='tab_contractInfo'/>","cust","0","<%=basePath%>base/caseinfo/contractInfo.jsp?objectName=ContractDetail&objectEvent=ViewDetail"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_collectionHistory'/>","WCS","0","<%=basePath%>base/caseinfo/viewcollectHS.jsp?objectName=Case&objectEvent=ViewCollectHS"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_feeWaiveoff'/>","waiveoff","0","<%=basePath%>base/waiveOff/feeList.jsp?objectName=FeeWaiveoff&objectEvent=WaiveOffList"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_WriteOffRepmentInfo'/>","writeoff","0","<%=basePath%>base/writeoff/viewWriteoffInfoWithRepay.jsp?objectName=Case&objectEvent=ViewWriteoffinfo"+params);
<c:if test="${taskCategory.caseTypeId!='LITIG_COLL'||taskCategory.taskCategoryId=='PRE_LITIGA'||taskCategory.taskCategoryId=='LIT_CLOSED'||isCaseView=='Y'}">
tabList[intTabIndex++] = new Array("<fmt:message key='tab_litigaInfo'/>","litigaInfo","0","<%=basePath%>collection/lawsuit/viewcase.jsp?objectName=LitigaDetail&objectEvent=ViewCase"+params);
</c:if>
tabList[intTabIndex++] = new Array("<fmt:message key='tab_outsourcingInfo'/>","outsourcingInfo","0","<%=basePath%>collection/outsorc/outsourcingInfo.jsp?objectName=OutsourcingInfo&objectEvent=ViewInfo"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_approveInquery'/>","approveInquery","0","<%=basePath%>collection/approveInquery/viewApproveInfo.jsp?objectName=ApproveInfoWebAction&objectEvent=ViewApproveInfo"+params);
//tabList[intTabIndex++] = new Array("<fmt:message key='tab_customerInfo'/>","customer","0","<%=basePath%>collection/customer/viewcustomer.jsp?objectName=CustomerView&objectEvent=Query"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_repaymentPlan'/>","repaymentPlan","0","<%=basePath%>base/caseinfo/repaymentplan.jsp?objectName=RepaymentPlan&objectEvent=ViewPlan"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_Ddpayment'/>","DDpayment","0","<%=basePath%>base/caseinfo/viewDDpayment.jsp?objectName=Case&objectEvent=ViewDDpayment"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_CMSHistory'/>","CMSHistory","0","<%=basePath%>base/cmshistory/cmshistory.jsp?objectName=CMSHisQuery&objectEvent=ViewCMSHis"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='tab_CaseFlag'/>","CaseFlag","0","<%=basePath%>base/caseinfo/viewCaseFlag.jsp?objectName=FlagMaintain&objectEvent=ViewFlag"+params);

//上线后再打开该功能
tabList[intTabIndex++] = new Array("<fmt:message key='cfvInfo'/>","cfvInfo","0","<%=basePath%>collection/field/CFVInfo.jsp?objectName=cfvInfo&objectEvent=ViewCfvInfo"+params);
//车辆处置信息tab页，只有是车辆处置队列的任务才能看到该tab页
<c:if test="${taskCategory.taskCategoryId!='OUTSOC_ONE'&&taskCategory.taskCategoryId!='OUTSOC_TWO'&&taskCategory.taskCategoryId!='OUTSOC_THR'&&taskCategory.taskCategoryId!='OUTSOC_FOR'&&taskCategory.taskCategoryId!='OUTSOC_FIV'&&taskCategory.taskCategoryId!='OUT_LAWYER'&&taskCategory.taskCategoryId!='OUTSOC_SPE'}">
tabList[intTabIndex++] = new Array("<fmt:message key='RepossHandleInfo'/>","RepossHandleInfo","0","<%=basePath%>base/repossession/CCarTaskHandle.jsp?objectName=Reposs&objectEvent=TaskHandle"+params);
</c:if>
//车辆信息TAB页AddByChailinglu20150428
//tabList[intTabIndex++] = new Array("<fmt:message key='taskTabName.carInfo'/>","taskTabName.carInfo","0","<%=basePath%>base/repossession/CCarTaskHandle.jsp?objectName=Reposs&objectEvent=TaskHandle"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='taskTabName.carInfo'/>","taskTabName.carInfo","0","<%=basePath%>base/carInfo/CarInfoTaskHandle.jsp?objectName=CarInfo&objectEvent=ViewCarInfoList&contractNo=<c:out value="${contractNo}" />"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='infoRepair'/>","infoRepair","0","<%=basePath%>base/infoRepair/infoRepairProcess.jsp?objectName=InfoRepairPro&objectEvent=Query&contractNo=<c:out value="${contractNo}" />"+params);
 --%>

// Portfolio review
var tmpPortfolioType= '<c:out value="${portfolioType}" />';
var portfolioType = 0;
if(tmpPortfolioType!=""){
  portfolioType = parseInt(tmpPortfolioType, 10);
}
if(portfolioType!=0){
	var portfolioUrl = "<%=basePath%>base/portfolioReview/cfvPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
	if(portfolioType==2){
	  portfolioUrl = "<%=basePath%>base/portfolioReview/outsrcPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
	}
	else if(portfolioType==3){
	  portfolioUrl = "<%=basePath%>base/portfolioReview/litigPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
	}
	portfolioUrl = portfolioUrl + "&caseId=" + '<c:out value="${caseId}" />' + "&contractNo=" + '<c:out value="${contractNo}" />' +"&taskId=" 
	+ '<c:out value="${taskId}" />' + "&portfolioType="+portfolioType;
	
	tabList[intTabIndex++] = new Array("Portfolio review","portfolioReview","0", portfolioUrl);	    
}

function invokeBar(code,name,script){
	if(script != ""){
		eval(script);
	}else{
		openWin(code,name,params);
	}
}
function initTabs(){
	var ul = document.getElementById("tabsul");
	var li = "";
	for(var i=0;i<tabList.length;i++){
		li+="<li id=\"li" +tabList[i][1] + "\" onclick=\"tabClick(this,"+i+")\"><a href=\"#\">"+tabList[i][0]+"</a></li>"; 
	}
	ul.innerHTML = li;
}

function initBar(){
	var ul = document.getElementById("barul");
	var li = "";
	for(var i=0;i<btnList.length;i++){
		li+="<li style=\"background:url(<%=basePath%>ui/css/images/buttonIcon/"+btnList[i][1]+");background-repeat:no-repeat; background-position:0px 6px;\"><a href=\"javascript:void(0);\" onclick=\""+btnList[i][2]+
			";\">"+btnList[i][0]+"</a></li>"; 
	}
	ul.innerHTML = li;
}

function initTabContainer(){
	var container = document.getElementById("tabContainer");
	var ifm = "";
	for(var i=0;i<tabList.length;i++){
		//ifm+="<iframe style=\"display:none;\" width=\"100%\" id=\"frm"+tabList[i][1]+"\" height=\""+tabList[i][2]
		//	+"\" scrolling=\"yes\" onload=\"if(this.src=='')return;else this.height=frm"+tabList[i][1]+".document.body.scrollHeight;\"  frameborder=\"0\" src=\"\"></iframe>";
		ifm+="<iframe style=\"display:none;\" width=\"100%\" id=\"frm"+tabList[i][1]+"\" height=\""+tabList[i][2]
			+"\" scrolling=\"auto\" onload=\"if(this.src=='about:blank')return;else this.height=getHeight()\"  frameborder=\"0\" src=\"about:blank\"></iframe>"; 
	}
	container.innerHTML = ifm;
}
function tabClick(obj,index){
	var ul = document.getElementById("tabsul");
	var clickTab = tabList[index];
	document.getElementById("li"+preActivityTab).className="";
	
	obj.className="active";
	document.getElementById("frm"+preActivityTab).style.display="none";
	var currIframe = document.getElementById("frm"+clickTab[1]);
	currIframe.style.display="";
	//if(currIframe.src=="about:blank")
		currIframe.src=clickTab[3]+"&".concat(Math.random());
	
	preActivityTab = clickTab[1];
	
	return true; 
}

function init(){
	initBar();
	initTabs();
	initTabContainer();
	
	preActivityTab = tabList[0][1];
	document.getElementById("li"+preActivityTab).click();
}
function clearView(){
	window.parent.frmCustCaseList.location.href =window.parent.frmCustCaseList.location.href;
	document.location.href="about:blank";
}

function getHeight(obj){
return document.documentElement.scrollTop + document.documentElement.clientHeight-60;//-this.offsetHeight;
}
function closeThisManualTask(){
	if(window.confirm("<fmt:message key="confirmCloseMsg"/>")){
		form1.action = form1.action + "?objectName=TaskManager&objectEvent=CloseManualTask";
		form1.submit();
	}
	
}
function switchBarStatus(){
	if($("#gg").hasClass("ggBig")){
		$("#gg").removeClass("ggBig");
		$("#gg").addClass("ggSmall");
	}else{
		$("#gg").removeClass("ggSmall");
		$("#gg").addClass("ggBig");
	}
	
}

function handleReturnData(rtv){
	if(rtv=="Refresh"){
		window.location.href = window.location.href;
	}
}

//关闭外包关闭队列的一个任务
function closeClosingTask(){
	var taskId = $("#taskId").val();
	if(confirm("该任务将被关闭，确认继续？")){
	  window.location.href = "<%=basePath%>base/task/tasklist.jsp?objectName=TaskManager&objectEvent=CloseClosingTask&taskId="+taskId;
	}
}

	</script>
<script>
	    var _reSetIframe = function(){
	    	var iframe = document.getElementById("frm"+preActivityTab);
	    	if(iframe.style.display=="none")
	    		return;
	        try {
				var curHeight = $(window).height();

				$("#frm"+preActivityTab).height(curHeight - 60);

	        }
	        catch(ex) {
	        	//alert(ex);
	            iframe.height = 1000;
	        }
	        
	    }
	    
	    window.setInterval("_reSetIframe()", 400);

</script>

</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<%
 	String TABLE_COLOR= "mix"; //green red blue yellow purple

 %>
 
<body style="overflow: hidden;">
<c:set var="callcenter" value="${sessionScope.userAgentId}" />
<!-- dialog code -->
<div id="win_dialog" style="display:none;">
</div>
<div class="page-content" style="padding:0px;">
  <!-- BEGIN portlet -->
  <div class="portlet">
  	<!-- BEGIN Category Title-->
	<div class="portlet-row">
         <div class="CategoryTree">
         	<ul>
				<li id="categoryList">
					<a href="#" class="tit"><c:out value="${taskCategory.taskCategoryNameCn}"/></a>
					<ul>
				<c:forEach var="cat" items="${categoryCount}" varStatus="vt">
						<li><a href="tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList&taskCategoryId=<c:out value="${cat['task_category_id']}" />&type=<c:out value="${cat['type']}" />"><c:out value="${cat['task_category_name_cn']}" /></a><i>(<span title="total"><c:out value="${cat['taskcount']}" /></span>:<span style="color:red" title="new task"><c:out value="${cat['newtask']}" /></span>/<span style="color:green" title="handled"><c:out value="${cat['handled']}" /></span>)</i><i><c:out value="${cat['type']}" /></i></li>
				</c:forEach>
					</ul>
				</li>
				
			</ul>
         </div>
    </div>
    <!-- END Category Title-->
   </div>
</div>

<!-- Tabs -->
<div id="tabsHeader" style="border-bottom:solid 1px #006699"> 
<ul id="tabsul"></ul>
</div>
<!-- Tab Container -->
<div class="tab_container" id="tabContainer"></div>


<div id="gg" class="ggBig">
<form name="form1" action="<%=basePath%>process.jsp" method="post">
<input type="hidden" id="caseId" name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden" id="taskId" name="taskId" value="<c:out value="${taskId}"/>"/>
<input type="hidden" id="contractNo" name="contractNo" value="<c:out value="${contractNo}"/>"/>
<input type="hidden" id="contractId" name="contractId" value="<c:out value="${contractId}"/>"/>
<input type="hidden" id="bdate" name="bdate" value="<c:out value="${bdate}"/>"/>
<input type="hidden" id="taskCategoryId" name="taskCategoryId" value="<c:out value="${taskCategory.taskCategoryId}"/>"/>
<input type="hidden" id="lastUpdateTime" name="lastUpdateTime" value="<fmt:formatDate value="${task.lastUpdateTime}" pattern="yyyy-MM-dd HH:mm:ss"/>"/>
<input type="hidden" id="REDIRECT_URL" name="REDIRECT_URL" value="<%=basePath+request.getServletPath()+"?"+request.getQueryString()%>"/>
<input type="hidden" id="taskQueue" name="taskQueue" value="<c:out value="${taskQueue}" />"  />
<input type="hidden" id="rownum"  name="rownum" value="<c:out value="${rownum}" />" />

	<div style="width:100%;" id="operatorBarDiv">
		<ul id="barul"></ul>
		<span class="on-off" onclick="switchBarStatus()">&nbsp;</span>
	</div>
	<div class="taskOpe">
		<table style="width:100%;border:solid 0px blue;" cellpadding="0" cellspacing="0">
			<tr>
				<td style="width:450px;vertical-align:top;">
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="ActionCode"/></span><select style="width:370px;" id="ac" class="easyui-combobox" name="collectionCode" data-options="onSelect:onCollectionSelect">
								<option value=""></option>
							<c:forEach var="act" items="${collectionCodes}" varStatus="vt">
								<option value="<c:out value="${act['ID']}"/>;<c:out value="${act['PTPAMOUNT']}"/>;<c:out value="${act['APPOINTDAY']}"/>;<fmt:formatDate value="${bdate}"
										pattern="yyyy-MM-dd HH:mm:ss" />"><c:out value="${act['NAME']}"/> <c:out value="${act['COLLECTIONCOMMENT']}"/></option>
							</c:forEach>
						</select>
					</div>
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="CommitAmount"/></span><input style="width:150px;" type="text" name="ptpAmount" id="ptpAmount" maxlength="13"/>
						<span class="title"><fmt:message key="CommitDate"/></span><input style="width:150px;" type="text" name="ptpDate" id="ptpDate" onfocus="WdatePicker({startDate:'<c:out value="${businessDate}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss',minDate:'<c:out value="${businessDate}"/>',maxDate:'%y-%M-#{%d+30}'})" class="Wdate"/>
					</div>
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="contactPerson"/></span><select style="width:140px;" name="linkMan">
								<c:forEach items="${linkMan}" var="row">
								<option value="<c:out value="${row['id']}"/>"><c:out value="${row['value']}" /></option>
								</c:forEach>
							</select>
						<span  class="title"><fmt:message key="ContactType"/></span><select style="width:150px;" name="linkMethod">
								<c:forEach items="${linkMethod}" var="row">
							   	<option value="<c:out value="${row['id']}"/>"><c:out value="${row['value']}" /></option>
							   	</c:forEach>
							</select>
					</div>
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="NotifyTime"/></span><input style="width:370px;" id="notifyDate" name="notifyDate" type="text" onfocus="WdatePicker({startDate:'<c:out value="${businessDate}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss',minDate:'<c:out value="${businessDate}"/>',maxDate:'%y-%M-#{%d+30}'})" class="Wdate"/>
					</div>
				</td>
				<td style="width:60px;text-align:right;vertical-align:top;padding-top:5px;"><fmt:message key="memo"/></td>
				<td style="text-align:right;">
					<div class="taskActionMemo">
						<textarea style="height:80px;width:98%" cols="60" id="memo" name="memo"></textarea>
					</div>
				</td>
			</tr>
			<tr>
				<td colspan="3" <c:choose><c:when test="${not empty callcenter}">style="text-align:left;"</c:when><c:otherwise>style="text-align:center;"</c:otherwise></c:choose>">
					<input type="button" onclick="saveCollection()" class="btn colors" value="<fmt:message key="OK"/>"/>
					<input type="button" onclick="saveCloseCollection()" class="btn colors" value="<fmt:message key="OKClose"/>"/>
					<input type="button" onclick="skipCollection()" class="btn colors" value="<fmt:message key="skip"/>"/>
				<c:if test="${manualTaskFlag=='M' }">
					<fmt:message key="munalTask"/><a href="javascript:closeThisManualTask()"><fmt:message key="closeMenuTask"/></a>
				</c:if>
				</td>
			</tr>
		</table>
		
	</div>
</form>
</div>
      <script>
      jQuery(document).ready(function() {    
         init();
         $("#ac").next().children(":text").blur(function() {
		    selectCombo();
		});
      });
    </script>
    
    <div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
	<table width="100%" height="100%"> 
	 <tr align="center" valign="middle"> 
	   <td> 
	     <table  bgcolor="#EFFFBF" style="width:200px;height:100px;FILTER: Alpha(Opacity=75);border:solid 1px #A1A1A1;"> 
	       <tr align="center" valign="middle"> 
	         <td style="font-size:13px;"><img src="<%=basePath%>ui/css/images/loading2.gif"/><br/>
	         <fmt:message key="PleaseWaiting"/><a href="javascript:showWait(false)">Close</a></td> 
	       </tr>
	     </table> 
	    </td> 
	 </tr> 
	</table> 
	</div>
</body>
<!-- END BODY -->
</html>
    
