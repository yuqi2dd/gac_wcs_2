<%@include file="/base/IncludeTop.jsp" %>
<script src="/workbench/base/js/select.js" ></script>
<script>
//document.getElementById('addbutton').disabled='false';
var modelExArr = new Array();
var modelExObj = new Array(2);
var index = 0;
function add(){
	//js.select.moveSelected('fromList','toList');
	if(document.getElementById('relation').value=='models'){
			//document.getElementById('addbutton').disabled='true';
		
		var allfrom = _get_select('fromList');
		var allto = _get_select('toList');
	
	    var fromOption = allfrom.options;
		var toOption = allto.options;
	
		//var modelEx = document.getElementById('modelEx').value;
		
	    var i;
	    for(i=0;i<fromOption.length;i++){
	        if(fromOption[i].text!=null){
	            if(fromOption[i].selected){
	                var text=fromOption[i].text;
	                var value=fromOption[i].value;
	                for(j=0;j<modelExArr.length;j++){
	                	if(modelExArr[j][0]==value){
	                		for(k=0;k<toOption.length;k++){
	                			if(toOption[k].value==modelExArr[j][1]){
	                				var message=Message.getMessage('exclude');
	                				alert(text+message+toOption[k].text);
	                				return false;
	                			}
	                		}
	                	}
	                	if(modelExArr[j][1]==value){
	                		for(l=0;l<toOption.length;l++){
	                			if(toOption[l].value==modelExArr[j][0]){
	                				var message=Message.getMessage('exclude');
	                				alert(text+message+toOption[l].text);
	                				return false;
	                			}
	                		}
	                	}
	                }
	                _select_add(allto,value,text);
	                fromOption[i]=null;
	               i --;
	            }
	        }
	    }
	}
	else
		js.select.moveSelected('fromList','toList');
}
--></script>
<form action="<c:out value='${$engineURL.push}&objectEvent=SetRelation'/>" method="post">
<input  type="hidden" name="<c:out value='${thisObj.dsMeta.pkField}' />" value="<c:out value='${pkValue}' />" />
<input type="hidden" name="relation" id="relation" value="<c:out value='${relation.name}' />" />

<table border="0" cellspacing="0" cellpadding="0">
<tr>
<td>
<table border="0" cellspacing="0" cellpadding="0">
<tr>
<td width="9"><img src="/workbench/base/images/common/titlesingle01.gif" width="9" height="21"></td>
<td valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif">
<a href="<c:out value='${$engineURL.push}&objectEvent=ViewDetail&${thisObj.dsMeta.pkField}=${pkValue}' />"><c:out value="${thisObj.dsMeta.showName}" /></a>
<%@include file="relation_list.inc" %>
</td>
<td width="9" align="right"><img src="/workbench/base/images/common/titlesingle02.gif" width="9" height="21"></td>
</tr>
</table>
</td>
</tr>
<tr>
<td>
<table border="0" cellspacing="0" cellpadding="0">
<tr height="50">
<td width="150"><div align="center">
<fmt:message key="Contained"/>
</td>
<td width="80"></td>
<td width="150"><div align="center"><fmt:message key="UnContained"/></div></td>
</tr>
<tr><td><div align="center">
<select name="<c:out value='${relation.localField}' />" id="toList" multiple="true" size="10">
<c:forEach var="_to" items="${relatedValues}">
	<option value="<c:out value='${_to[relation.relatedField]}' />" >
		<c:out value="${_to[relation.relatedNameField]}" />
	</option>
</c:forEach>
</select></div>
</td>
<td>
<div>
<input type="button" class="button" value=">>" onclick="js.select.moveSelected('toList','fromList')" />
</div>
<p></p>
<div>
<input type="button" name="addbutton" class="button" value="<<" onclick="add()" />
</div>
</td>
<td><div align="center">
<select id="fromList" multiple="true" size="10">
<c:forEach var="_from" items="${relatedEnum}">
	<option value="<c:out value="${_from[relation.relatedField]}" />" >
		<c:out value="${_from[relation.relatedNameField]}" />
	</option>
</c:forEach>
</select></div>
</td>
</tr>
</table>
</td>
</tr>
<tr>
<td>

<table height="50" align="center">
<tr>
<td width="100">
<input type="button" value="<fmt:message key="Submit"/>" class="button" onclick="js.select.selectAll('toList');this.form.submit()" />
<std:urlencode var="_value" value="${pkValue}" />
</td>
<td>
<input type="button" value="<fmt:message key="Cancel"/>" class="button" onclick="window.location='<c:out value="${$engineURL.push}&objectEvent=ViewRelation&${thisObj.dsMeta.pkField}=${_value}&relation=${relation.name}"/>'" />
</td>
</tr>
<c:if test="${thisObj.dsMeta.name=='Role' && relation.name=='models'}">
<input type="hidden" name="modelEx" id="modelEx" value="${modelEx}"/>
<c:forEach var="_modelex" items="${modelEx}">
<script>
modelExObj[0]='<c:out value="${_modelex.id.modelId}"/>';
modelExObj[1]='<c:out value="${_modelex.id.excludeModelId}"/>';
modelExArr[index++]=modelExObj;
</script>
</c:forEach>
</c:if>
</table>

</td>
</tr>
</table>

</form>

<script>
js.select.removeContained('fromList','toList');
</script>