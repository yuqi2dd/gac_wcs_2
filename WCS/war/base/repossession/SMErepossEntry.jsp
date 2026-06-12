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
<script language="JavaScript"
	src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">
	function getReturnData(rDiag) {

		var contractNo = $("#contractNo").val();
		var vinNbr = $("#vinNbr").val();
		var carSubmitterPhone = $("#carSubmitterPhone").val();
		var keyManagerPhone = $("#keyManagerPhone").val();
		var parkingFee = $("#parkingFee").val();
		var vehicleRegNbr = $("#vehicleRegNbr").val();
		if (parkingFee > 99999999.99) {
			alert("<fmt:message key="parkingFees"/><fmt:message key="AmountSoBig"/>");
			return false;
		}
		var re = /[^\x00-\xff]/g;
		if (re.test(vinNbr) == true) {
			alert("<fmt:message key="VinNbr"/><fmt:message key="FormatIsIncorrect"/>");
			return false;
		}
		if (re.test(carSubmitterPhone) == true) {
			alert("<fmt:message key="handOverPhone"/><fmt:message key="FormatIsIncorrect"/>");
			return false;
		}
		if (re.test(keyManagerPhone) == true) {
			alert(" <fmt:message key="keyCustoPhone"/><fmt:message key="FormatIsIncorrect"/>");
			return false;
		}
		if (contractNo == "") {
			alert(" <fmt:message key="contractNo"/><fmt:message key="NotNull"/>");
			return false;
		}
		
		if (vehicleRegNbr.length > 12) {
			alert("<fmt:message key="vehicleRegNbrTooLong"/>");
			return false;
		}
		
		var rules = {
			formName : 'form1',
			vehicleRegNbr : {
				minLength : 0,
				maxLength : 20,
				type : "string"
			},
			collectionPart : {
				minLength : 0,
				maxLength : 50,
				type : "string"
			},
			carStyle : {
				minLength : 0,
				maxLength : 500,
				type : "string"
			},
			carBrand : {
				minLength : 0,
				maxLength : 25,
				type : "string"
			},
			vinNbr : {
				minLength : 0,
				maxLength : 20,
				type : "string"
			},
			color : {
				minLength : 0,
				maxLength : 10,
				type : "string"
			},
			bizDate : {
				minLength : 1,
				maxLength : 10,
				type : "string"
			},
			kilometer : {
				minLength : 0,
				maxLength : 7,
				type : "int"
			},
			quantityKey : {
				minLength : 0,
				maxLength : 2,
				type : "int"
			},
			keyManager : {
				minLength : 0,
				maxLength : 10,
				type : "string"
			},
			keyManagerPhone : {
				minLength : 0,
				maxLength : 20,
				type : "string"
			},
			carSubmitterNme : {
				minLength : 0,
				maxLength : 10,
				type : "string"
			},
			carSubmitterPhone : {
				minLength : 0,
				maxLength : 20,
				type : "string"
			},
			parkingFee : {
				minLength : 0,
				maxLength : 7,
				type : "money"
			},
			parkingLocation : {
				minLength : 0,
				maxLength : 20,
				type : "string"
			},
			sealMemo : {
				minLength : 0,
				maxLength : 20,
				type : "string"
			},
			memo : {
				minLength : 0,
				maxLength : 100,
				type : "string"
			}

		};
		validateForm(rules);
		if (!validateForm())
			return false;
		{
			form1.submit();
			rDiag.type = "SUBMIT";
		}
	}
	
	function selectContract() {
		$("#contractNo").change(function() {
       		var caseId = $("input[name=caseId]").val();
       	 	var contractNo = $("#contractNo").val();
       	 	var reload = $("#reload").val();
	     	if(contractNo!=""){
	     		var url = "<%=basePath%>base/repossession/SMErepossEntry.jsp?objectName=SMEReposs&objectEvent=Refresh" + "&caseId=" + caseId + "&contractNo=" + contractNo+ "&reload=" + reload;
	     		window.location.replace(url);
	     	}
	        			
   		});
	}
</script>
</head>

