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
 	var ajaxurl="<%=basePath%>base/ajaxpage.jsp?objectName=OutCaseTransmit&objectEvent=CheckTransmit&positionId="+agentPosition;
      url=url+"&taskTypeId="+taskTypeId+"&positionId="+agentPosition;
      //url=url+"&reasonId="+reasonId;
      if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
           ajaxurl=ajaxurl+"&sendData="+sendDataValue;
        }
      if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
         ajaxurl=ajaxurl+"&selectAll="+selectValue;
      }
   
	 //var myAjax = new Ajax.Request(url, {method: 'post', onComplete: showSuccess});	
	 $.post(ajaxurl, function(result){
	  			
  			result = result.replace(/\r\n/g, '');
			if (result =='Y') {
				form1.action=url;
 				form1.submit(); 
			}else {
				alert(result);
				showWait(false);
   				buttonObj.disabled=false;
				return;
			}
	});
    
}

function showSuccess(){
  //alert(Message.getMessage("OperationSuccess")) ;
  document.getElementById("addTag").disabled=false;
  deSelectAllCheckBox();
  showWait(false);
}

function formURLForExport(ExportType){
		 var url="<%=basePath%>collection/outsorc/outsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=Transmit";
		 url = url+"&queryType=OutCase&searchFunction=batchTransmit";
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
		    <th style="width: 120px"><fmt:message key="selectOp"/></th>
	    <c:set var="_fields" value="${resultFields}" />
	    <c:forEach var="_hdr" items="${resultFields}"  begin="2">
			<th style="width: 325px;"><fmt:message key="${_hdr}"/></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
		     <input type="checkBox" name="_check_box_" 
			id="<c:out value='${_row[0]}'/>" value="<c:out value='${_row[0]}'/>" 
			class="noBorder" />
		     </td>
		<c:forEach var="_hdr" items="${_row}" varStatus="rowLine" begin="2">		
	 	<c:if test="${rowLine.index>=0}">
		  <td style="word-break:break-all;word-wrap:break-word;">
		   <c:out value="${_hdr}"/>
		  </td>
		  </c:if>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<br/>
<a class="btn blue" href="<%=basePath%>collection/outsorc/outsourceQuery.jsp?objectName=OutCaseTransmit&objectEvent=View&queryType=OutCase"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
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

