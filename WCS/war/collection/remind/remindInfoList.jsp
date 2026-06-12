<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>

<script type="text/javascript">
function viewRemind(remindId){
	parent.parent.showDialog(window,600,300,"<fmt:message key='remindContent'/>","collection/remind/remindView.jsp?objectName=RemindInfo&objectEvent=ViewRemind&remindId="+remindId);
}

var selectValue;
function selectAllCheckBox(obj){
   
     if(obj.checked){
          selectValue=obj.value;
          var checkboxObjs=document.getElementsByName("_check_box_");
	     for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=true;
	        // form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
	    }
     }
}
function deSelectAllCheckBox(){
	selectValue='';
       var checkboxObjs=document.getElementsByName("_check_box_");
	   for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
}

function deleteRemind(buttonObj){
    setData();
    var sendDataValue=form1.sendData.value;
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
   

    var url=formURLForExport("txt");
 	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
    
      //url=url+"&reasonId="+reasonId;
      if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
        }
      if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
      }
   
	 //var myAjax = new Ajax.Request(url, {method: 'post', onComplete: showSuccess});	
	 
	 form1.action=url;
	 form1.submit(); 
    
}

function setData(){
	
	   var checkboxObjs=document.getElementsByName("_check_box_");
	   
	   for(var i=0;i<checkboxObjs.length;i++){
	      var obj=checkboxObjs[i];
	      if(obj.checked)
	         form1.sendData.value=form1.sendData.value+obj.value+";";      
	   }
}

function formURLForExport(ExportType){
		 var url="<%=basePath%>collection/remind/remindInfoList.jsp?objectName=RemindInfo&objectEvent=DeleteRemind";
		 return url;
}

function showWait(show)
{
		if(show)
		{
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}	
</script>
<body>
<div class="page-content" style="padding:0px;">
  <!-- BEGIN int waive off list.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"> <fmt:message key="remindList" /></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
     <form name="form1" id="form1" method="post">
 <table class="dataTable table-striped table-hover table-border" >
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	    <td align="right">
   	    <input type="button" class="btn btnSmall colors" id="addTag" value="<fmt:message key='delete'/>" class="Button" onclick="deleteRemind(this)"/> &nbsp; &nbsp; 
   	    </td>
   	   </tr>
</table>
</form>                   
	<table class="dataTable table-striped table-hover table-border">
	<thead>
			<tr>
				<th><fmt:message key="Operation" /></th>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="CaseSumNew.businessPartnerName" /></th>
				<th><fmt:message key="CaseSumNew.overdueDD" /></th>
				<th><fmt:message key="CaseSumNew.totalOdAmt" /></th>
				<th><fmt:message key="remindType" /></th>
				<th><fmt:message key="taskPosition" /></th>
				<th><fmt:message key="createDate" /></th>
				<th><fmt:message key="Status" /></th>
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${thisObj.pager.pageData}" var="record2">
				<tr>
				<td> 
				<input type="checkBox" name="_check_box_" value="<c:out value="${record2.REMIND_ID}"/>" 
				class="noBorder" />
			<a href="javascript:viewRemind('<c:out value="${record2.REMIND_ID}"/>')"><fmt:message key="view" /></a></td>
				<td align="center"><c:out value="${record2.CONTRACT_NO}"/></td>
				<td align="center"><c:out value="${record2.BUSINESS_PARTNER_NME}"/></td>
				<td align="center"><c:out value="${record2.OVERDUE_DD}"/></td>
				<td align="center"><c:out value="${record2.TOTAL_OD_AMT}"/></td>
				<td align="center"><c:out value="${record2.QUE_CATEGORY_NME}"/></td>
				<td align="center"><c:out value="${record2.POSITION_NAME}"/></td>
				<td align="center"><fmt:formatDate value="${record2.CREATE_DATE}" type="both"/></td>
				<td align="center"><c:if test="${record2.STATUS == 'Y'}"><fmt:message key="IsView" /></c:if><c:if test="${record2.STATUS == 'N'}"><fmt:message key="NotView" /></c:if></td>
			</tr>
			</c:forEach>
	</tbody>
	</table>
	</div>
	<div class="portlet-row page-bar">
         <%@ include file="/basepage/bar/pager_bar.jsp" %>
    </div>
   </div>
   <!-- END PAGE -->
</div>
   <!-- END CONTAINER -->
   
   <div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
</div> 

</body>
<!-- END BODY -->
</html>