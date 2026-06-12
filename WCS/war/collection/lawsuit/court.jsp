<%@ include file="/basepage/module/datalist_header.jsp" %>

<style>
	textarea.fiveoo{width:80%;}
	input[type=text]{width:80%;}
</style>

<script language="javascript">
	var TABLE_NAME = "";
	$(":input").removeAttr("disabled");
	function getReturnData(){
		var rules={
		   courtName:{minLength: 1,maxLength:30,type:"string"},
		   address:{minLength: 0,maxLength:100,type:"string"},
		   city:{minLength: 0,maxLength:20,type:"string"},
		   district:{minLength: 0,maxLength:20,type:"string"},
		   justice:{minLength: 0,maxLength:20,type:"string"},
		   clerkName:{minLength: 0,maxLength:20,type:"string"},
		   phone:{minLength: 0,maxLength:20,type:"string"},
		   memo:{minLength: 0,maxLength:500,type:"string"}
		};
		
		if(!validateField(rules)){
		   return false;
		}
		
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=LitigaDetail&objectEvent=<c:if test="${court.courtId == null}">AddCourt</c:if><c:if test="${court.courtId != null}">EditCourt</c:if>";
	  
	    var data={
	           caseId: '<c:out value="${param['caseId']}"/>',
	           contractNo: '<c:out value="${param['contractNo']}"/>',
	           courtId: '<c:out value="${court.courtId}"/>',
	           courtName: $("#courtName").attr("value"),
	           courtType: $("#courtType").attr("value"),
	           address: $("#address").attr("value"),
	           city: $("#city").attr("value"),
	           district: $("#district").attr("value"),
	           justice: $("#justice").attr("value"),
	           judgesType: $("#judgesType").attr("value"),
	           clerkName: $("#clerkName").attr("value"),
	           phone: $("#phone").attr("value"),
	           memo: $("#memo").attr("value")	           
	    };
	    
	    // initialize
	    $("#ajaxResult").attr("value", "");
	    $.ajax({
		  type: 'POST',
		  url: url,
		  data: data,
		  async:false,
		  contentType: "application/x-www-form-urlencoded; charset=utf-8", 
		  success: function(result){
			$("#ajaxResult").attr("value", result);
	      }
		});
		
		var retResult=$("#ajaxResult").attr("value");
	    return retResult;
	}
</script>
<form name="form1" method="post" action="<%=basePath%>collection/lawsuit/court.jsp?objectName=LitigaDetail&objectEvent=<c:if test="${court.courtId == null}">AddCourt</c:if><c:if test="${court.courtId != null}">EditCourt</c:if>">
<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>"/>
<input type="hidden" name="contractNo" value="<c:out value="${param['contractNo']}"/>"/>
<input type="hidden" name="courtId" value='<c:out value="${court.courtId}"/>'/>
<input type="hidden" id="ajaxResult"/>

<table class="dataTable table-striped table-hover table-border">
	<tr class="tableContent">
		<td style="width:140px;"><fmt:message key="lawsuit.courtName"/></td>
		<td>
			<input type="text" maxLength="60" des="<fmt:message key="lawsuit.courtName"/>" name="courtName" id="courtName" value='<c:out value="${court.courtName}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td ><fmt:message key="lawsuit.courtType"/></td>
		<td>
			<select name="courtType" id="courtType">
			<c:forEach var="ft" items="${courtMap}">
				<c:choose >
					
					<c:when test="${ft.key==court.courtType}">
						<option value="<c:out value="${ft.key}"/>" selected><c:out value="${ft.value}"/></option>
					</c:when>
					<c:otherwise>
						<option value="<c:out value="${ft.key}"/>"><c:out value="${ft.value}"/></option>
					</c:otherwise>
				</c:choose>
				
			</c:forEach>
			</select>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="Address"/></td>
		<td>
			<textarea id="address" maxLength="300" des="<fmt:message key="Address"/>" name="address" rows="2" class="fiveoo"><c:out value="${court.courtAddress}"/></textarea>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="cityName"/></td>
		<td>
			<input type="text" id="city" maxLength="30" des="<fmt:message key="city"/>" name="city" value='<c:out value="${court.city}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="CityRegion"/></td>
		<td>
			<input type="text" id="district" maxLength="30" des="<fmt:message key="CityRegion"/>" name="district" value='<c:out value="${court.district}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="lawsuit.justice"/></td>
		<td>
			<input type="text" id="justice" maxLength="45" des="<fmt:message key="lawsuit.justice"/>" name="justice" value='<c:out value="${court.justice}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td ><fmt:message key="lawsuit.judgesType"/></td>
		<td>
			<select name="judgesType" id="judgesType">
			<c:forEach var="ft" items="${judgesTypeMap}">
				<c:choose >
					
					<c:when test="${ft.key==court.judgesType}">
						<option value="<c:out value="${ft.key}"/>" selected><c:out value="${ft.value}"/></option>
					</c:when>
					<c:otherwise>
						<option value="<c:out value="${ft.key}"/>"><c:out value="${ft.value}"/></option>
					</c:otherwise>
				</c:choose>			
			</c:forEach>
			</select>
		</td>
	</tr>
		
	<tr class="tableContent">
		<td><fmt:message key="lawsuit.clerkName"/></td>
		<td>
			<input type="text" id="clerkName" maxLength="45" des="<fmt:message key="lawsuit.clerkName"/>" name="clerkName" value='<c:out value="${court.clerkName}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="telphoneNo"/></td>
		<td>
			<input type="text" id="phone" maxLength="24" des="<fmt:message key="Phone"/>" name="phone" value='<c:out value="${court.phone}"/>'/>
		</td>
	</tr>
	<tr class="tableContent">
		<td><fmt:message key="memo"/></td>
		<td>
			<textarea id="memo" maxLength="500" des="<fmt:message key="memo"/>" name="memo" rows="15" class="fiveoo"><c:out value="${court.memo}"/></textarea>
		</td>
	</tr>
	
</table>
</form>

<script>
  jQuery(document).ready(function() {    
     var t = "<c:out value="${type}"/>";
     if(t=="saved"){
     	parent.closeDialog();
     }
  });
</script>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>