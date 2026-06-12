<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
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
function reassign(buttonObj){
	var p = $("#selPosition").val();
	if(p == null || p == ""){
		alert("<fmt:message key="selPosition"/>");
		return false;
	}
	
    var t = $("#assignMethod").val();
	if(t == "USER"){
		var u = $("#selUser").val();
		if(u == null || u == "" || u == "--"){
			alert("<fmt:message key="selUser"/>");
			return false;
		}
	}
		
    setData();
    var sendDataValue=form1.sendData.value;
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    parent.showWait(true);
    buttonObj.disabled=true;
   
     //alert(url);
   
	 //var myAjax = new Ajax.Request(url, {method: 'post', onComplete: showSuccess});	
	 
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

function refreshUser(){
	var t = $("#assignMethod").val();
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
$( 
  function() {
   var t = $("#assignMethod").val();
		if(t == "GROUP"){
			$("#selUser").css('display','none'); 
		}else{
			$("#selUser").css('display',''); 
			
		}
  }
 );
</script>
<form name="form1" id="form1" method="post" action="<%=basePath%>process.jsp?objectName=ReassignTask&objectEvent=Reassign&queryType=reAssignTaskQuery">
<input type="hidden" id="assignMethod" name="assignMethod" value="<c:out value="${taskCategory.assignMethod}"/>"/>
<table class="dataTable" >
	<tbody>
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	    <td align="right">
   	    <a class="btn blue" href="<%=basePath %>base/SMEReassign/SMEReassignQuery.jsp?objectName=SMEReassignTask&objectEvent=View&queryType=SMEReassignTaskQuery"><fmt:message key="Back"/></a>
   	    &nbsp;&nbsp;
   	    <fmt:message key="ReassignTo"/>
   	   		<select name="selPosition" id="selPosition" onchange="refreshUser()">
				<c:forEach var="p" items="${positionList}" varStatus="vt">
					<option value="<c:out value="${p.positionId}"/>" text="<c:out value="${p.positionName}"/>"><c:out value="${p.positionName}"/></option>
				</c:forEach>
			</select>
   	    <select name="selUser" id="selUser">
   	    </select>
   	    <input type="button" id="addTag" value="<fmt:message key='Reassign'/>" class="Button" onclick="reassign(this)"/>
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
		     <input type="checkBox" name="_check_box_" 
			id="<c:out value='${_row.TASK_ID}'/>" value="<c:out value='${_row.TASK_ID}'/>" 
			class="noBorder" />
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
<script type="text/javascript">
$(document).ready(refreshUser());
</script>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

