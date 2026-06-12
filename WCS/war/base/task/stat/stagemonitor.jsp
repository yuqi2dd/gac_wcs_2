<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">

<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link href="<%=basePath%>ui/css/task.css" rel="stylesheet" type="text/css"/>
	<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
	<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
	<script src="<%=basePath%>ui/scripts/casepopview.js" type="text/javascript"></script>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
	<script>
	var frameHtml = "<div id='dialog_frame'><iframe style='border:0px;width:100%;height:98%;' frameBorder='0' scrolling='auto' hideFocus='' name='framDialog' id='framDialog' src=''></iframe>"
	+"</div><div class='dialog_bar'>"
	+"<input type='button' class='btn btnSmall colors' onclick='ok(this);' value='<fmt:message key="OK" />'/>"
	+"<input type='button' class='btn btnSmall colors' onclick='closeDialog();' value='<fmt:message key="Cancel" />'/>"
	+"</div>";
var dialogOpener;
function showDialog(opener,width,height,title,url) {
	dialogOpener = opener;
	document.getElementById("win_dialog").style.display = "";

	var top = (screen.height - height) / 2 - 50;
	var left = (screen.width - width) / 2;
	$('#win_dialog').window({
		width: width,
		height: height,
		modal: true,
		minimizable: false,
		title: title,
		resizable: false,
		top: top,
		left: left
	});
}
	</script>
	
	<script>
var params = "&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random();
var intIndex=0, btnList = new Array();
<c:forEach var="ope" items="${operateList}">
btnList[intIndex++] =  new Array("<fmt:message key='${ope.operateCode}'/>","<c:out value="${ope.buttonIcon}"/>","invokeBar('<c:out value="${ope.operateCode}"/>','<fmt:message key='${ope.operateCode}'/>','<c:out value="${ope.operateScript}"/>')");
</c:forEach>
<%--
btnList[intIndex++] =  new Array("±¸×¢","button0.png","openWin('0001','±¸×¢','"+params+"')");
--%>
//tabs
var intTabIndex =0, tabList=new Array();
var preActivityTab ="";
//title, id, default height,href
tabList[intTabIndex++] = new Array("<fmt:message key='monitor_CFV'/>","monitor_CFV","0","<%=basePath%>base/task/stat/stagemonitor/cfvmonitor.jsp?objectName=TaskMonitor&objectEvent=CFVMonitor"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='monitor_SCFV'/>","monitor_SCFV","0","<%=basePath%>base/task/stat/stagemonitor/scfvmonitor.jsp?objectName=TaskMonitor&objectEvent=SCFVMonitor"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='monitor_psCFV'/>","monitor_psCFV","0","<%=basePath%>base/task/stat/stagemonitor/pscfvmonitor.jsp?objectName=TaskMonitor&objectEvent=PSCFVMonitor"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='monitor_outsource'/>","monitor_outsource","0","<%=basePath%>base/task/stat/stagemonitor/psoutsourcemonitor.jsp?objectName=TaskMonitor&objectEvent=PSOUTMonitor"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='monitor_litigation'/>","monitor_litigation","0","<%=basePath%>base/task/stat/stagemonitor/pslitigamonitor.jsp?objectName=TaskMonitor&objectEvent=PSLITIMonitor"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='monitor_remarket'/>","monitor_remarket","0","<%=basePath%>base/task/stat/stagemonitor/psremarkmonitor.jsp?objectName=TaskMonitor&objectEvent=PSremarkMonitor"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='monitor_writeoff'/>","monitor_writeoff","0","<%=basePath%>base/task/stat/stagemonitor/pswriteoffmonitor.jsp?objectName=TaskMonitor&objectEvent=PSwriteMonitor"+params);
tabList[intTabIndex++] = new Array("<fmt:message key='infoRepairMonitor'/>","infoRepairMonitor","0","<%=basePath%>base/task/stat/stagemonitor/infoRepairMonitor.jsp?objectName=TaskMonitor&objectEvent=InfoRepairMonitor"+params);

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
	if(currIframe.src=="about:blank")
		currIframe.src=clickTab[3];
	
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

<!-- Tabs -->
<div id="tabsHeader" style="border-bottom:solid 1px #006699"> 
<ul id="tabsul"></ul>
</div>
<!-- Tab Container -->
<div class="tab_container" id="tabContainer">
<ul id="barul"></ul>
</div>
   <script>
      jQuery(document).ready(function() {    
         init();
         $("#ac").next().children(":text").blur(function() {
		    selectCombo();
		});
      });
    </script>
    

</body>
</html>
    
