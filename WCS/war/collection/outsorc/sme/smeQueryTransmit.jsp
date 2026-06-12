<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="Javascript">
	$(document).ready(function() {
		var url="<%=basePath%>base/ajaxpage.jsp?objectName=OutCaseTransmit&objectEvent=TaskTypes&queryType=OutCase";
		$.get(url, function(data){
			var data = eval("(" + data + ")");
			$("#taskTypeId").empty();
			for(var i=0;i<data.length;i++){
				if(data[i].taskTypeId!='SATISFY_QU'){
					$("#taskTypeId").append("<option value="+data[i].taskTypeId+" title="+data[i].categoryId+":"+data[i].taskTypeName+">"+data[i].taskTypeName+"</option>");
				}
			}
		});
		var agentUrl="<%=basePath%>base/ajaxpage.jsp?objectName=OutCaseTransmit&objectEvent=AgentPosition&queryType=OutCase";
		$.get(agentUrl, function(data){
			var data = eval("(" + data + ")");
			$("#positionId").empty();
			$("#positionId").append("<option value=\"\"></option>");
			for(var i=0;i<data.length;i++){
				$("#positionId").append("<option value="+data[i].id+":"+data[i].agent_id+">"+data[i].value+"</option>");
			}
		});
 	});
</script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key='Transfer'/>";
 	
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
	selectValue=null;
       var checkboxObjs=document.getElementsByName("_check_box_");
	   for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
}
function transMit(buttonObj){
    setData();
    var sendDataValue=form1.sendData.value;
    var taskTypeId=form1.taskTypeId.value;
    var agentPosition = form1.positionId.value;
    if(taskTypeId == ''){
    	alert('<fmt:message key="TransferTo"/><fmt:message key="NotNull"/>');
    	return;
    }
    if(agentPosition == ''){
    	alert('<fmt:message key="TransferReason" /><fmt:message key="NotNull"/>');
    	return;
    }
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
   

    var url=formURLForExport("txt");
 	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
    url=url+"&taskTypeId="+taskTypeId+"&positionId="+agentPosition;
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

function showSuccess(){
  //alert(Message.getMessage("OperationSuccess")) ;
  document.getElementById("addTag").disabled=false;
  deSelectAllCheckBox();
  showWait(false);
}

function formURLForExport(ExportType){
		 var url="<%=basePath%>collection/outsorc/sme/smeOutsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=SmeTransmit";
		 url = url+"&queryType=SmeOutCaseTrans&searchFunction=batchTransmit";
		 return url;
}

function setData(){
	
	   var checkboxObjs=document.getElementsByName("_check_box_");
	   
	   for(var i=0;i<checkboxObjs.length;i++){
	      var obj=checkboxObjs[i];
	      if(obj.checked)
	         form1.sendData.value=form1.sendData.value+obj.value+";";      
	   }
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
<!-- <div style="height:30px;float:right;">
 <a class="btn blue" href="./caseQuery.jsp?objectName=TeleCaseQuery&objectEvent=View&queryType=CollectionCase"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
</div> -->
<form name="form1" id="form1" method="post">
 <table width="100%">
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	  
   	    <td align="right"><fmt:message key="TransferTo"/>:
		 <select name="taskTypeId" id="taskTypeId" size="1">
			
		  </select>
		&nbsp;&nbsp;
   	    <fmt:message key="TransferReason" />
   	    <select name="positionId" id="positionId" size="1">
   	    
		</select>
   	    <input type="button" id="addTag" value="<fmt:message key='Transfer'/>" class="Button" onclick="transMit(this)"/></td>
   	   
   	   </tr>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th ><fmt:message key="selectOp"/></th>
	   
			<th  ><fmt:message key="ContractSum.contractNo"/></th>
			
			<th ><fmt:message key="ContractSum.overdueDD"/></th>
			<th ><fmt:message key="ContractSum.totalOdAmt"/></th>
			
			<th ><fmt:message key="OutsourceCase.hand"/></th>
			<th ><fmt:message key="OutsourceCase.placDate"/></th>
			
			<th ><fmt:message key="OutsourceCase.dueDate"/></th>
			<th ><fmt:message key="OutsourceCase.placAmount"/></th>

		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
    <c:set var="currBusinessPartnerId"  value="0"/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<c:if test="${currBusinessPartnerId != _row[1]}">
		<c:set var="currBusinessPartnerId"  value="${_row[1]}"/>
		  <tr >
		      <td align="center"><input type="checkbox" name="_check_box_" value="<c:out value="${_row[1]}"/>" /></td>
		      <td colspan="7">
		        <fmt:message key="customName" />:<c:out value="${_row[5]}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		        <fmt:message key="CaseSumNew.regionCde" />:<c:out value="${_row[2]}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		        <fmt:message key="CaseSum.stateNme" />:<c:out value="${_row[4]}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		        <fmt:message key="CaseSum.cityNme" />:<c:out value="${_row[3]}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
		        <fmt:message key="taskCategoryId" />:<c:out value="${_row[14]}"/>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
				<fmt:message key="PositionId" />:<c:out value="${_row[9]}"/>
		      </td>
		  </tr>
		</c:if>
		<tr>
		</tr>
			<td></td>
		    <td ><c:out value="${_row[6]}"/></td>
		    <td><c:out value="${_row[7]}"/></td>
		    <td><c:out value="${_row[8]}"/></td>
		    <td><c:out value="${_row[10]}"/></td>
		    <td><c:out value="${_row[11]}"/></td>
		    <td><c:out value="${_row[12]}"/></td>
		    <td><c:out value="${_row[13]}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<br/>
<a class="btn blue" href="<%=basePath%>collection/outsorc/sme/smeOutsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=SmeOutCaseTrans"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>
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

