<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK"%>
<script>
 	var TABLE_NAME = "<fmt:message key="CsUserArea" />";
 	function refreshUser(){
	var u = "<%=basePath%>base/ajaxpage.jsp?objectName=CsUserArea&objectEvent=QueryUser";
	var positionId = $("#selPosition").val();
	var url = u + "&positionId=" +positionId+"&r="+Math.random();
	$.get(url, function(result){
		result = result.replace(/\r\n/g,'');
		var users = result.split(",");
		var html = "";
		//var selUser = document.getElementById("selUser");
		$("#selUser").empty();
		for(var i=0;i<users.length;i++){
			$("#selUser").append("<option value='"+users[i]+"'>" + users[i] + "</option>");
		}
	 });
 	}

 	function refreshOLFlag(){
		var csType = $("#csType").val();
		$("#outsourceLitigaFlag").empty();
		if(csType=='OUTSR_COLL'){
			$("#outsourceLitigaFlag").append("<option value='N'>N-只能看到“没打标”的合同</option>");
			$("#outsourceLitigaFlag").append("<option value='Y'>Y-只能看到“有打标”的合同</option>");
		}else{
			$("#outsourceLitigaFlag").append("<option value='A'>A-能同时看到“没打标”和“有打标”的合同</option>");
		}
	}
</script>

<form name="form1" method="post" action="">
<table class="dataTable table-border">
   <tbody>
   <tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="CSUserType"/></td>
		<td>
		<select id="csType" name="csType"  onchange="refreshOLFlag()">
				<option value="OUTSR_COLL"><fmt:message key="CSOutsource"/></option>
				<option value="LITIG_COLL"><fmt:message key="CSLitigation"/></option>
				<option value="FIELD_COLL"><fmt:message key="SCFVC"/></option>
				<option value="REPOSS_COL"><fmt:message key="remarketName"/></option>
				<option value="INF_REPAIR"><fmt:message key="infRepairColl"/></option>
				<option value="INF_REPAIR_OUT"><fmt:message key="infRepairOut"/></option>
		</select>
		</td>
	</tr>
      <tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="CSUser"/></td>
		<td>
			<select name="selPosition" id="selPosition" onchange="refreshUser()">
			<c:forEach var="cat" items="${positionlist}" varStatus="vt">
					<option value="<c:out value="${cat.positionId}"/>"><c:out value="${cat.positionName}"/></option>
				</c:forEach>
		</select>
			<select name="selUser" id="selUser">
	   	    </select>
		</td>
	</tr>
	<tr>
	   <td class="tdTitle"><font color="red">*</font><fmt:message key="CityRegion"/></td>
		<td>
			<select id="area" name="area" >
				<c:forEach items="${areaList}" var="row2">
				<option value="<c:out value="${row2.regionCode}"/>">
				<c:out value="${row2.regionName}"/>
				</option>
				</c:forEach>
			</select>
		</td>
	</tr>
	<tr>
	   <td class="tdTitle"><font color="red">*</font><fmt:message key="Type"/></td>
		<td>
			<select id="type" name="type" > 
				<option value="N">
				<fmt:message key="retail"/>
				</option>
				<option value="Y">
				SME
				</option>
			</select>
		</td>
	</tr>
   <tr>
	   <td class="tdTitle"><font color="red">*</font><fmt:message key="outsourceLitigaFlag"/></td>
	   <td>
		   <select id="outsourceLitigaFlag" name="outsourceLitigaFlag">
			   <option value="N">
				   N-只能看到“没打标”的合同
			   </option>
			   <option value="Y">
				   Y-只能看到“有打标”的合同
			   </option>
		   </select>
	   </td>
   </tr>
	<tr>
	   <td class="tdTitle"><font color="red">*</font><fmt:message key="overdueDD"/></td>
		<td>
			<input type="text" id="odDaysStart" name="odDaysStart" maxLength="8"> - <input type="text" id="odDaysEnd" name="odDaysEnd" maxLength="8">
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">   
	<button type="button" onclick="save()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script language = "javascript">
function save(){
	var userid=document.getElementById("selUser").value;
	if( userid == null || userid== ""){
			alert("<fmt:message key="pleaseSeltUser"/>");
			return;
	}
 	var formaction='csarealist.jsp?objectName=CsUserArea&objectEvent=AddCsuserarea';
 	var csType=document.getElementById("csType").value;
 	var areacode=document.getElementById("area").value;
 	var selPosition=document.getElementById("selPosition").value;
 	var type=document.getElementById("type").value;
 	
 	var rules={
		   odDaysStart:{minLength: 1,maxLength:8,type:"int"},
		   odDaysEnd:{minLength: 1,maxLength:8,type:"int"}
		};
		
	if(!validateField(rules)){
	   return false;
	}
 	var odDaysStart = $("#odDaysStart").val();
 	var odDaysEnd = $("#odDaysEnd").val();
 	
 	if(parseInt(odDaysStart)>=parseInt(odDaysEnd)){
 	   alert("<fmt:message key="odStartMustLessThanODEnd"/>");
	   return false;
 	}
 	
 	form1.action = formaction + "&userid="+userid+"&areacode="+areacode+"&csType="+csType+"&positionId="+selPosition+"&type="+type;
	form1.submit();
 	}
</script>