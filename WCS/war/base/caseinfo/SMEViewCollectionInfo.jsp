<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<!-- 引入水印功能 -->
	<%@include file="/basepage/module/watermark.jsp" %>
	<!-- 引入脱敏小眼睛悬浮组件 -->
	<%@include file="/basepage/module/desensitization_eye.jsp" %>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<script type="text/javascript">
 function strlen(str) {  
  var len = 0;
    for (var i=0; i<str.length; i++) { 
     var c = str.charCodeAt(i); 
    //单字节加1 
     if ((c >= 0x0001 && c <= 0x007e) || (0xff60<=c && c<=0xff9f)) { 
       len++; 
     } 
     else { 
      len+=2; 
     } 
    } 
    return len;
 
}
function saveTelMemo(contractId,telNbr){
	var memo = document.getElementById('input_'+telNbr).value;
 	if(strlen(memo)>20){
 	 	alert('只能输入10位字符或20位英文字符');
 	 	return;
 	 }
 	memo = encodeURI(memo);   
 	memo = encodeURI(memo);
	var url = "<%=basePath%>base/ajaxpage.jsp?objectName=Case&objectEvent=SaveTelMemo&contractId="
				+ contractId + "&telNbr=" + telNbr + "&memo=" + memo;
		//showWait(true);
		$.get(url, function(result) {
			alert(result);
			//	showWait(false);
			//	location.reload(true);
		});
	}

	function viewRelatedContract(caseId) {

		parent.parent
				.showDialog(
						window,
						600,
						400,
						'<fmt:message key="viewRelatedContract" />',
						"base/contractquery/SMErelatedContractList.jsp?objectName=SMEContractQuery&objectEvent=QueryRelatedContract&caseId="
								+ caseId);

	}
	
	
	function makeSoftPhone(phoneNm) {

		//若是新打开的窗口，案件查询、合同查询
		if (window.parent.opener != undefined && window.parent.opener != null) {
			window.parent.opener.callPhone(phoneNm,
					'<c:out value="${taskCategoryId}" />');
		} else {
			window.parent.parent.callPhone(phoneNm,
					'<c:out value="${taskCategoryId}" />');
		}

	}
	function reloadInfo(contract){
		var url = "<%=basePath%>base/caseinfo/SMEajaxViewCollectionInfo.jsp?objectName=SMECase&objectEvent=ViewCaseInfo&caseId=<c:out value="${caseId}"/>";
		var data = {contractId:contract.CONTRACT_ID,contractNo:contract.CONTRACT_NO};
		$.ajax({
			  type: 'get',
			  url: url,
			  data: data,
			  //async:false,
			  timeout:60000,
			  success: function(result){
				  //alert(result);
				  $("#formContent").hide().html(result).slideDown("slow");
		      }
		});
	}
	
	function SetCwinHeight(iframeid){
		try{
			var iframe = document.getElementById(iframeid);
			var bHeight = iframe.contentWindow.document.body.clientHeight;
			var dHeight = iframe.contentWindow.document.documentElement.scrollHeight;
			var height = 0;
			if(iframeid != "cdmsFrm"){
				height = Math.min(bHeight,dHeight);
			}else{
				height = Math.max(bHeight,dHeight);
			}
			iframe.height = height;
		}catch(e){
		}
	}
</script>
<body>
	<style type="text/css">
