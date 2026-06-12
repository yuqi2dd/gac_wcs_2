<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
	<head>
		<title>Workbench Collection System Home</title>
		<%@ include file="/basepage/header.jsp"%>
		<link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css"
			type="text/css" />
		<script type="text/javascript"
			src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
		<script language="javascript">


var params1 = "&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random();
var params = "&contractId=<c:out value='${contractId}'/>&taskId=<c:out value='${taskId}'/>&caseId=<c:out value='${caseId}'/>";


function getReturnData(rDiag){
	var role=$('#role').val();
	var roleDsc=$("#role").find("option:selected").text();
	var name=$('#name').val();
	var phoneType=$('#phoneType').val();
	var phoneTypeDsc=$("#phoneType").find("option:selected").text();
	
	var areaNo=$('#areaNo').val();
	var telphoneNo=$('#telphoneNo').val();
	var otherPhoneNo=$('#otherPhoneNo').val();
	var isValid=$('#isValid').val();
	var countryNo=$('#countryNo').val();
	var url="";
	
	document.getElementById("roleDsc").value=roleDsc;
	document.getElementById("phoneTypeDsc").value=phoneTypeDsc;
	
	if(name==null||name==""){
		alert("<fmt:message key="alertBpNameNull"/>");
	} else {		
		submitform();
		//parent.showDialog(window,800,450,"<fmt:message key="CMSCustomerInfo"/>","base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoView"+params1);
	}
	
	rDiag.type="SUBMIT";
}



function roleSelectChanged(){
	    var index = window.form1.role.selectedIndex;
	    var text = window.form1.role.options[index].value;
	    
	    if((text=="00004") || (text=="00005")||(text=="00000")){
	       window.form1.name.value="";
	       document.getElementById("bpNameDiv").style.display ="block"; 
	    }
	    else {
	      window.form1.name.value="<c:out value="${bpName}"/>"
	      document.getElementById("bpNameDiv").style.display ="none"; 
	    }
	}

function submitform()
{
	var rules = {
 				  formName:'form1',
				  role:{minLength: 1,maxLength:10,type:"id"},
				  name:{minLength:0,maxLength:255,type:"string"},
				  phoneType:{minLength:1,maxLength:20,type:"string"},
				  areaNo:{maxLength:10,type:"string"},
				  otherPhoneNo:{maxLength:20,type:"string"},
				  telphoneNo:{minLength:1,maxLength:20,type:"int"}
		};

		validateForm(rules,"","");
}
</script>
	</head>

	<body>
		<form name="form1" id="form1"
			action="<%=basePath%>base/customerInfo/customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoAddSave"
			method="post">
			<input type="hidden" name="caseId" value="<c:out value="${caseId}"/>" />
			<input type="hidden" name="taskId" value="<c:out value="${taskId}"/>" />
			<input type="hidden" name="currStage"
				value="<c:out value="${caseType.caseTypeNameCn}"/>" />
			<input type="hidden"  name="contractId" value="<c:out value="${contractId}"/>"/>
			<input type="hidden"  name="roleDsc" id="roleDsc" value=""/>
			<input type="hidden"  name="phoneTypeDsc" id="phoneTypeDsc" value=""/>
			<!-- BEGIN Category Title-->
			<div class="portlet-row">

				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<td>
								<fmt:message key="Role" />
							</td>
							<td>
								<select id="role" name="role" size="1"
									onchange="javascript:roleSelectChanged();">
									<option value=""></option>
									<c:forEach items="${roleList}" var="list">
										<c:if test="${list['selected']!=''}">
											<option selected="true" value="<c:out value="${list['id']}"/>"><c:out value="${list['value']}" /></option>
										</c:if>
										<c:if test="${list['selected']!='selected'}">
											<option value="<c:out value="${list['id']}"/>"><c:out value="${list['value']}" /></option>
										</c:if>
									</c:forEach>
								</select>
								<font color="red">*</font>
							</td>
						</tr>
						<tr id="bpNameDiv" style="display: none;">
							<td>
								<fmt:message key="name" />
							</td>
							<td>
								<input type="text" id="name" name="name"
									value="<c:out value="${bpName}"/>">
								<font color="red">*</font>
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="phoneType" />
							</td>
							<td>
								<select id="phoneType" name="phoneType" size="1">
									<option value=""></option>
									<c:forEach items="${phoneTypeList}" var="list">
										<c:if test="${list['selected']!=''}">
											<option selected="true"
												value="<c:out value="${list['id']}"/>">
												<c:out value="${list['value']}" />
											</option>
										</c:if>
										<c:if test="${list['selected']!='selected'}">
											<option value="<c:out value="${list['id']}"/>">
												<c:out value="${list['value']}" />
											</option>
										</c:if>
									</c:forEach>
								</select>
								<font color="red">*</font>
							</td>
						</tr>
						<%--<tr>
							<td>
								<fmt:message key="countryNo" />
							</td>
							<td>
								<input type="text" name="countryNo" id="countryNo" value="00086" /><font color="red">*</font>
							</td>
						</tr>--%>
						<input type="hidden" name="countryNo" id="countryNo" value="" />
						<tr>
							<td>
								<fmt:message key="areaNo" />
							</td>
							<td>
								<input type="text" name="areaNo" id="areaNo" />
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="telphoneNo" />
							</td>
							<td>
								<input type="text" name="telphoneNo" id="telphoneNo" />
								<font color="red">*</font>
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="phIp.phoneNum" />
							</td>
							<td>
								<input type="text" name="otherPhoneNo" id="otherPhoneNo" />
							</td>
						</tr>
						<tr>
							<td>
								<fmt:message key="isValid" />
							</td>
							<td>
								<select id="isValid" name="isValid" size="1">
									<option value=""></option>
									<c:forEach items="${validList}" var="list">
										<c:if test="${list['selected']!=''}">
											<option selected="true"
												value="<c:out value="${list['id']}"/>">
												<c:out value="${list['value']}" />
											</option>
										</c:if>
										<c:if test="${list['selected']!='selected'}">
											<option value="<c:out value="${list['id']}"/>">
												<c:out value="${list['value']}" />
											</option>
										</c:if>
									</c:forEach>
								</select>
							</td>
						</tr>
					</tbody>
					<tr>
					<td style="align: right;" colspan="2">
						<a class="btn blue"
								href="customerInfoAlter.jsp?objectName=CustomerInfo&objectEvent=CustomerInfoView&taskId=<c:out value="${taskId}"/>&caseId=<c:out value="${caseId}"/>&taskTypeId=<c:out value="${taskCategory.taskCategoryId}"/>&yy="+Math.random()><fmt:message
									key="returnBackPre" />
						</a>
					</td>
					</tr>
				</table>

			</div>
		</form>
		<script>
      jQuery(document).ready(function() {    
  
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         }
      });
    </script>
	</body>
</html>
