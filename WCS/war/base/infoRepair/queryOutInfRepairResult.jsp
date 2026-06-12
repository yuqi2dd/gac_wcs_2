<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key='infOutCaseAssign'/>";
 	
 	var selectValue;
 	
 	$(document).ready(function() {
		var agentUrl="<%=basePath%>base/ajaxpage.jsp?objectName=OutInfoRepair&objectEvent=AgentPosition&queryType=OutInfCase";
		$.get(agentUrl, function(data){
			var data = eval("(" + data + ")");
			$("#positionId").empty();
			$("#positionId").append("<option value=\"\"></option>");
			for(var i=0;i<data.length;i++){
				$("#positionId").append("<option value="+data[i].id+":"+data[i].agent_id+">"+data[i].value+"</option>");
			}
		});
 	});
 	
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


function transfer(buttonObj){

	var ProlongDT = $("#ProlongDT").val();
	if(ProlongDT == ''){
		alert("退案日期不可为空");
		return;
	}
	var ccDate ="<c:out value="${bussineesDate}" />";
	/*var year = ccDate.getFullYear();   
	var month = ccDate.getMonth()+1;
	alert(11111111);     
	var days = ccDate.getDate();
	if(month < 10)
		month = '0'+month;
	if(days < 10)
		days = '0'+days;
	var ccDateStr = year+'-'+month+'-'+days;
	alert(ccDateStr); */
    var a = (Date.parse(ProlongDT) -Date.parse(ccDate));
     if(a <= 0){
     	alert("退案日期必须大于当前日期！");
     	return;
     }
     var selP = $("#positionId").val();
 	if( selP == null || selP== ""){
     	alert("<fmt:message key="selPosition"/>");
     	return false;
     }
     
    setData();
    var sendDataValue=form1.sendData.value;
    var ajaxurl="<%=basePath%>base/ajaxpage.jsp?objectName=OutInfoRepair&objectEvent=CheckTransfer&ProlongDT="+ProlongDT+"&positionId="+selP;
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue=='')){
 			 return false;
    }
     else{
     	 ajaxurl=ajaxurl+"&sendData="+sendDataValue;
     }
    showWait(true);
    buttonObj.disabled=true;
    
 	    

	  $.post(ajaxurl, function(result){
	  			
  			result = result.replace(/\r\n/g, '');
			if (result =='Y') {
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
<form name="form1" id="form1" method="post" action="outInfRepairQuery.jsp?objectName=OutInfoRepair&objectEvent=Transfer&queryType=OutInfCase">

 <table width="100%">
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	    <td align="right">
   	    <fmt:message key='OutsourceCase.dueDate'/>
   	    <input id="ProlongDT" name="ProlongDT" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" type="text" />
   	    <fmt:message key="TransferReason" />
   	    <select name="positionId" id="positionId" size="1">
   	    
		</select>
		&nbsp;&nbsp;
   	    <input type="button" id="addTag" value="<fmt:message key='Assign'/>" class="Button" onclick="transfer(this)"/>
   	    &nbsp;&nbsp;
   	    </td>
   	   </tr>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 120px"><fmt:message key="selectOp"/></th>
	    <c:set var="_fields" value="${resultFields}" />
	    <c:forEach var="_hdr" items="${resultFields}" begin="2">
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
<a class="btn blue" href="<%=basePath%>/base/infoRepair/outInfRepairQuery.jsp?objectName=OutInfoRepair&objectEvent=View&queryType=OutInfCase"><fmt:message key="returnBackCaseQuery"/></a>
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

