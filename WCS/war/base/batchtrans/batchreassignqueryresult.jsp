<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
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
	if(t == "GROUP"){
		$("#selUser").empty();
		return;
	}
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

function showWait(show)
	{
		if(show)
		{
			//alert(show);
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
	}
	
	 $( 
  function() {
   refreshPosition();
   refreshUser();
  }
 );
 
</script>
<form name="form1" id="form1" method="post" action="batchreassignquery.jsp?objectName=BatchTransfer&objectEvent=Transfer&queryType=batchReAssignTaskQuery&taskCategoryId=<c:out value="${taskCategoryId}"/>">
<input type="hidden" id="assignMethod" name="assignMethod" value="<c:out value="${taskCategory.assignMethod}"/>"/>
<table class="dataTable" >
	<tbody>
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	    <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	    <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	    <td align="right" >
   	    <fmt:message key="ReassignTo"/>
   	    	
   	   		<select name="targetCategoryId" id="targetCategoryId" onchange="refreshPosition()"  style="width:185px;">
				<c:forEach var="cat" items="${categoryList}" varStatus="vt">
					<option value="<c:out value="${cat.taskCategoryId}"/>" assign="<c:out value="${cat.assignMethod}"/>"><c:out value="${cat.taskCategoryNameCn}"/></option>
				</c:forEach>
			</select>
   	   		<select name="selPosition" id="selPosition" style="width:150px;" onchange="refreshUser()">
			</select>
	   	    <select name="selUser" id="selUser"  style="width:100px;">
	   	    </select>
   	   	 <input  type="button" id="addTag" value="<fmt:message key='TaskTransfer'/>" class="Button" onclick="transfer(this)"/>
   	    </td>
   	   </tr>
   	</tbody>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 120px"><fmt:message key="selectOp"/></th>
	    <c:set var="_fields" value="${resultFields}" />
	    <c:forEach var="_hdr" items="${resultFields}"  begin="1">
			<th style="width: 325px;"><fmt:message key="${_hdr}"/></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
		     <input type="checkBox" name="_check_box_"  value="<c:out value='${_row.TASK_ID}'/>"  class="noBorder" style="width:22px;height: 22px;"/>
		     </td>
		<c:forEach var="_hdr" items="${_row}" varStatus="rowLine" begin="1">		
	 	<c:if test="${rowLine.index>=0}">
		  <td style="word-break:break-all;word-wrap:break-word;">
		   <c:out value="${_hdr.value}"/>
		  </td>
		  </c:if>
		</c:forEach>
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

