<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<style type="text/css">
.tdflow{}
.tdflow input{width:260px;}
.tdflow textarea{width:260px; height:100px;}
</style>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script language="javascript">
var CATEGORY_T = "<c:out value="${table.tableName}"/>:<fmt:message key="Add"/>";
var TABLE_NAME = "<c:out value="${table.tableName}"/>:<fmt:message key="Add"/>";

	function submitForm(){
		
		var rules = {
				  formName:'form1',
				  txt_OVERDUE_DD1:{minLength: 1,maxLength:3,type:"int"},
				  txt_OVERDUE_DD2:{minLength:1,maxLength: 3,type:"int"}
		  };
		validateForm(rules,"","");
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
</script>

<form name="form1" id="form1" action="<c:out value="ListCondition.jsp?objectName=DataSelector&objectEvent=AddCon&$ops=c"/>"  method="post">
<input id="token" type="hidden" name="token" value='<c:out value="${token}"/>'>
<input id="tableId" type="hidden" name="tableId" value='<c:out value="${table.tableId}"/>'>
<input id="obType" type="hidden" name="obType" value='<c:out value="${table.tableType}"/>'>

		<table class="dataTable table-striped table-hover table-border">
			<c:set var="conList" value=""/>
       		<c:forEach var="def" items="${conDef}">
       		<c:set var="conList" value="${conList},${def.name}"/>
       		<tr class="tableContent">
				<td width="20%" class="tabletitle1"><c:out value="${def.des}"/></td>
				<td class="tdflow"><select name="op_<c:out value="${def.name}"/>">
				<c:forEach var="op" items="${def.operators}">
					<option value="<c:out value="${op}"/>"><c:out value="${op}"/></option>
				</c:forEach>
				</select></td>
				<td class="tdflow">
				<c:choose>
			        <c:when test="${def.name eq 'RISK_LEVEL'}">
		        		<select name="txt_<c:out value="${def.name}"/>" id="txt_<c:out value="${def.name}"/>">
							<option value="1">1级</option>
							<option value="2">2级</option>
							<option value="3">3级</option>
							<option value="4">4级</option>
							<option value="5">5级</option>
							
						</select>
			        </c:when>
			        <c:when test="${def.name eq 'LOW_RISK_FLAG'}">
		        		<select name="txt_<c:out value="${def.name}"/>" id="txt_<c:out value="${def.name}"/>">
		        		    <option value="">-</option>
							<option value="Y">是</option>
							<option value="N">否</option>
						</select>
			        </c:when>
			        <c:otherwise>
			        	<input type="text" maxlength="200" singleLength="<c:out value="${def.singleLength}"/>" des="<c:out value="${def.des}"/>" coltype="<c:out value="${def.type}"/>" need="<c:out value="${def.need}"/>" name="txt_<c:out value="${def.name}"/>" id="txt_<c:out value="${def.name}"/>"/>
						<c:if test="${def.need}"><span style="color:red;font-size:18px;font-weight:bold;">*</span></c:if>
			        </c:otherwise>
        		</c:choose>
        		</td>
			</tr>
			</c:forEach>
			<tr class="tableContent" style="background-color:#E0E0B2">
				<td width="20%" class="tabletitle1"><fmt:message key="selectorResult" /></td>
				<td class="tdflow">&nbsp;</td>
				<td class="tdflow">
				<select id="txt_Result" name="txt_Result">
					<c:if test="${table.tableType == '1003'}">
						<c:forEach var="result" items="${resultList}">
							<option value="<c:out value="${result.contentTemplateId}"/>,<c:out value="${result.contentTemplateName}"/>"><c:out value="${result.contentTemplateName}"/></option>
						</c:forEach>
					</c:if>
					<c:if test="${table.tableType == '1002'}">
						<c:forEach var="result" items="${resultList}">
							<option value="<c:out value="${result.templateCode}"/>,<c:out value="${result.templateName}"/>"><c:out value="${result.templateName}"/></option>
						</c:forEach>
					</c:if>
				</select></td>
			</tr>
		</table>
	
<table align="right">
	<tr>		
		<td><input type="button" onclick="submitForm()" width="100" value="<fmt:message key="Add"/>"/></td>
	 	<td><input type="button" value="<fmt:message key="Back"/>" onclick="history.go(-1)"/></td>
	</tr>
</table>
</form>
<input type="hidden" id="txtConditionCoumns" value="<c:out value="${conList}"/>"/>
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="300" height="400" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table>
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>