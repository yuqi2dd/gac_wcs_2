<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ page language="java" pageEncoding="GBK"%>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
 			var TABLE_NAME = "<fmt:message key="pbocQueryPBOC"/>";
function submitform()
{
	var applicationNumber=$('#applicationNumber').val();
	var lenderType=$('#lenderType').val();
	var customerName=$('#customerName').val();
	var idCardType=$('#idCardType').val();
	var idCardNo=$('#idCardNo').val();
	
	if(applicationNumber==null||applicationNumber==''||lenderType==null||lenderType==''||customerName==null||customerName==''||idCardType==null||idCardType==''||idCardNo==null||idCardNo==''){
		/*alert("输入信息不完整，请重新输入！");*/
		alert("<fmt:message key="alertMsg"/>");
	}else{
		 document.getElementById("query").disabled=true;
		form1.action=form1.action+"&applicationNumber="+applicationNumber+"&lenderType="+lenderType+"&customerName="+customerName+"&idCardType="+idCardType+"&idCardNo="+idCardNo;
		if( Validator.Validate(form1,2))
	     {
			url=encodeURI(form1.action); 
		    url=encodeURI(url); 
			form1.action=url;
	    	 form1.submit();
	     }
	}
}
$( 
  function() {
    document.getElementById("query").disabled=false;
    
    if('1'!='<c:out value="${returnInfo.returnCode}"/>'){
    	$('#UploadAttachment').hide();
    }else{
    	/* $('#UploadAttachment').show(); */
    	$('#UploadAttachment').hide();
    }
    
  }
 );
</script>
<div style="height:120px; width:100%;float:left;">
<form name="form1" action="./pbocInfoQuery.jsp?objectName=PbocQuery&objectEvent=View"  method="post" onsubmit="return Validator.Validate(this,2)">
		<div style="width:16%;float:left;" ><fmt:message key="applicationNumber"/>:</div> <div style="width:16%;float:left;"><input type="text" id="applicationNumber" name="applicationNumber" value="<c:out value="${applicationNumber}"/>"/><font color="red">*</font></div>	
		<div style="width:16%;float:left;"><fmt:message key="lenderType"/>:</div> 
		<div style="width:16%;float:left;">
		<select id="lenderType" name="lenderType" size="1" style="width:81%;">
		   <option value=""></option>
		   <c:forEach items="${roleList}" var="list">
		   				<c:if test="${list['selected']!=''}" >
		   					<option selected="true" value="<c:out value="${list['id']}"/>"  >
		   					<c:out value="${list['value']}" /></option>
						</c:if>
						<c:if test="${list['selected']!='selected'}" >
						<option  value="<c:out value="${list['id']}"/>"  >
	   					<c:out value="${list['value']}" /></option>
						</c:if>
			</c:forEach>
		 </select><font color="red">*</font>
		</div>
		<div style="width:16%;float:left;"><fmt:message key="customerName"/>:</div> <div style="width:16%;float:left;"><input type="text" id="customerName"  name="customerName" value="<c:out value="${customerName}"/>" maxlength="20" onblur="validInput_GbkAndChar(this)"/><font color="red">*</font></div>
		<div style="width:100%;float:left;height:15px;"></div>
		<div style="width:16%;float:left;"><fmt:message key="IDType"/>:</div>
		<div style="width:16%;float:left;">
		<select id="idCardType" name="idCardType" size="1" style="width:81%;">
		   <option value=""></option>
		   <c:forEach items="${idTypeList}" var="list">
		   		<c:if test="${list['selected']!=''}" >
		   			<option selected="true" value="<c:out value="${list['id']}"/>"  >
		   			<c:out value="${list['value']}" /></option>
		   			</c:if>
		   		<c:if test="${list['selected']!='selected'}" >
		   			<option  value="<c:out value="${list['id']}"/>"  >
		   			<c:out value="${list['value']}" /></option>
		   		</c:if>
					
			</c:forEach>
		 </select><font color="red">*</font>
		</div>
		<div style="width:16%;float:left;"><fmt:message key="IDNo."/>:</div> 
		<div style="width:16%;float:left;">
			<input type="text" id="idCardNo" name="idCardNo" value="<c:out value="${idCardNo}"/>" maxlength="18" onblur="validInput_CharAndNum(this)"/><font color="red">*</font>
		</div>
		<div style="width:100%;float:left;height:25px;"></div>
		<div style="width:100%;float:left;text-align:center;">
			<input id="query" type="button" width="100" value="<fmt:message key="Query"/>" class="button" onclick="submitform();"/>
			<input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/>
		</div>
</form>
</div>

<table class="dataTable table-striped table-hover">
	<thead class="flip-content">
		<tr>
	    	<th colspan="2"><fmt:message key="result"/></th>
		</tr>
	</thead>
	<tbody>
		<tr>
			<td><fmt:message key="PBOCreportPath"/></td>
			<td><a href="<c:out value="${returnInfo.pbocPath}"/>" title="<c:out value="${returnInfo.pbocPath}"/>"><c:out value="${returnInfo.pbocPath}"/></a></td>
		</tr>
		<tr>
			<td><fmt:message key="PBOCreportAddress"/></td>
			<td><a href="<c:out value="${returnInfo.pbocReportPath}"/>" title="<c:out value="${returnInfo.pbocReportPath}"/>"><c:out value="${returnInfo.pbocReportPath}"/></a></td>
		</tr>
		<tr>
			<td><fmt:message key="QueryType"/></td>
			<td><c:out value="${returnInfo.searchType}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="QueryDate"/></td>
			<td><c:out value="${returnInfo.searchDate}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="RreturnCode"/></td>
			<td><c:out value="${returnInfo.returnCode}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="RreturnInfo"/></td>
			<td><c:out value ="${returnInfo.returnMessage}"/></td>
		</tr>
		
		<tr>
			<td>
				<form id="formid" method="post" action="./pbocInfoQuery.jsp?objectName=PbocQuery&objectEvent=UploadAttachment">
					<input type="hidden"  name="applicationNumber" value="<c:out value="${applicationNumber}"/>">
					<input type="hidden"  name="pbocPath" value="<c:out value="${returnInfo.pbocPath}"/>">
					<input type="hidden"  name="pbocReportPath" value="<c:out value="${returnInfo.pbocReportPath}"/>">
				</form>
				<button class="button" id="UploadAttachment" name="UploadAttachment" onclick="javascript:if(confirm('confirm to upload?')){$('#UploadAttachment').attr('disabled','true');document.getElementById('formid').submit();}"><fmt:message key="UploadAttachment"/></button>
			</td>
		</tr>
		
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>