.AutoNewline {
	Word-break: break-all; /*必须*/
	width: 700px; /*这里是设置多宽就进行换行 */
}
.omitView{
	width: 150px;
	overflow: hidden;
	text-overflow : ellipsis;
	white-space: nowrap;
}
</style>

	<div class="page-content"
		style="padding:0px;width:100%;height:100%;/*line-height:100px;*/overflow:auto;overflow-x:hidden;">
		
		<!-- 案件并行状态 -->
		<c:set var="Parallel" value="${isCaseView}" />
		<c:if test="${Parallel != 'Y'}">
			<!-- BEGIN portlet Case parallel status-->
			<div class="portlet colors">
				<!-- BEGIN Category Title-->
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span id="table_title"><fmt:message
								key="CaseParallelStatus" /> </span>
					</div>
				</div>
				<!-- END Category Title-->
				<div class="portlet-row">
					<table class="dataTable table-striped table-hover table-border">
						<c:if test="${parallelCount==0 }">
							<tbody>
								<tr>
									<td colspan="3"><fmt:message key="noParallelTask" /></td>
								</tr>
							</tbody>
						</c:if>
						<c:if test="${parallelCount!=0 }">
							<thead>
								<tr>
									<th width=10%><fmt:message key="taskCategoryNameCn" /></th>
									<th width=10%><fmt:message key="PositionName" /></th>
									<th width=15%><fmt:message key="UserID" /></th>
								</tr>
							</thead>
							<tbody>

								<c:forEach var="task" items="${taskList}" varStatus="vt">
									<tr>
										<td><c:out value="${task.taskCategory}" /></td>
										<td><c:out value="${task.position}" /></td>
										<td><c:out value="${task.userid}" /></td>
									</tr>
								</c:forEach>
							</tbody>
						</c:if>
					</table>
				</div>
			</div>
			<!-- end portlet Case parallel status-->
		</c:if>

		<!-- 借款人信息 -->
		<div class="portlet colors">
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span id="table_title">借款人信息</span>
				</div>
			</div>
			<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<tr>
					<td width=5%>名称</td>
					<td width=5%><c:out value="${bcompanyAddress[0].company_name_chinese}" /></td>
					<td width=5%>职业</td>
					<td width=5%><div class="omitView" title="<c:out value="${bcompanyAddress[0].industry_type}" />"><c:out value="${bcompanyAddress[0].industry_type}" /></div></td>
					<td width=5%>成立于</td>
					<td width=5%><fmt:formatDate value="${bcompanyAddress[0].establishied_in}" pattern="yyyy-MM-dd"/>
					<td width=5%>母公司</td>
					<td width=5% >
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="name"
							  data-enable-toggle="true">
                                    <c:out value="${bcompanyAddress[0].parent_company}" />
                        </span>
					</td>
					
				</tr>
					<td width=5%>注册号</td>
					<td width=5%><c:out value="${bcompanyAddress[0].registration_no}" /></td>
					<td width=5%>营业执照到期日</td>
					<td width=5%><fmt:formatDate value="${bcompanyAddress[0].business_licence_exp_date}" pattern="yyyy-MM-dd"/></td>
					<td width=5%>法人证件号码</td>
					<td width=5%>
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="idCard"
							  data-enable-toggle="true">
                                    <c:out value="${bcompanyAddress[0].representative_id_card}" />
                        </span>
					</td>
					<td width=5%>法人姓名</td>
					<td width=5% >
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="name"
							  data-enable-toggle="true">
                                    <c:out value="${bcompanyAddress[0].representative_name}" />
                        </span>
					</td>
				<tr>
				</tr>
				
				<tr>
					<td width=5%>省份</td>
					<td width=5%><c:out value="${bcompanyAddress[0].province}" /></td>
					<td width=5%>城市</td>
					<td width=5%><c:out value="${bcompanyAddress[0].city}" /></td>
					<td width=5%>财产类型</td>
					<td width=5% colspan="3"><c:out value="${bcompanyAddress[0].property_type}" /></td>
				
				</tr>
				<tr>
					<td width=5%>地址</td>
					<td width=5%  colspan="7">
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="address"
							  data-enable-toggle="true">
                                    <c:out value="${bcompanyAddress[0].address}" />
                        </span>
					</td>
					
				</tr>
				<c:forEach var="row" items="${bPhones}">
							<tr>
								<td  ><c:out
										value="${row['phone_type']}" /></td>
								<td  colspan="7">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="phone"
										  data-enable-toggle="true">
                                    	<c:out value="${row['phone_number']}" />
                        			</span>
								</td>
								
							</tr>
				</c:forEach>
			</table>
			<!-- 借款人电话 -->
			<table class="dataTable table-striped table-hover table-border">
					 
				<tbody>
					<c:if test="${not empty bcompanyAddress[0].shareholder_name1&&not empty  bcompanyAddress[0].shareholder_percentage1&&not empty bcompanyAddress[0].shareholder_id_card_no1&&not empty bcompanyAddress[0].shareholder_id_card_date1}">
					<tr>
						<td width=5%>股东1 名称</td>
						<td width=20%><c:out value="${bcompanyAddress[0].shareholder_name1}" /></td>
						<td width=5%>持股比例</td>
						<td width=5%><c:out value="${bcompanyAddress[0].shareholder_percentage1}" /></td>
						<td width=3%><div class="omitView" title="证件号码">证件号码</div></td>
						<td width=8%><c:out value="${bcompanyAddress[0].shareholder_id_card_no1}" /></td>
						<td width=3%><div class="omitView" title="证件到期日">证件到期日</div></td>
						<td width=5%><fmt:formatDate value="${bcompanyAddress[0].shareholder_id_card_date1}" pattern="yyyy-MM-dd"/></td>
					
						</tr>
				</c:if>
				<c:if test="${not empty bcompanyAddress[0].shareholder_name2&&not empty  bcompanyAddress[0].shareholder_percentage2&&not empty bcompanyAddress[0].shareholder_id_card_no2&&not empty bcompanyAddress[0].shareholder_id_card_date2}">
					<tr>
					<td width=5%>股东2 名称</td>
					<td width=20%><c:out value="${bcompanyAddress[0].shareholder_name2}" /></td>
					<td width=5%>持股比例</td>
					<td width=5%><c:out value="${bcompanyAddress[0].shareholder_percentage2}" /></td>
					<td width=3%><div class="omitView" title="证件号码">证件号码</div></td>
					<td width=8%><c:out value="${bcompanyAddress[0].shareholder_id_card_no2}" /></td>
					<td width=3%><div class="omitView" title="证件到期日">证件到期日</div></td>
					<td width=5%><fmt:formatDate value="${bcompanyAddress[0].shareholder_id_card_date2}" pattern="yyyy-MM-dd"/></td>
					</tr>
				</c:if>
				<c:if test="${not empty bcompanyAddress[0].shareholder_name3&&not empty  bcompanyAddress[0].shareholder_percentage3&&not empty bcompanyAddress[0].shareholder_id_card_no3&&not empty bcompanyAddress[0].shareholder_id_card_date3}">
					<tr>
					<td width=5%>股东3 名称</td>
					<td width=20%><c:out value="${bcompanyAddress[0].shareholder_name3}" /></td>
					<td width=5%>持股比例</td>
					<td width=5%><c:out value="${bcompanyAddress[0].shareholder_percentage3}" /></td>
					<td width=3%><div class="omitView" title="证件号码">证件号码</div></td>
					<td width=8%><c:out value="${bcompanyAddress[0].shareholder_id_card_no3}" /></td>
					<td width=3%><div class="omitView" title="证件到期日"> 证件到期日</div></td>
					<td width=5%><fmt:formatDate value="${bcompanyAddress[0].shareholder_id_card_date3}" pattern="yyyy-MM-dd"/></td>
				</tr>
				</c:if>
				
					</tbody>
				</table>
				<!-- 借款人银行 
				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th style="text-align: center;" width=5%>银行</th>
							<th style="text-align: center;" width=5%>帐户名称</th>
							<th style="text-align: center;" width=5%>帐户类型</th>
							<th style="text-align: center;" width=5%>帐户号码</th>
							<th style="text-align: center;" width=5%>Direct Debit</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="row" items="${bBanks}">
							<tr>
								<td style="text-align: center;"><c:out
										value="${row['bank_name']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['account_name']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['account_type']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['account_number']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['direct_debit']}" /></td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				-->
				<c:if test="${not empty bAccountants}">
				<!-- 借款人会计师 -->
				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th style="text-align: center;" width=5%>会计师</th>
							<th style="text-align: center;" width=5%>电话</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="row" items="${bAccountants}">
							<tr>
								<td style="text-align: center;"><c:out
										value="${row['accountant_name']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['phone']}" /></td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
				</c:if>
				<!-- 借款人紧急联系人 -->
				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th style="text-align: center;" width=5%>紧急联系人</th> 
							<th style="text-align: center;" width=5%>关系</th>
							<th style="text-align: center;" width=5%>手机</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="row" items="${bPersonnals}">
							<tr>
								<td style="text-align: center;">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="name"
										  data-enable-toggle="true">
                                   		<c:out value="${row['name']}" />
                        			</span>
								</td>
								<td style="text-align: center;"><c:out
										value="${row['relationship']}" /></td>
								<td style="text-align: center;">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="phone"
										  data-enable-toggle="true">
                                   		<c:out value="${row['mobile']}" />
                        			</span>
								</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</div>
		</div>
			
		<!-- 担保人信息 -->
		<div class="portlet colors">
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span>个人共借人保人信息</span>
				</div>
			</div>
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th style="text-align: center;" width=5%>姓名</th>
							<th style="text-align: center;" width=5%>类型</th>
							<th style="text-align: center;" width=5%>出生日期</th>
							<th style="text-align: center;" width=5%>关系</th>
							<th style="text-align: center;" width=5%>性别</th>
							<th style="text-align: center;" width=5%>证件类型</th>
							<th style="text-align: center;" width=5%>证件号</th>
							
							<th style="text-align: center;" width=5%><div class="omitView" title="证件有效期（/年/月/日）">证件有效期（/年/月/日）</div></th>
							<th style="text-align: center;" width=5%>长期身份证</th>
							<th style="text-align: center;" width=5%>房产信息</th>
							<th style="text-align: center;" width=5%>职业类型</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="row" items="${gIndividuals}">
							<c:set var="gId" value="${row['id']}" />
							<tr>
								<td style="text-align: center;" rowspan="<c:out value="${gSize[gId]+5}"/>" >
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="name"
										  data-enable-toggle="true">
                                   		<c:out value="${row['name_chinese']}" />
                        			</span>
								</td>
								<td style="text-align: center;" rowspan="<c:out value="${gSize[gId]+5}"/>" >
									<c:choose>
									<c:when test="${row['ttype']=='C'}">共借人</c:when>
									<c:otherwise>担保人</c:otherwise>
						</c:choose>		

								</td>
								<td style="text-align: center;"><fmt:formatDate value="${row['date_of_birth']}" pattern="yyyy-MM-dd"/></td>
								<td style="text-align: center;"><c:out
										value="${row['relationship']}" /></td>
								<td style="text-align: center;">
									<c:choose>
										<c:when test="${row['gender']=='Female'}">女</c:when>
										<c:otherwise>男</c:otherwise>
									</c:choose>		
								</td>
								<td style="text-align: center;"><c:out
										value="${row['id_card_type']}" /></td>
								<td style="text-align: center;">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="idCard"
										  data-enable-toggle="true">
                                   		<c:out value="${row['id_number']}" />
                        			</span>
								</td>
								<td style="text-align: center;"><fmt:formatDate value="${row['id_card_expiry_date']}" pattern="yyyy-MM-dd"/></td>
								<td style="text-align: center;"><c:out
										value="${row['permanent_id_card']}" /></td>
								<td style="text-align: center;"><div class="omitView" title="<c:out value="${row['house_owner']}" />"><c:out
										value="${row['house_owner']}" /></div></td>
								<td style="text-align: center;"><c:out
										value="${row['occupation']}" /></td>
							</tr>
							<tr style="background-color: #F2F2F2;">
								<td style="text-align: center;" width=5%>省份</td>
								<td style="text-align: center;" width=5%>城市</td>
								<td style="text-align: center;" width=5% colspan="2">类型</td>
								<td colspan="5" width=5%>地址</td>
								
							</tr>
							<c:forEach var="grow" items="${gAddresssMap[gId]}">
							<tr>
								<td  style="text-align: center;" ><c:out
										value="${grow['province']}" /></td>
								<td  style="text-align: center;" ><c:out
										value="${grow['city']}" /></td>
								<td  style="text-align: center;" colspan="2" ><c:out
										value="${grow['property_type']}" /></td>
								<td    colspan="5" >
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="address"
										  data-enable-toggle="true">
                                   		<c:out value="${grow['address']}" />
                        			</span>
								</td>
								
							</tr>
							</c:forEach>
							<tr  style="background-color: #F2F2F2;">
							<td style="text-align: center;" colspan="2"  width=5%>电话类型</td>
							
							<td colspan="8" width=5%>电话</td>
							</tr>
							<c:forEach var="row" items="${gPhonesMap[gId]}">
							<tr >
								<td style="text-align: center;" colspan="2"><c:out
										value="${row['phone_type']}" /></td>
								<td   colspan="8"   >
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="phone"
										  data-enable-toggle="true">
                                   		<c:out value="${row['phone_number']}" />
                        			</span>
								</td>
								
							</tr>
							</c:forEach>
							<tr  style="background-color: #F2F2F2;">
							<td style="text-align: center;" width=5% colspan="2">公司</td>
							<td style="text-align: center;" width=5%>电话</td>
							<td style="text-align: center;" width=5%>职位</td>
							<td style="text-align: center;" width=5%>城市</td>
							<td width=5% colspan="4">地址</td>
							
							</tr>
							<c:forEach var="row" items="${gEmployersMap[gId]}">
							<tr>
								<td style="text-align: center;" colspan="2">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="name"
										  data-enable-toggle="true">
                                   		<c:out value="${row['company_name']}" />
                        			</span>
								</td>
								<td style="text-align: center;">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="phone"
										  data-enable-toggle="true">
                                   		<c:out value="${row['phone_number']}" />
                        			</span>
								</td>
								<td style="text-align: center;"><c:out
										value="${row['position']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['city']}" /></td>
								<td  colspan="4">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="address"
										  data-enable-toggle="true">
                                   		<c:out value="${row['address']}" />
                        			</span>
								</td>
								
								
							</tr>
							</c:forEach>
						<tr  style="background-color: #F2F2F2;">
							<td style="text-align: center;" width=5% colspan="2">紧急联系人</td>
							<td style="text-align: center;" width=5% colspan="2">关系</td>
							<td width=5% colspan="5">手机</td>
						</tr>
						<c:forEach var="row" items="${gPersonnalsMap[gId]}">
							<tr>
								<td style="text-align: center;" colspan="2">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="name"
										  data-enable-toggle="true">
                                   		<c:out value="${row['name']}" />
                        			</span>
								</td>
								<td style="text-align: center;" colspan="2"><c:out
										value="${row['relationship']}" /></td>
								<td colspan="5">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="phone"
										  data-enable-toggle="true">
                                   		<c:out value="${row['mobile']}" />
                        			</span>
								</td>
							</tr>
						</c:forEach>
						</c:forEach>
					</tbody>
				</table>
			
			</div>
		</div>
		<div class="portlet colors">
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span>公司担共借人保人信息</span>
				</div>
			</div>
			<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
			   <thead>
				<tr>
					<th style="text-align: center;" width=5%>名称</th>
					<th style="text-align: center;" width=5%>类型</th>
					<th colspan="4"></th>
				</tr>
			   </thead>
				<c:forEach var="row" items="${compList}">
					<c:set var="gId" value="${row['id']}" />
				<tr>
					<td style="text-align: center;" rowspan="<c:out value="${gcSize[gId]+4}"/>"   ><c:out value="${row['name']}" /></td>
					<td style="text-align: center;"   rowspan="<c:out value="${gcSize[gId]+4}"/>" >
						<c:choose>
							<c:when test="${row['ttype']=='C'}">共借人</c:when>
							<c:otherwise>担保人</c:otherwise>
						</c:choose>		
					</td>
				</tr>
				
				<tr style="background-color: #F2F2F2;">
					<td style="text-align: center;" width=5%>省份</td>
					<td style="text-align: center;" width=5%>城市</td>
					<td style="text-align: center;" width=6% >类型</td>
					<td  >地址</td>
				</tr>
				<c:forEach var="grow" items="${gAddresssMap[gId]}">
				<tr>
					<td  style="text-align: center;" ><c:out
										value="${grow['province']}" /></td>
					<td  style="text-align: center;" ><c:out
										value="${grow['city']}" /></td>
					<td  style="text-align: center;"  ><c:out
										value="${grow['property_type']}" /></td>
					<td  >
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="address"
							  data-enable-toggle="true">
                              <c:out value="${grow['address']}" />
                        </span>
					</td>
								
				</tr>
				</c:forEach>
				<tr  style="background-color: #F2F2F2;">
					<td style="text-align: center;"  colspan="2"  width=5%>电话类型</td>
							
					<td width=5% colspan="2" >电话</td>
				</tr>
				<c:forEach var="row" items="${gPhonesMap[gId]}">
				<tr >
					<td style="text-align: center;" colspan="2" ><c:out
										value="${row['phone_type']}" /></td>
					<td  colspan="2" >
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="phone"
							  data-enable-toggle="true">
                              <c:out value="${row['phone_number']}" />
                        </span>
					</td>
				 </tr>
				 </c:forEach>
				 <tr  style="background-color: #F2F2F2;">
							<td style="text-align: center;" width=5%  >紧急联系人</td>
							<td style="text-align: center;" width=5% colspan="2"  >关系</td>
							<td width=35%  >手机</td>
		   		 </tr>
				 <c:forEach var="row" items="${gPersonnalsMap[gId]}">
							<tr>
								<td style="text-align: center;"  ><c:out
										value="${row['name']}" /></td>
								<td style="text-align: center;" colspan="2" ><c:out
										value="${row['relationship']}" /></td>
								<td ><c:out
										value="${row['mobile']}" /></td>
							</tr>
				 </c:forEach>
				</c:forEach>
			</table>
			</div>
		</div>
		
		<!-- 客户基本信息 -->
		<!-- BEGIN portlet Customer contact info-->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span id="table_title"><fmt:message
							key="CustBasicInfo" /> </span>
				</div>
			</div>
			<!-- END Category Title-->
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<td width=5%>经销商</td>
							<td width=15%><c:out value="${objGeneral[0].dealer}" /></td>
							<td width=5%>展厅</td>
							<td width=15%><c:out value="${objGeneral[0].showroom}" /></td>
							<td width=10%>营销人员</td>
							<td width=10%><c:out value="${objGeneral[0].financial_advisor}" /></td>
							
						</tr>
						<tr>
							<td width=5%>申请类型</td>
							<td width=15%><c:out value="${objGeneral[0].app_type}" /></td>
							<td width=5%>省份</td>
							<td width=15%><c:out value="${objGeneral[0].province}" /></td>
							<td width=10%>城市</td>
							<td width=10%><c:out value="${objGeneral[0].city}" /></td>
						</tr>
					</tbody>
				</table>
			</div>
		</div>
		<!-- end portlet Customer contact info-->
		<!-- 资产和金融条款 -->
		<div class="portlet colors">
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span>资产和金融条款</span>
				</div>
			</div>
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th style="text-align: center;" width=5%>资产状况</th>
							<th style="text-align: center;" width=5%>制造商</th>
							<th style="text-align: center;" width=5%>车款</th>
							<th style="text-align: center;" width=5%>车辆识别号</th>
							<%--<th style="text-align: center;" width=5%>产品组</th>--%>
							<th style="text-align: center;" width=5%>产品类型</th>
							<th style="text-align: center;" width=5%>还款期（月）</th>
							<th style="text-align: center;" width=5%>合同价格</th>
							<th style="text-align: center;" width=5%>首付款%</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="row" items="${assetFinancialTerms}">
							<tr>
								<td style="text-align: center;"><c:out
										value="${row['asset_condition']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['make_manufacturer']}" /></td>
								<td style="text-align: center;"><div class="omitView" title="<c:out value="${row['model']}" />"><c:out
										value="${row['model']}" /></div></td>
								<td style="text-align: center;"><c:out
										value="${row['vin_number']}" /></td>
								<%--<td style="text-align: center;"><c:out
										value="${row['product_group']}" /></td>--%>
								<td style="text-align: center;"><div class="omitView" title="<c:out value="${row['product_type']}" />"><c:out
										value="${row['product_type']}" /></div></td>
								<td style="text-align: center;"><c:out
										value="${row['term_month']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['vehicle_price']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['down_payment_pct']}" /></td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</div>
		</div>
		<!-- 逾期汇总信息 -->
		<!-- BEGIN portlet Overdue Summary info-->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span id="table_title"><fmt:message
							key="OverdueSummaryInfo" /> </span>
				</div>
			</div>
			<!-- END Category Title-->
			<div class="portlet-row">

				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<!-- 最长逾期天数 -->
							<td width=10%><fmt:message key="MaxOverdueDd" /></td>
							<td name="MaxOverdueDd" width=10%>
								<c:if
										test="${caseMain.displayFlag=='Y' }">
										<c:out value="${caseMain.overdueDD}" />
									</c:if> <c:if test="${caseMain.displayFlag!='Y' }">0</c:if>
							</td>
							<td width=10%></td>
							<td width=10%></td>
							<td width=10%></td>
							<td width=10%></td>
							<td width=10%></td>
							<td width=10%></td>
						</tr>
						<tr>
							<!-- 逾期应收总计 -->
							<td><fmt:message key="TotalODAmt" /></td>
							<td name="TotalODAmt">
								<c:if
										test="${caseMain.writeOffFlag == 'Y'}">
										<c:out value="${caseMain.totalOdAmt}" />（<fmt:message
											key="hasWriteOff" />）
									</c:if> <c:if test="${caseMain.writeOffFlag != 'Y'}">
														<c:if
															test="${caseMain.requestStatusCde == '24'||caseMain.requestStatusCde == '25'}">
									0
									</c:if>
									</c:if> <c:if
										test="${caseMain.writeOffFlag != 'Y'&&caseMain.requestStatusCde != '25'&&caseMain.requestStatusCde != '24'}">
										<c:out value="${caseMain.totalOdAmt}" />
									</c:if>
							</td>
							<!-- 逾期本金总计 -->
							<td><fmt:message key="ODPricipalAmt" /></td>
							<td name="ODPricipalAmt">
								<c:if
										test="${caseMain.writeOffFlag == 'Y'}">
										<c:out value="${caseMain.odPricipalAmt}" />（<fmt:message
											key="hasWriteOff" />）
									</c:if> <c:if test="${caseMain.writeOffFlag != 'Y'}">
														<c:if
															test="${caseMain.requestStatusCde == '24'||caseMain.requestStatusCde == '25'}">
									0
									</c:if>
									</c:if> <c:if
										test="${caseMain.writeOffFlag != 'Y'&&caseMain.requestStatusCde != '25'&&caseMain.requestStatusCde != '24'}">
										<c:out value="${caseMain.odPricipalAmt}" />
									</c:if>
							
							</td>
							<!-- 到期利息总计 -->
							<td><fmt:message key="ODInterestAmt" /></td>
							<td name="ODInterestAmt">
								<c:if
										test="${caseMain.writeOffFlag == 'Y'}">
										<c:out value="${caseMain.odInterestAmt}" />（<fmt:message
											key="hasWriteOff" />）
										</c:if> <c:if test="${caseMain.writeOffFlag != 'Y'}">
															<c:if
																test="${caseMain.requestStatusCde == '24'||caseMain.requestStatusCde == '25'}">
										0
										</c:if>
									</c:if> <c:if
										test="${caseMain.writeOffFlag != 'Y'&&caseMain.requestStatusCde != '25'&&caseMain.requestStatusCde != '24'}">
										<c:out value="${caseMain.odInterestAmt}" />
									</c:if>
							</td>
							<!-- 逾期月还款总额 -->
							<td><fmt:message key="TotalRentalPay" /></td>
							<td name="TotalRentalPay">
								<c:if test="${caseMain.writeOffFlag == 'Y'}">
									<c:out value="${caseMain.rentalTotalOdAmt}" />（<fmt:message
										key="hasWriteOff" />）
										</c:if> <c:if test="${caseMain.writeOffFlag != 'Y'}">
														<c:if
															test="${caseMain.requestStatusCde == '24'||caseMain.requestStatusCde == '25'}">
										0
										</c:if>
													</c:if> 
													<c:if test="${caseMain.writeOffFlag != 'Y'&&caseMain.requestStatusCde != '25'&&caseMain.requestStatusCde != '24'}">
									<c:out value="${caseMain.rentalTotalOdAmt}" />
								</c:if></td>

						</tr>
						<tr>
							<!-- 总月还款金额 -->
							<td><fmt:message key="TotalRentalAmt" /></td>
							<td name="TotalRentalAmt"><c:out value="${Mapcurr.RENTAL_AMT}" /></td>
							<!-- 总未到期本金-->
							<td><fmt:message key="SumPrincipalOut" /></td>
							<td name="SumPrincipalOut">
							<c:if test="${caseMain.writeOffFlag == 'Y'}">
									<c:out value="${caseMain.unduePrincipalAmt}" />（<fmt:message
										key="hasWriteOff" />）
									</c:if> <c:if test="${caseMain.writeOffFlag != 'Y'}">
													<c:if
														test="${caseMain.requestStatusCde == '24'||caseMain.requestStatusCde == '25'}">
									0
									</c:if>
								</c:if> <c:if
									test="${caseMain.writeOffFlag != 'Y'&&caseMain.requestStatusCde != '25'&&caseMain.requestStatusCde != '24'}">
									<c:out value="${caseMain.unduePrincipalAmt}" />
								</c:if></td>
							<!-- 剩余本金总额 -->
							<td><fmt:message key="TotalPrincipalOut" /></td>
							<td name="TotalPrincipalOut">
								<c:if test="${caseMain.writeOffFlag == 'Y'}">
									<c:out value="${caseMain.residuePrincipalAmt}" />（<fmt:message
										key="hasWriteOff" />）
								</c:if> <c:if test="${caseMain.writeOffFlag != 'Y'}">
												<c:if
													test="${caseMain.requestStatusCde == '24'||caseMain.requestStatusCde == '25'}">
								0
								</c:if>
								</c:if> <c:if
									test="${caseMain.writeOffFlag != 'Y'&&caseMain.requestStatusCde != '25'&&caseMain.requestStatusCde != '24'}">
									<c:out value="${caseMain.residuePrincipalAmt}" />
								</c:if></td>
							<!-- 当天E.T结清金额 -->
							<td><fmt:message key="ETAmt" /></td>
							<td name="ETAmt">
								<c:if
										test="${caseMain.writeOffFlag == 'Y'}">
										<c:out value="${ETAmt}" />（<fmt:message key="hasWriteOff" />）
					</c:if> <c:if test="${caseMain.writeOffFlag != 'Y'}">
										<c:if
											test="${caseMain.requestStatusCde == '24'||caseMain.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseMain.writeOffFlag != 'Y'&&caseMain.requestStatusCde != '25'&&caseMain.requestStatusCde != '24'}">
										<c:out value="${ETAmt}" />
									</c:if>
							
							</td>
						</tr>
					</tbody>
				</table>
			</div>
		</div>
		<!-- end portlet Overdue Summary info -->
		<!-- 合同列表 -->
		<!-- BEGIN CONTRACT list info-->
		<div class="portlet colors" >
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span id="table_title"><fmt:message key="ContractList"/>  <a style="color:orange;">(逾期合同数：<c:out value="${notOverdue}" />)/(总合同数：<c:out value="${contractSum}" />)</a></span>
				</div>
			</div>
		<div style="width:100%">
			<IFRAME id="ContractListWin" name="ContractListWin" FRAMEBORDER=0
				SCROLLING=AUTO width="100%" height="100%" onload="Javascript:SetCwinHeight('ContractListWin')"
				SRC='<%=basePath%>base/contractquery/SMECaseInfoContractList.jsp?objectName=SMEContractQuery&objectEvent=QueryContractList&caseId=<c:out value="${caseId}"/>'>
			</IFRAME>
		</div>
		<!-- END CONTRACT list info-->
		<!-- ajax html strat -->
		<div id="formContent">
			<!-- 逾期基本信息 -->
			<!-- BEGIN portlet Overdue info-->
			<div class="portlet colors">
				<!-- BEGIN Category Title-->
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span id="table_title"><fmt:message
								key="OverdueInfo" /> </span>
					</div>
				</div>
				<!-- END Category Title-->
				<div class="portlet-row">

					<table class="dataTable table-striped table-hover table-border">
						<tbody>
							<tr>
								<td width=10%><fmt:message key="OverdueDate" /></td>
								<td width=10% name="overdueDate"><c:if
										test="${caseSum.displayFlag=='Y' }">
										<c:out value="${overdueDate}" />
									</c:if></td>
								<td width=10%><fmt:message key="OverdueDd" /></td>

								<td width=10% name="overdueDD"><c:if
										test="${caseSum.displayFlag=='Y' }">
										<c:out value="${caseSum.overdueDD}" />
									</c:if> <c:if test="${caseSum.displayFlag!='Y' }">0</c:if></td>
								<td width=10%><fmt:message key="CurTrmODDay" /></td>
								<td width=10% name="days"><c:if
										test="${caseSum.displayFlag=='Y' }">
										<c:out value="${days}" />
									</c:if> <c:if test="${caseSum.displayFlag!='Y' }">0</c:if></td>
								<td width=10%><fmt:message key="LastPayDate" /></td>
								<td width=10% name="lastPaidDate"><fmt:formatDate
										value="${caseSum.lastPaidDate}" pattern="yyyy-MM-dd" /></td>
								<td><fmt:message key="LastPayment" /></td>
								<td name="lastPaidAmt"><c:out
										value="${caseSum.lastPaidAmt}" /></td>
							</tr>
							<tr>
								<!-- 逾期应收款 -->
								<td><fmt:message key="TotalODAmt" /></td>
								<td class="tdRed" name="totalOdAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.totalOdAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.totalOdAmt}" />
									</c:if></td>
								<!-- 到期本金 -->
								<td><fmt:message key="ODPricipalAmt" /></td>
								<td name="odPricipalAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.odPricipalAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.odPricipalAmt}" />
									</c:if></td>
								<!-- 到期利息 -->
								<td><fmt:message key="ODInterestAmt" /></td>
								<td name="odInterestAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.odInterestAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.odInterestAmt}" />
									</c:if></td>
								<!-- 未偿工本费 -->
								<td><fmt:message key="ODChargeAmt" /></td>
								<td name="odCollFeeAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.odCollFeeAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.odCollFeeAmt}" />
									</c:if></td>
								<td><fmt:message key="ODPenaltyAmt" /></td>
								<td name="odPenaltyAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.odPenaltyAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.odPenaltyAmt}" />
									</c:if></td>





							</tr>
							<tr>
								<td width=10%><fmt:message key="RentalAmt" /></td>
								<td name="RentalAmt"><c:out value="${Mapcurr.RENTAL_AMT}" />
								</td>





								<!-- 逾期月还款总额 -->
								<td><fmt:message key="TotalRentalPay" /></td>
								<td name="rentalTotalOdAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.rentalTotalOdAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.rentalTotalOdAmt}" />
									</c:if></td>





								<!-- 未到期本金 -->
								<td><fmt:message key="PrincipalOut" /></td>
								<td name="unduePrincipalAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.unduePrincipalAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.unduePrincipalAmt}" />
									</c:if></td>
								<td><fmt:message key="TotalPrincipalOut" /></td>
								<td name="residuePrincipalAmt"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.residuePrincipalAmt}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${caseSum.residuePrincipalAmt}" />
									</c:if></td>

								<td><fmt:message key="preInterest" /></td>
								<td name="preInterest"><c:if
										test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${preInterest}" />（<fmt:message
											key="hasWriteOff" />）
					</c:if> <c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if
											test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
					0
					</c:if>
									</c:if> <c:if
										test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${preInterest}" />
									</c:if></td>





							</tr>

							<tr>
								<!-- 收车费用 -->
								<td><fmt:message key="RepossFee" /></td>
								<td name="respossFeeAmt">
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${caseSum.respossFeeAmt}" default="无" />（<fmt:message key="hasWriteOff" />）
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:out value="${caseSum.respossFeeAmt}" default="无" />
									</c:if>
								</td>
								<!-- 诉讼费 -->
								<td width=10%><fmt:message key="LitigationFee" /></td>
								<td width=10% name="litiFee">
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${litiFee}" default="无" />（<fmt:message key="hasWriteOff" />）
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:out value="${litiFee}" default="无" />
									</c:if>
								</td>
								<td><fmt:message key="unallocatedAmt" /></td>
								<td name="unallocatedAmt">
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${unallocatedAmt}" />（<fmt:message key="hasWriteOff" />）
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
											0
										</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${unallocatedAmt}" />
									</c:if>
								</td>
								<td><fmt:message key="otherFee" /></td>
								<td name="otherFee">
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${otherFee}" />（<fmt:message key="hasWriteOff" />）
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
											0
										</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${otherFee}" />
									</c:if>
								</td>
								<td><fmt:message key="ETAmt" /></td>
								<td name="ETAmt">
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${ETAmt}" />（<fmt:message key="hasWriteOff" />）
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
											0
										</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${ETAmt}" />
									</c:if>
								</td>
							</tr>
							<tr>
								<td><fmt:message key="eTCharge" /></td>
								<td name="eTCharge">
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
										<c:out value="${eTCharge}" />（<fmt:message key="hasWriteOff" />）
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
											0
										</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${eTCharge}" />
									</c:if>
								</td>
								<td><fmt:message key="EtChargeReference" /></td>
								<td name="EtChargeReference">
									<c:if test="${caseSum.writeOffFlag == 'Y'}">
									<c:out value="${EtChargeReference}" />（<fmt:message key="hasWriteOff" />）
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'}">
										<c:if test="${caseSum.requestStatusCde == '24'||caseSum.requestStatusCde == '25'}">
											0
										</c:if>
									</c:if>
									<c:if test="${caseSum.writeOffFlag != 'Y'&&caseSum.requestStatusCde != '25'&&caseSum.requestStatusCde != '24'}">
										<c:out value="${EtChargeReference}" />
									</c:if>
								</td>
								<td><fmt:message key="eTCharge" /></td>
								<td>
									<c:out value="${eTChargeRate}" />
								</td>
								<td><fmt:message key="EtChargeReference" /></td>
								<td>
									<c:out value="${eTChargeReferRate}" />
								</td>
							</tr>
						</tbody>
					</table>
				</div>
			</div>
			<!-- end portlet Overdue info -->

			<!-- 合同详细信息-->
			<div class="portlet colors">
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span><fmt:message
								key="contractDetail" /> </span>
					</div>
				</div>
				<div class="portlet-row">
					<table class="dataTable table-striped table-hover table-border">
						<tbody>
							<tr>

								<td class="tdTitle"><fmt:message key="GacContract.liveSts" />
								</td>
								<td name="requestStatusDsc"><c:out
										value="${caseSum.requestStatusDsc}" /></td>
								<td class="tdTitle"><fmt:message key="financialProductNme" />
								</td>
								<td name="financialProductNme"><c:out
										value="${caseSum.financialProductNme}" /></td>
								<td class="tdTitle">产品组</td>
								<td><c:out value="${caseSum.fpGroupNme}" /></td>
								<td class="tdTitle"><fmt:message key="contractCreationDte" />
								</td>
								<td name="contractCreationDte"><fmt:formatDate
										value="${caseMain.contract.contractCreationDte}"
										pattern="yyyy-MM-dd" /></td>
							</tr>
							<tr>
								<td class="tdTitle"><fmt:message key="ContrStart" /></td>
								<td name="contractStartDte"><fmt:formatDate
										value="${caseMain.contract.contractStartDte}"
										pattern="yyyy-MM-dd" /></td>
								<td class="tdTitle"><fmt:message key="ContrEnd" /></td>
								<td name="contractEndDte"><fmt:formatDate
										value="${caseMain.contract.contractEndDte}"
										pattern="yyyy-MM-dd" />
								</td>
								<td class="tdTitle"><fmt:message key="stateNme" /></td>
								<td name="stateNme"><c:out value="${caseSum.stateNme}" />
								</td>
								<td class="tdTitle"><fmt:message key="cityNme" /></td>
								<td colspan="3" name="cityNme"><c:out
										value="${caseSum.cityNme}" /></td>
							</tr>
							<tr>
								<td class="tdTitle"><fmt:message key="FinancedAmt" />
								</td>
								<td name="financedAmt"><c:out
										value="${caseSum.financedAmt}" /></td>
								<td class="tdTitle"><fmt:message key="rentalTerms" />
								</td>
								<td name="rentalTerms"><c:out
										value="${caseSum.rentalTerms}" /></td>
								<td class="tdTitle"><fmt:message key="CashDepositPct" /></td>
								<td name="cashDepositPct"><c:out
										value="${caseSum.cashDepositPct}" /></td>
								<td class="tdTitle"><fmt:message key="CreditRate" /></td>
								<td name="creditRate"><c:out value="${creditRate}" /></td>
							</tr>
							<tr>
								<td class="tdTitle"><fmt:message key="residueTotalAmt" />
								</td>
								<td name="residueTotalAmt"><c:out
										value="${caseSum.residueTotalAmt}" /></td>
								<td class="tdTitle"><fmt:message key="totalPaidPrincipal" />
								</td>
								<td name="totalPaidPrincipal"><c:out
										value="${caseSum.totalPaidPrincipal}" /></td>
								<td class="tdTitle"><fmt:message key="PayDate" /></td>
								<td name="paymentDD"><c:out value="${caseSum.paymentDD}" />
								</td>
								<td class="tdTitle"><fmt:message
										key="balloonRestructureStatus" /></td>
								<td name="balloonRestructureStatus"><c:out
										value="${caseSum.balloonRestructureStatus}" /></td>
							</tr>



							<tr>
								<td class="tdTitle"><fmt:message key="WriteoffStatus" /></td>
								<td name="WriteoffStatus"><c:if
										test="${caseSum.writeOffFlag=='Y'}">已核销</c:if> <c:if
										test="${caseSum.writeOffFlag=='B'}">正在申请核销</c:if> <c:if
										test="${caseSum.writeOffFlag=='W'}">待核销</c:if> <c:if
										test="${caseSum.writeOffFlag==null}">未核销</c:if></td>
								<td class="tdTitle"><fmt:message key="ResidualAmt" /></td>
								<td name="residualAmt"><c:out value="${caseSum.residualAmt}" /></td>
								<td class="tdTitle"><fmt:message key="cmsFraudCode" /></td>
								<td>wait cms to provide</td>
							</tr>
						</tbody>
					</table>
				</div>
			</div>

			<!-- 车辆基本信息-->
			<!-- BEGIN portlet Asset basic info-->
			<div class="portlet colors">
				<!-- BEGIN Category Title-->
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span id="table_title"><fmt:message
								key="AssetBasicInfo" /> </span>
					</div>
				</div>
				<!-- END Category Title-->
				<div class="portlet-row">

					<table class="dataTable table-striped table-hover table-border">
						<tbody>
							<tr>
								<td width=5%><fmt:message key="AssetStyle" /></td>
								<td width=20% name="assetModelDsc"><div class="omitView" title="<c:out value="${caseSum.assetModelDsc}" />"><c:out
										value="${caseSum.assetModelDsc}" /></div></td>
								<td width=10%><fmt:message key="VinNbr" /></td>
								<td width=12% name="vinNbr"><c:out
										value="${caseSum.vinNbr}" /></td>
								<td width=5%><fmt:message key="VehicleRegistNbr" /></td>
								<td width=10% name="vehicleRegNbr"><c:out
										value="${caseSum.vehicleRegNbr}" /></td>
								<td width=5%><div>
										<fmt:message key="CollectionPart" />
									</div></td>
								<td width=15% name="collectionPart"><c:out
										value="${reposs.collectionPart}" /></td>
								<td width=5%><fmt:message key="repossDate" /></td>
								<td width=18% name="repossDate"><fmt:formatDate
										value="${caseSum.repossDate}" pattern="yyyy-MM-dd" /></td>

							</tr>
							<tr>
								<td>发动机号</td>
								<td name="engineNo"><c:out value="${caseSum.engineNo}" />
								</td>
								<td>车辆处置状态</td>
								<td name="repossStatus"><c:out
										value="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]}" />
								</td>

							</tr>
						</tbody>
					</table>
				</div>
			</div>
			<!-- end portlet Asset basic info-->

			<!-- 经销商信息-->
			<!-- BEGIN portlet Dealer info-->
			<div class="portlet colors">
				<!-- BEGIN Category Title-->
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span id="table_title">经销商信息</span>
					</div>
				</div>
				<!-- END Category Title-->
				<div class="portlet-row">

					<table class="dataTable table-striped table-hover table-border">
						<tbody>
							<tr>
								<td width=6%>经销商名称</td>
								<td width=15%><c:out value="${dealerName}" /></td>
								<td width=6%>经销商地址</td>
								<td width=25%><c:out value="${dealerAddr}" /></td>
								<td width=5%>联系电话</td>
								<td width=7%><c:out value="${dealerPhone}" /></td>
								<td width=5%><div>联系人</div></td>
								<td width=7%><c:out value="${dealerContractName}" /></td>
								<td width=6%><div>联系人电话</div></td>
								<td width=7%><c:out value="${dealerContractPhone}" /></td>
								<td width=9%>是否提供停放车辆</td>
								<td width=5%><c:out value="${isHelpCollection}" /></td>

							</tr>

						</tbody>
					</table>
				</div>
			</div>
			<!-- end portlet Dealer info-->

			<!-- 案件标识-->
			<!-- BEGIN portlet  Case flag-->
			<div class="portlet colors">
				<!-- BEGIN Category Title-->
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span id="table_title"><fmt:message
								key="CaseFlag" /> </span>
					</div>
				</div>
				<!-- END Category Title-->
				<div class="portlet-row">
					<table class="dataTable table-striped table-hover table-border">
						<tbody>
							<tr>
								<td width=20%><fmt:message key="fraudCode" />: <c:if
										test="${fraudmap.FRAUD_NAME!=''&&fraudmap.FRAUD_NAME!=null}">
										<span style="background-color: red"
											title=" <c:out value="${fraudmap.FRAUD_NAME}" default="无" />">
									</c:if> <c:out value="${fraudmap.FRAUD_NAME}" default="无" /> <c:if
										test="${fraudmap.FRAUD_NAME!=''&&fraudmap.FRAUD_NAME!=null}">
										</span>
									</c:if></td>
								<td><fmt:message key="LitigationFlag" />: <c:if
										test="${caseSum.odLBFlag=='W'}">等待回传</c:if> <c:if
										test="${caseSum.odLBFlag=='Y'}">
										<span style="background-color: red">Y</span>
									</c:if> <c:if test="${caseSum.odLBFlag=='N'}"></c:if></td>
								<td width=15%><fmt:message key="WriteOffFlag" />: <c:if
										test="${caseSum.writeOffFlag=='Y'}">
										<span style="background-color: red">
									</c:if> <c:out
										value="${MAP_WRITE_OFF_FLAG_2_DSC[caseSum.writeOffFlag]}"
										default="无" /> <c:if test="${caseSum.writeOffFlag=='Y'}">
										</span>
									</c:if></td>
								<td width=15%><fmt:message key="OutsourcingFlag" />: <c:if
										test="${outsourcingFlag=='A' }">
										<span style="background-color: red">Y</span>
									</c:if> <c:if test="${outsourcingFlag!='A' }">N</c:if></td>
								<td><fmt:message key="ABSFlag" />: <c:if
										test="${caseSum.absFlag!= null && caseSum.absFlag!= '' }">
										<span style="background-color: red"> <c:out
												value="${caseSum.absFlag }" /> </span>
									</c:if></td>
								<td width=16%><fmt:message key="VPSFlag" />: <c:if
										test="${caseSum.vpsFlag=='T'}">
										<span style="background-color: red">
									</c:if> <c:out value="${caseSum.vpsFlag}" default="无" /> <c:if
										test="${caseSum.vpsFlag=='T'}">
										</span>
									</c:if></td>
							</tr>
							<tr>
								<td width=20%><fmt:message key="SensitiveCustomerFlag" />
									: <c:if test="${fraudmap.CLIENT_GROUP_NAME!=null}">
										<span style="background-color: red">
									</c:if> <c:out value="${fraudmap.CLIENT_GROUP_NAME}" default="无" /> <c:if
										test="${fraudmap.CLIENT_GROUP_NAME!=null}">
										</span>
									</c:if></td>
								<td width=16%><fmt:message key="NonCollectionFlag" />: <c:if
										test="${caseMain.collectionPauseFlag=='Y'}">
										<span style="background-color: red">
									</c:if> <c:out value="${caseMain.collectionPauseFlag}" default="无" />
									<c:if test="${caseMain.collectionPauseFlag=='Y'}">
										</span>
									</c:if></td>
								<td width=16%><fmt:message key="RepossessionFlag" />: <c:if
										test="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]=='已收车'}">
										<span style="background-color: red">
									</c:if> <c:out
										value="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]}"
										default="无" /> <c:if
										test="${MAP_REPOSSESSION_FLAG_2_DSC[caseSum.repossStatus]=='已收车'}">
										</span>
									</c:if></td>
								<td width=16%><fmt:message
										key="NoCollectionAfterWriteoffFlag" />: <c:if
										test="${caseMain.ncaWriteoffFlag=='Y'}">
										<span style="background-color: red">
									</c:if> <c:out value="${caseMain.ncaWriteoffFlag}" default="无" /> <c:if
										test="${caseMain.ncaWriteoffFlag=='Y'}">
										</span>
									</c:if></td>
								<td width=16%><fmt:message key="GAPInsuranceFlag" />: <c:if
										test="${caseMain.gapInsuranceFlag=='Y'}">
										<span style="background-color: red">
									</c:if> <c:out value="${caseMain.gapInsuranceFlag}" default="无" /> <c:if
										test="${caseMain.gapInsuranceFlag=='Y'}">
										</span>
									</c:if></td>
								<td width=15%><fmt:message key="riskCode" />:  
								<c:out value="${caseMain.riskLevel}" default="无" /> 
							</td>
							<td width=15%><fmt:message key="CaseSumNew.scoreCard" />:  
								<c:out value="${caseMain.scoreCard}" default="无" /> 
							</td>
							</tr>
							<tr>
								<td width=15%><fmt:message key="reasonCode" />: <c:if
										test="${caseMain.reasonCode=='00'}">
										<span style="background-color: red">Y</span>
									</c:if></td>
								<td width=15%><fmt:message key="mortageFlag" />: <c:if
										test="${caseSum.mortageFlag=='Y'}">
										<span style="background-color: red">
									</c:if> <c:out value="${caseMain.mortageFlag}" default="无" /> <c:if
										test="${caseSum.mortageFlag=='Y'}">
										</span>
									</c:if>
								</td>
							</tr>
						</tbody>
					</table>
				</div>
			</div>
			<!-- end portlet Case flag-->

			<!-- 催收状态 -->
			<div class="portlet colors">
				<div class="portlet-title">
					<div class="caption">
						<i class="fa-home"></i><span id="table_title"><fmt:message
								key="collectionStatus" /> </span>
					</div>
				</div>
				<div class="portlet-row">
					<table class="dataTable table-striped table-hover table-border">
						<tr>
							<td><fmt:message
									key="collectionStatus_${caseSum.displayFlag}" /></td>
						</tr>
					</table>
				</div>
			</div>
		</div>
		<!-- ajax html end -->
		<!-- 代购信息-->
		<!-- BEGIN portlet  Straw buyer info-->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span id="table_title"> <fmt:message
							key="StrawBuyerInfo" /> </span>
				</div>
			</div>
			<!-- END Category Title-->
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<td width=10%><fmt:message key="StrawBuyerFlag" /></td>
							<td width=10%><c:out value="${Straw.hasStrawbuyer}"
									default="无" /></td>
							<td width=10%><fmt:message key="StrawBuyerName" /></td>
							<td width=10%><c:out value="${Straw.strawbuyerName}"
									default="无" /></td>
							<td width=10%><fmt:message key="employeeIdNum" /></td>
							<td width=15%>
								<!--脱敏字段-->
								<span class="desensitized-field"
									  data-field-type="idCard"
									  data-enable-toggle="true">
                                    <c:out value="${Straw.strawbuyerIdNumber}" default="无"/>
                        		</span>
							</td>
							<td width=10%><fmt:message key="ContactPhone" /></td>
							<td>
								<!--脱敏字段-->
								<span class="desensitized-field"
								  data-field-type="phone"
								  data-enable-toggle="true">
                                    <c:out value="${Straw.strawbuyerContactPhone}" default="无"/>
                        		</span>
							</td>

						</tr>
						<tr>
							<td><fmt:message key="ResidentialAddress" /></td>
							<td colspan="2"><c:out
									value="${Straw.strawbuyerResidentialAddress}" default="无" /></td>
							<td><fmt:message key="WorkAddress" /></td>
							<td colspan="2"><c:out
									value="${Straw.strawbuyerWorkAddress}" default="无" /></td>
							<td><fmt:message key="UnitAddress" /></td>
							<td><c:out value="${Straw.strawbuyerUnitAddress}"
									default="无" /></td>
						</tr>
					</tbody>
				</table>
			</div>
		</div>
		<!-- END portlet  Straw buyer info-->
		<!-- 还款账号列表 -->
		<div class="portlet colors">
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span><fmt:message
							key="paymentAccountList" /> </span>
				</div>
			</div>
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<%--<th style="text-align: center;"><fmt:message
									key="updateDate" />
							</th>--%>
							<th style="text-align: center;"><fmt:message
									key="repaymentPerson" /></th>
							<th style="text-align: center;"><fmt:message key="accountNo" />
							</th>
							<th style="text-align: center;"><fmt:message key="bankName" />
							</th>
							<th style="text-align: center;"><fmt:message
									key="branchName" />
							</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="row" items="${account}">
							<tr>
								<%--<td style="text-align: center;"><fmt:formatDate
										value="${row['executeDte']}" pattern="yyyy-MM-dd" /></td>--%>
								<td style="text-align: center;"><c:out
										value="${row['pname']}" /></td>
								<td style="text-align: center;">
									<!--脱敏字段-->
									<span class="desensitized-field"
										  data-field-type="bankAccount"
										  data-enable-toggle="true">
                                    <c:out value="${row['accountNbr']}"/>
                        			</span>
								</td>
								<td style="text-align: center;"><c:out
										value="${row['bank']}" /></td>
								<td style="text-align: center;"><c:out
										value="${row['branch']}" /></td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</div>
		</div>

		<!-- 话术指引 -->
		<!-- BEGIN portlet Collection script-->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span id="table_title"><fmt:message
							key="CollectionScript" /> </span>
				</div>
			</div>
			<!-- END Category Title-->
			<div class="portlet-row">

				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<tr>
							<th width=20%><fmt:message key="CollectionScripttemplate" />
							</th>
							<th><fmt:message key="CollectionScriptContent" /></th>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="scriptList" items="${scriptList}" varStatus="vt">
							<tr>
								<td><c:out value="${scriptList.contentTemplateName}" /></td>
								<td><c:out value="${scriptList.contentTemplateDocument}" />
								</td>
							</tr>
						</c:forEach>
					</tbody>
				</table>
			</div>
		</div>
		<!-- end portlet Collection script-->
	</div>
	<div style="height:30%"></div>
	<!-- END CONTAINER -->
</body>
<!-- END BODY -->
</html>