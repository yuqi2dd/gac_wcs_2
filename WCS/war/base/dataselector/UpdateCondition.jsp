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
    var CATEGORY_T = "<c:out value="${table.tableName}"/>:<fmt:message key="Edit"/>";
	var TABLE_NAME = "<c:out value="${table.tableName}"/>:<fmt:message key="Edit"/>";
	
function submitform()
{
	var reg = /\s+/g;
	var intReg = /^\d*$/;
	var dateReg = /^\d{4}-\d{1,2}-\d{1,2}$/;
	var timestampReg = /^\d{4}-\d{1,2}-\d{1,2}(\s{1}\d{1,2}:\d{1,2}:\d{1,2})$/;
	var decimalReg =  /^\d+(\.\d{0,2}){0,1}$/;
	var colList = document.getElementById("txtConditionCoumns").value;
	var cols = colList.substring(1).split(",");
	
	var count = 0;
	for(var i=0;i<cols.length;i++){
		var o = document.getElementById("txt_"+cols[i]);
		if(o.need == "true" && o.value.replace(reg,"")==""){
			alert("["+o.des +"]<fmt:message key="ob.notnull"/>");
			return false;
		}
		if(o.value.replace(reg,"")!= ""){
			count++;
			// edited by derek @2011-03-09
			var vars = o.value.split(",");
			var singleLen = o.singleLength;
			for(var j=0;j<vars.length;j++){
				if(singleLen!="" && vars[j].length>parseInt(singleLen)){
					alert("["+o.des +"]<fmt:message key="Error"/>");
					return false;
				}
				var regs = "";
				if(o.coltype=="Integer")
					regs = intReg;
				if(o.coltype=="Date")
					regs = dateReg;
				if(o.coltype=="Timestamp")
					regs = timestampReg;
				if(o.coltype=="BigDecimal")
					regs = decimalReg;
				if(regs != "" && vars[j].match(regs) == null){
					alert("["+o.des +"]<fmt:message key="Error"/>");
					return false;
				}
			}
			// end
		}
	}
	if(count>7){
		alert("<fmt:message key="ob.column2many"/>");
		return false;
	}
	var result = document.getElementById("txt_Result");
	if(result.value.replace(reg,"")==""){
		alert("["+result.des +"]<fmt:message key="ob.notnull"/>");
		return false;
	}
	showWait(true);
	document.form1.submit();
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

<form name="form1" action="<c:out value="ListCondition.jsp?objectName=DataSelector&objectEvent=UpdateCon&$ops=c"/>"  method="post" onsubmit="return Validator.Validate(this,2)">
<input id="token" type="hidden" name="token" value='<c:out value="${token}"/>'>
<input id="tableId" type="hidden" name="tableId" value='<c:out value="${table.tableId}"/>'>
<input id="rowId" type="hidden" name="rowId" value='<c:out value="${row.rowId}"/>'>
<input id="obType" type="hidden" name="obType" value='<c:out value="${table.tableType}"/>'>


		<table class="dataTable table-striped table-hover table-border">
			<c:set var="conList" value=""/>
       		<c:forEach var="def" items="${conDef}">
       		<c:set var="conList" value="${conList},${def.name}"/>
       		<tr class="tableContent">
				<td width="20%" class="tabletitle1"><c:out value="${def.des}"/></td>
				<td class="tdflow"><select name="op_<c:out value="${def.name}"/>">
				<c:forEach var="op" items="${def.operators}">
					<option <c:if test="${cols[def.columnName].columnOperator==op}">selected="true"</c:if> value="<c:out value="${op}"/>"><c:out value="${op}"/></option>
				</c:forEach>
				</select></td>
				<td class="tdflow">
				<c:choose>
			        <c:when test="${def.name eq 'RISK_LEVEL'}">
		        		<select name="txt_<c:out value="${def.name}"/>" id="txt_<c:out value="${def.name}"/>">
							<option value="1"  <c:if test="${cols[def.columnName].columnValue eq '1'}">selected="true"</c:if>>1级</option>
							<option value="2"  <c:if test="${cols[def.columnName].columnValue eq '2'}">selected="true"</c:if>>2级</option>
							<option value="3"  <c:if test="${cols[def.columnName].columnValue eq '3'}">selected="true"</c:if>>3级</option>
							<option value="4"  <c:if test="${cols[def.columnName].columnValue eq '4'}">selected="true"</c:if>>4级</option>
							<option value="5"  <c:if test="${cols[def.columnName].columnValue eq '5'}">selected="true"</c:if>>5级</option>
						</select>
			        </c:when>
			        <c:when test="${def.name eq 'LOW_RISK_FLAG'}">
		        		<select name="txt_<c:out value="${def.name}"/>" id="txt_<c:out value="${def.name}"/>">
		        		    <option value="" <c:if test="${cols[def.columnName].columnValue eq ''}">selected="true"</c:if>>-</option>
							<option value="Y" <c:if test="${cols[def.columnName].columnValue eq 'Y'}">selected="true"</c:if>>是</option>
							<option value="N" <c:if test="${cols[def.columnName].columnValue eq 'N'}">selected="true"</c:if>>否</option>
						</select>
			        </c:when>
			        <c:otherwise>
			        	<input type="text" maxlength="200" singleLength="<c:out value="${def.singleLength}"/>" des="<c:out value="${def.des}"/>" coltype="<c:out value="${def.type}"/>" need="<c:out value="${def.need}"/>" name="txt_<c:out value="${def.name}"/>" id="txt_<c:out value="${def.name}"/>" value="<c:out value="${cols[def.columnName].columnValue}"/>"/>
						<c:if test="${def.need}"><span style="color:red;font-size:18px;font-weight:bold;">*</span></c:if>
			        </c:otherwise>
        		</c:choose>
        		</td>
			</tr>
			</c:forEach>
			<tr class="tableContent" style="background-color:#E0E0B2">
				<td width="20%" class="tabletitle1" style="background-color:#E0E0B2"><fmt:message key="ob.selectorResult"/></td>
				<td class="tdflow" style="background-color:#E0E0B2">&nbsp;</td>
				<td class="tdflow">
				<select id="txt_Result" name="txt_Result">
					<c:if test="${table.tableType == '1003'}">
						<c:forEach var="result" items="${resultList}">
							 <option value="<c:out value="${result.contentTemplateId}"/>,<c:out value="${result.contentTemplateName}"/>" <c:if test="${result.contentTemplateId eq row.rowResult}">selected="true"</c:if>><c:out value="${result.contentTemplateName}"/></option>
						</c:forEach>
					</c:if>
					<c:if test="${table.tableType == '1002'}">
						<c:forEach var="result" items="${resultList}">
						   	 <option value="<c:out value="${result.templateCode}"/>,<c:out value="${result.templateName}"/>" <c:if test="${result.templateCode eq row.rowResult}">selected="true"</c:if>><c:out value="${result.templateName}"/></option>
						</c:forEach>
					</c:if>
				</select>
				</td>
			</tr>
		</table>
		
	
	<table width="100%" border="0" cellspacing="0" cellpadding="0">
		<tr> 
          <td width="14" ></td>
          <td align="right" >&nbsp;</td>
          <td width="26" align="right" ></td>
        </tr>

	</table>
  
<table align="right">
	<tr>		
		<td><input type="button" width="100" value="<fmt:message key="OK"/>" class="button" onclick="submitform()"/></td>
	 	<td><input type="button" value="<fmt:message key="Back"/>" onclick="history.go(-1)" class="button"/></td>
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