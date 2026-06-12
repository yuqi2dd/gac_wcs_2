<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<fmt:message key='TaskQuery'/>";
 	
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
function transfer(buttonObj){
	var selP = $("#selPosition").val();
	if( selP == null || selP== ""){
    	alert("<fmt:message key="selPosition"/>");
    	return false;
    }
    var t = $("#targetCategoryId").find("option:selected").attr("assign");
	if(t == "USER"){
		var selU = $("#selUser").val();
		if( selU == null || selU== "--"){
			alert("<fmt:message key="selUser"/>");
			return false;
		}
	}
	$("#assignMethod").val(t);
	
    setData();
    var sendDataValue=form1.sendData.value;
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
    
	 form1.submit(); 
    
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
function refreshPosition(){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=BatchTransfer&objectEvent=QueryPosition";
	var categoryId = $("#targetCategoryId").val();
	var url = u + "&targetCategoryId=" +categoryId + "&r="+Math.random();
	$.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var poss = result.split(",");
		var html = "";
		//var selUser = document.getElementById("selUser");
		$("#selPosition").empty();
		for(var i=0;i<poss.length;i++){
			var p = poss[i].split(":");
			$("#selPosition").append("<option value='"+p[0]+"'>" + p[1] + "</option>");
		}
		//$("#selUser").html(html);
	 });
}
function refreshUser(){
	var t = $("#targetCategoryId").find("option:selected").attr("assign");
	if(t == "GROUP")
		return;
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=ReassignTask&objectEvent=QueryUser";
	var positionId = $("#selPosition").val();
	var url = u + "&positionId=" +positionId + "&r="+Math.random();
	$.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var users = result.split(",");
		var html = "";
		//var selUser = document.getElementById("selUser");
		$("#selUser").empty();
		for(var i=0;i<users.length;i++){
			$("#selUser").append("<option value='"+users[i]+"'>" + users[i] + "</option>");
		}
		//$("#selUser").html(html);
	 });
}

</script>
<form name="form1" id="form1" method="post" action="taskquerylist.jsp?objectName=BatchTransfer&objectEvent=Transfer&taskCategoryId=<c:out value="${taskCategory.taskCategoryId}"/>">
<input type="hidden" id="assignMethod" name="assignMethod" value=""/>
<table class="dataTable" >
	<tbody>
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	    <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	    <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	    <td align="right">
   	    <fmt:message key="ReassignTo"/>
   	   		<select name="targetCategoryId" id="targetCategoryId" onchange="refreshPosition()">
				<c:forEach var="cat" items="${categoryList}" varStatus="vt">
					<option value="<c:out value="${cat.taskCategoryId}"/>" assign="<c:out value="${cat.assignMethod}"/>"><c:out value="${cat.taskCategoryNameCn}"/></option>
				</c:forEach>
			</select>
   	   		<select name="selPosition" id="selPosition" onchange="refreshUser()">
			</select>
	   	    <select name="selUser" id="selUser">
	   	    </select>
   	    <input type="button" id="addTag" value="<fmt:message key='TaskTransfer'/>" class="Button" onclick="transfer(this)"/>
   	    </td>
   	   </tr>
   	</tbody>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 120px"><fmt:message key="selectOp"/></th>
		    <th><fmt:message key="CaseSumNew.bpMain.businessPartnerNme"/></th>
		    <th><fmt:message key="CaseSumNew.overdueDD"/></th>
		    <th><fmt:message key="CaseSumNew.totalOdAmt"/></th>
		    <th><fmt:message key="cityName"/></th>
		    <th><fmt:message key="PositionName"/></th>
		    <th><fmt:message key="UserID"/></th>
		    <th><fmt:message key="lastCollectionCode"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
		     <input type="checkBox" name="_check_box_"  value="<c:out value='${_row[0].taskId}'/>"  class="noBorder" />
		    </td>
			<td><c:out value="${_row[1].businessPartnerName}"/>
			<td><c:out value="${_row[1].overdueDD}"/>
			<td><c:out value="${_row[1].totalOdAmt}"/>
			<td><c:out value="${_row[1].cityNme}"/>
			<td><c:out value="${positionMap[_row[0].positionId]}"/>
			<td><c:out value="${_row[0].userId}"/>
			<td><c:out value="${_row[1].lastCollectionCode}"/>
		</tr>
	</c:forEach>
	
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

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