<body>
	<form id="form1" name="form1"
		action="<%=basePath%>base/repossession/SMErepossEntry.jsp?objectName=SMEReposs&objectEvent=Add"
		method="post">
		<input type="hidden" name="caseId" value="<c:out value="${caseId}"/>" />
		<input type="hidden" name="taskId" value="<c:out value="${taskId}"/>" />
		<input type="hidden" name="reload" id="reload" value="Y" />
		<!-- BEGIN Category Title-->
		<div class="portlet-row">

			<table class="dataTable table-striped table-hover table-border">
				<tbody>
					<tr>
						<td width=25%><fmt:message key="contractNo" />
						</td>
						<td colspan="3"><select style="width:140px;"
							name="contractNo" id="contractNo" onChange="selectContract()">
								<option value="<c:out value="${contractNo}" />"><c:out value="${contractNo}" /></option>
								<c:forEach items="${contracts}" var="contract">
									<option value="<c:out value="${contract.contractNo}"/>">
										<c:out value="${contract.contractNo}" />
									</option>
									<%-- <option value="${contract.contractNo}"
                                          <c:if test="${contractNo==contract.contractNo}"> selected</c:if>><c:out value="${contract.contractNo}"/>
                                    </option> --%>
								</c:forEach>
						</select></td>
					</tr>
					<tr>
						<td width=25%><fmt:message
								key="Contract.vehicleInformation.vehicleRegistrationNbr" />
						</td>
						<td width=25%><input type="text" name="vehicleRegNbr"
							id="vehicleRegNbr" size="35"
							value="<c:out value="${caseSum.vehicleRegNbr}"/>" />
						</td>
						<td width=25%><fmt:message key="RepossFee" />
						</td>
						<td width=25%><input type="text" name="parkingFee"
							id="parkingFee" />
						</td>
					</tr>

					<tr>
						<td><fmt:message key="carSource" />
						</td>
						<td><input type="radio" name="carSource" value="善意还车" />
						<fmt:message key="InitiativeCar" /> <input type="radio"
							name="carSource" value="委外收车" />
						<fmt:message key="AgentCar" /></td>
						<td><fmt:message key="stopStation" />
						</td>
						<td><input type="text" name="parkingLocation"
							id="parkingLocation" />
						</td>
					</tr>
					<tr>
						<td><div>
								<fmt:message key="CollectionPart" />
							</div>
						</td>
						<td><div>
								<input type="text" size="35" id="collectionPart"
									name="collectionPart" />
							</div>
						</td>
						</td>

						<td><fmt:message key="carKeyQuan" />
						</td>
						<td><input type="text" name="quantityKey" id="quantityKey" />
						</td>
					</tr>
					<tr>
						<td><fmt:message key="carBrand" />
						</td>
						<td><input type="text" size="35" name="carBrand"
							id="carBrand" value="<c:out value="${carbrand}"/>" /></td>

						<td><fmt:message key="keyCusto" />
						</td>
						<td><input type="text" name="keyManager" id="keyManager" />
						</td>
					</tr>
					<tr>
						<td><fmt:message key="CaseSumNew.assetModelDsc" />
						</td>
						<td><input type="text" name="carStyle" size="35"
							id="carStyle" value="<c:out value="${caseSum.assetModelDsc}"/>" />
						</td>

						<td><fmt:message key="keyCustoPhone" />
						</td>
						<td><input type="text" name="keyManagerPhone"
							id="keyManagerPhone" />
						</td>
					</tr>
					<tr>
						<td><fmt:message key="carColor" />
						</td>
						<td><input type="text" name="color" id="color" /></td>
						<td><fmt:message key="handOverCate" />
						</td>
						<td><select style="width:142px;" name="linkMan">
								<option value="借款人">
									<fmt:message key="CaseSum.bpMain.businessPartnerNme" />
								</option>
								<option value="共同借款人">
									<fmt:message key="coborrower" />
								</option>
								<option value="担保人">
									<fmt:message key="guarantor" />
								</option>
								<option value="借款人的朋友">
									<fmt:message key="borrowerFriend" />
								</option>
								<option value="借款人家人">
									<fmt:message key="borrowerFamily" />
								</option>
								<option value="其他第三方">
									<fmt:message key="thirdPart" />
								</option>
						</select></td>
					</tr>
					<tr>
						<td><fmt:message key="carKilometer" />
						</td>
						<td><input type="text" name="kilometer" id="kilometer" /></td>

						<td><fmt:message key="handOverName" />
						</td>
						<td><input type="text" name="carSubmitterNme"
							id="carSubmitterNme" />
						</td>
					</tr>
					<tr>

						<td><fmt:message key="VinNbr" />
						</td>
						<td><input type="text" name="vinNbr" id="vinNbr" size="30"
							value="<c:out value="${caseSum.vinNbr}"/>" /></td>

						<td><fmt:message key="handOverPhone" />
						</td>
						<td><input type="text" name="carSubmitterPhone"
							id="carSubmitterPhone" />
						</td>
					</tr>
					<tr>
						<td><fmt:message key="GacBpMain.bpIndividual.idTypeDsc" />
						</td>
						<td><select style="width:142px;" name="licenceType">
								<option value="车辆行驶证">
									<fmt:message key="VehiclId" />
								</option>
								<option value="车辆购置税完税证明">
									<fmt:message key="TaxProv" />
								</option>
								<option value="车辆发票">
									<fmt:message key="VehiclInvoice" />
								</option>
								<option value="借款人的朋友">
									<fmt:message key="DriverLicense" />
								</option>
								<option value="借款人家人">
									<fmt:message key="Insurance" />
								</option>
								<option value="其他第三方">
									<fmt:message key="Other" />
								</option>
						</select></td>

						<td><fmt:message key="handOverExpect" />
						</td>
						<td><input type="radio" name="handoverWish" value="Y" />Y <input
							type="radio" name="handoverWish" value="N" />N</td>
					</tr>

					<tr>
						<td><fmt:message key="carSealSatus" />
						</td>
						<td><input type="radio" name="isSeal" value="Y" />Y <input
							type="radio"  name="isSeal" value="N" />N</td>

						<td><fmt:message key="repossDate" />
						</td>
						<td><input name="bizDate" id="bizDate" type="text" size="10"
							onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate"
							value="<c:out value="${caseSum.repossDate}" />" readonly>
						</td>
					</tr>

					<tr>

						<td><fmt:message key="carSealDesc" />
						</td>
						<td><textarea name="sealMemo" rows="3" cols="30"
								id="sealMemo"></textarea>
						</td>
						<td><fmt:message key="isBuyback" />
						</td>
						<td><input type="radio" name="isBuyback" value="Y" />Y <input
							type="radio" name="isBuyback" value="N" />N</td>

					</tr>

					<tr>
						<td><fmt:message key="memo" />
						</td>
						<td colspan="3"><textarea name="memo" rows="7" cols="70"
								id="memo"></textarea>
						</td>
					</tr>

				</tbody>
			</table>

		</div>
	</form>
	<script>
      jQuery(document).ready(function() {    
           $("#contractNo").change(function() {
        	 var caseId = $("input[name=caseId]").val();
        	 var contractNo = $("#contractNo").val();
	        	 if(contractNo!=""){
	        		    var url = "<%=basePath%>base/ajaxpage.jsp?objectName=SMEReposs&objectEvent=HasReposs";
	        			var data = {caseId:caseId,contractNo:contractNo};
	        			$.ajax({
	        				  type: 'post',
	        				  url: url,
	        				  data: data,
	        				  async:false,
	        				  timeout:10000,
	        				  success: function(result){
	        					  var status = $.trim(result);
	        		               	if(status=="Y"){
	        		               		alert("<fmt:message key="repossed"/>");
	        		               		$("#reload").val("N");
	        		                    parent.closeDialog();
	        		               } else {
	        		            	   /* parent.handleReturn("Refresh"); */
	        		               }
	        			      }
	        			});
	        	 }
    		});
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.handleReturn("Refresh");
         }
      });
    </script>
</body>
</html>
