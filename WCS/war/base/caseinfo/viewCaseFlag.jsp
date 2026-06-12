<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">

<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp"%>
	<!-- 引入水印功能 -->
	<%@include file="/basepage/module/watermark.jsp" %>
	<!-- 引入脱敏小眼睛悬浮组件 -->
	<%@include file="/basepage/module/desensitization_eye.jsp" %>
<script type="text/javascript" src="<%=basePath%>base/js/callcenter.js"></script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>

	<div class="page-content">
		<div class="portlet colors">
			<!-- 地址标识 -->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span><fmt:message key="addrConCode" />
					</span>
				</div>
			</div>
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<thead>
						<th colspan="6"><fmt:message key="HomeAddress" />
						</th>
					</thead>
					<tbody>
						<tr>
							<td width="13%" class="tdTitle"><fmt:message key="CaseSumNew.bpMain.businessPartnerNme" />
							</td>
							<td width="20%" >
								<!--脱敏字段-->
								<span class="desensitized-field"
									  data-field-type="name"
									  data-enable-toggle="true">
                                    <c:out value="${homeAddr1Flag}" default="无" />
                            	</span>
							</td>
							<td width="13%" class="tdTitle"><fmt:message key="coborrower" />
							</td>
							<td width="20%" >
								<!--脱敏字段-->
								<span class="desensitized-field"
									  data-field-type="name"
									  data-enable-toggle="true">
                                    <c:out value="${homeAddr2Flag}" default="无" />
                            	</span>
							</td>
							<td width="13%" class="tdTitle"><fmt:message key="guarantor" />
							</td>
							<td width="21%">
								<!--脱敏字段-->
								<span class="desensitized-field"
									  data-field-type="name"
									  data-enable-toggle="true">
                                    <c:out value="${homeAddr3Flag}" default="无" />
                            	</span>
							</td>
						</tr>
					</tbody>
					<thead>
						<th colspan="6"><fmt:message key="UnitAddress" />
						</th>
					</thead>
					<tbody>
						<tr>
							<td width="13%" class="tdTitle"><fmt:message key="CaseSumNew.bpMain.businessPartnerNme" />
							</td>
							<td width="20%"><c:out value="${workAddr1Flag}" default="无" />
							</td>
							<td width="13%" class="tdTitle"><fmt:message key="coborrower" />
							</td>
							<td width="20%"><c:out value="${workAddr2Flag}" default="无" />
							</td>
							<td width="13%" class="tdTitle"><fmt:message key="guarantor" />
							</td>
							<td width="21%"><c:out value="${workAddr3Flag}" default="无" />
							</td>
						</tr>
					</tbody>
				</table>
			</div>
			<!-- 案件标识 -->
			<div class="portlet-title">
				<div class="caption">
					<i class="fa-home"></i><span><fmt:message key="CaseFlag" />
					</span>
				</div>
			</div>
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<tr>
						<td width="12%" class="tdTitle"><fmt:message key="fraudCode" />
						</td>
						<td width="12%"><c:out value="${fraudCode}" default="无" />
						</td>
						<td width="12%" class="tdTitle"><fmt:message key="ClientGroupCode" />
						</td>
						<td width="12%"><c:out value="${clientGroupCode}" default="无" />
						</td>
						<td width="12%" class="tdTitle"><fmt:message key="strawbuyercon" />
						</td>
						<td width="12%" ><c:out value="${strawBuyer}" default="无" />
						</td>
						<td width="16%" class="tdTitle"><fmt:message key="fieldConCode" />
						</td>
						<td width="12%"><c:out value="${fieldFlagIid}" default="无" />
						</td>
					</tr>
					<tr>
						<td width="12%" class="tdTitle"><fmt:message key="vehicleConCode" />
						</td>
						<td width="12%" ><c:out value="${vehicleFlag}" default="无" />
						</td>
						<td width="12%" class="tdTitle"><fmt:message key="collectorGPS" />
						</td>
						<td width="12%"><c:out value="${gpsFlag}" default="无" />
						</td>
						<td width="12%" class="tdTitle"><fmt:message key="collectionPauseFlag" />
						</td>
						<td width="12%"><c:out value="${collectionPauseFlag}" default="无" />
						</td>
						<td width="16%" class="tdTitle"><fmt:message key="signJurisdictionFlag" />
						</td>
						<td width="12%"><c:out value="${signJurisdictionFlag}" default="无" />
						</td>
					</tr>
					<tr>
						<td width="12%" class="tdTitle"><fmt:message key="ncaWriteoffFlag" />
						</td>
						<td width="12%"><c:out value="${ncaWriteoffFlag}" default="无" />
						</td>
						<td width="12%" class="tdTitle"><fmt:message key="manualRiskFlag" />
						</td>
						<td width="12%"><c:out value="${manualRiskFlag}" default="无" />
						</td>
						<td width="12%" class="tdTitle"><fmt:message key="lostContactFlag" />
						</td>
						<td width="12%"><c:out value="${lostContactFlag}" default="无" />
						</td>
						</td>
						<td width="12%" class="tdTitle"><fmt:message key="LitigationFlag" />
						</td>
						</td>
						<td width="12%">
							<c:if test="${litigaFlag=='W'}">等待回传</c:if> 
							<c:if test="${litigaFlag=='Y'}">Y</c:if>
							<c:if test="${litigaFlag=='N'}"></c:if>
							</td>
					</tr>
					<tr>
						<td width="12%" class="tdTitle"><fmt:message key="CaseSumNew.mortageFlag" />
						</td>
						<td width="12%">
						   	<c:if test="${mortageFlag=='Y'}">
								<span style="background-color: red">
							</c:if>
							<c:out value="${mortageFlag}" default="无" />
							<c:if test="${mortageFlag=='Y'}">
								</span>
							</c:if>
						</td>
					</tr>
				</table>
			</div>
		</div>
	</div>
</body>
</html>