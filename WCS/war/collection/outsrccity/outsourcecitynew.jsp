<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="addOutsourceCity"/>";
</script>
<form name="form1" id="form1" action="list.jsp?objectName=OutsourceCity&objectEvent=Add" method="post">
<input type="hidden" name="cityCode" value="<c:out value="${cityCode}"/>"/>
<table class="dataTable table-striped table-hover table-border">
	<tr>
	<td><fmt:message key="PositionName"/></td>
	<td>
	<select id="positionId" name="positionId" >
				<c:forEach items="${plist}" var="row">
				<option value="<c:out value="${row.positionId}"/>">
				<c:out value="${row.positionName}"/>
				</option>
				</c:forEach>
			</select>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="cityName"/></td>
	<td>
	<c:out value="${cityName['NAME']}"/>
	</td>
	</tr>
	<tr>
		<td><fmt:message key="cityCode"/></td>
		<td><c:out value="${cityCode}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="powerOne"/></td>
		<td><input type="text"  name="powerOne" id="powerOne" value=""></td>
	</tr>
	<tr>
		<td><fmt:message key="powerTwo"/></td>
		<td><input type="text"  name="powerTwo" id="powerTwo" value=""></td>
	</tr>
	<tr>
		<td><fmt:message key="powerThr"/></td>
		<td><input type="text"  name="powerThr" id="powerThr" value=""></td>
	</tr>
	<tr>
		<td><fmt:message key="powerFour"/></td>
		<td><input type="text"  name="powerFour" id="powerFour" value=""></td>
	</tr>
	<tr>
		<td><fmt:message key="powerFive"/></td>
		<td><input type="text"  name="powerFive" id="powerFive" value=""></td>
	</tr>
	<tr>
		<td><fmt:message key="powerSix"/></td>
		<td><input type="text"  name="powerSix" id="powerSix" value=""></td>
	</tr>
	<tr>
		<td><fmt:message key="powerSeven"/></td>
		<td><input type="text"  name="powerSeven" id="powerSeven" value=""></td>
	</tr>
	<tr>
		<td><fmt:message key="powerEight"/></td>
		<td><input type="text"  name="powerEight" id="powerEight" value=""></td>
	</tr>
</tbody>
</table>
<div class="form-actions nobg fluid">   
	<button type="button" onclick="save()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='list.jsp?objectName=OutsourceCity&objectEvent=Query&cityCode=<c:out value="${cityCode}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
function save(){
	<%-- var u = "<%=basePath%>base/ajaxpage.jsp?objectName=OutsourceCity&objectEvent=CheckPositionId";
	var url=u+"&cityCode=<c:out value="${cityCode}"/>"+"&positionId="+positionId;
	$.get(url, function(result){
	result   =   result.replace(/\s+/g,"");
 		if(result == "Y"){
 			alert("<fmt:message key="IsRecordExist"/>");
 			return;
 		}
 	}); --%>
	
	/*if(isNaN(parseInt(powerOne))||isNaN(parseInt(powerTwo))||isNaN(parseInt(powerThr))){
 			alert("<fmt:message key="IsPowerScope"/>");
 			return;
 	}
	else if(parseInt(powerOne) < 0 || parseInt(powerOne) > 99999||parseInt(powerTwo) < 0||parseInt(powerTwo) > 99999||parseInt(powerThr) < 0||parseInt(powerThr) > 99999){
 			alert("<fmt:message key="powerScope"/>");
 			return;
 	}
	form1.action = formaction + "&cityCode=<c:out value="${cityCode}"/>"+"&powerOne="+powerOne+"&powerTwo="+powerTwo+"&powerThr="+powerThr+"&positionId="+positionId;
	form1.submit();*/
	
	var rules = {
			formName:'form1',
  			powerOne:{minLength:1,maxLength:5,type:"int"},
  			powerTwo:{minLength:1,maxLength:5,type:"int"},
			powerThr:{minLength:1,maxLength:5,type:"int"},
			powerFour:{minLength:1,maxLength:5,type:"int"},
			powerFive:{minLength:1,maxLength:5,type:"int"},
			powerSix:{minLength:1,maxLength:5,type:"int"},
			powerSeven:{minLength:1,maxLength:5,type:"int"},
			powerEight:{minLength:1,maxLength:5,type:"int"}
  		};
  		
		validateForm(rules);
}
</script>