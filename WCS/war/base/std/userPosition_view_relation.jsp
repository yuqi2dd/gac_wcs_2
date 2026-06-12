<%@include file="/base/IncludeTop.jsp" %>
<link href="base/css/styles/style.css" rel="stylesheet" type="text/css">

<script language="javascript">
              var FADINGTOOLTIP
              var wnd_height, wnd_width;
              var tooltip_height, tooltip_width;
              var tooltip_shown=false;
             var    transparency = 100;
             var timer_id = 1;
             
             // override events
             window.onload = WindowLoading;
             window.onresize = UpdateWindowSize;
             document.onmousemove = AdjustToolTipPosition;
             
             setTimeout('window.location.reload(true)', 1140000); // 19 minutes
             
            function DisplayTooltip(tooltip_text)
            {	
                 if (FADINGTOOLTIP) {
                     FADINGTOOLTIP.innerHTML = tooltip_text;
                    tooltip_shown = (tooltip_text != "")? true : false;
                     if(tooltip_text != "")
                     {
                         // Get tooltip window height
                         tooltip_height=(FADINGTOOLTIP.style.pixelHeight)? FADINGTOOLTIP.style.pixelHeight : FADINGTOOLTIP.offsetHeight;
                         transparency=0;
                          ToolTipFading();
                      } 
                     else 
                     {
                        clearTimeout(timer_id);
                          FADINGTOOLTIP.style.visibility="hidden";
                      }
                 }
             }
 
             function AdjustToolTipPosition(e)
            {
                if (navigator.userAgent.toLowerCase().indexOf("msie") != -1)
                    e = event;
                if( tooltip_shown )
                 {
                     offset_y = 20;//(e.clientY + tooltip_height - document.body.scrollTop + 30 >= wnd_height) ? - 15 - tooltip_height: 20;
                    FADINGTOOLTIP.style.visibility = "visible";
                     FADINGTOOLTIP.style.left =255 + document.body.scrollLeft + 'px';
                    FADINGTOOLTIP.style.top = event.clientY -20 + document.body.scrollTop + 'px';
                    
                 }
             }
 
             function WindowLoading()
             {
                FADINGTOOLTIP=document.getElementById('FADINGTOOLTIP');
    
                // Get tooltip  window width                
                 tooltip_width = (FADINGTOOLTIP.style.pixelWidth) ? FADINGTOOLTIP.style.pixelWidth : FADINGTOOLTIP.offsetWidth;
                 
                // Get tooltip window height
                tooltip_height=(FADINGTOOLTIP.style.pixelHeight)? FADINGTOOLTIP.style.pixelHeight : FADINGTOOLTIP.offsetHeight;
 
                FADINGTOOLTIP.style.left = 0;
                FADINGTOOLTIP.style.top = 0;

                UpdateWindowSize();
             }
            
            function ToolTipFading()
            {
                if(transparency <= 100)
              {
                    FADINGTOOLTIP.style.filter="alpha(opacity="+transparency+")";
                     transparency += 10;
                    timer_id = setTimeout('ToolTipFading()', 10);
                }
            }
 
             function UpdateWindowSize() 
              {
                 wnd_height=document.body.clientHeight;
                  wnd_width=document.body.clientWidth;
              }
              
          </script>
<!--  
<c:out value='${$engineURL.push}&objectEvent=PreSetMapping&${thisObj.dsMeta.pkField}=${_value}&relation=${relation.name}' />
-->
<table border="0" width="100%" height="100%" cellspacing="0"
onClick="DisplayTooltip('');"
	cellpadding="0">
	<tr>

		<td width="1%">
			<img src="/workbench/base/images/common/titlesingle01.gif" width="12"
				height="21">
		</td>
		<td width="80%" valign="bottom"
			background="/workbench/base/images/common/titlesinglebg.gif">
			<a href="<c:out value='${$engineURL.push}&objectEvent=ViewDetail&${thisObj.dsMeta.pkField}=${pkValue}' />"><c:out
					value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />
			<%@include file="relation_list.inc"%>
		</td>
		<td width="1%" align="right">
			<img src="/workbench/base/images/common/titlesingle02.gif" width="10"
				height="21">
		</td>
		<td width="18%"></td>
	</tr>

	<tr height="100%">
		<td colspan="4">
			<table width="100%" height="100%" cellspacing="0" cellpadding="0" onClick="DisplayTooltip('');">
			
				<tr>
					<td align="top" valign="top">
						<std:urlencode var="_keyValue" value="${relatedIdValue}" />
						<c:choose>
							<c:when test="${empty _keyValue || _keyValue == 'Root'}">
								<fmt:message key="NoRelatied" />
								<c:out value='${selectedRelation.showName}' />
							</c:when>
							<c:when test="${selectedRelation.toOne}">
								<c:choose>
									<c:when test="${_keyValue == pkValue}">
										<fmt:message key="NoRelatied" />
										<c:out value='${selectedRelation.showName}' />
									</c:when>
									<c:otherwise>
										<iframe width="100%" height="100%"
											style="width: 100%; height: 100%" frameborder="0"
											marginheight="0" scrolling="auto"
											src="<c:out value='${$engineURL.engine}&objectName=${selectedRelation.relatedEntityName}&objectEvent=ViewDetail&allowEmpty=true&${selectedRelation.relatedField}=${_keyValue}&$relatedNameField=${selectedRelation.relatedNameField}&$relatedField=${selectedRelation.relatedField}&$relatedFieldValue=${relatedIdValue}'/>">
										</iframe>
										
									</c:otherwise>
								</c:choose>
							</c:when>
							<c:when test="${selectedRelation.toMany}">
								<c:choose>
									<c:when test="${relation.name=='childrenPositions'}">
										<iframe width="100%" height="100%"
											style="width: 100%; height: 100%" frameborder="0"
											marginheight="0" scrolling="auto"
											src="<c:out value='/workbench/base/std/positionList.jsp?objectName=${selectedRelation.relatedEntityName}&objectEvent=Query&queryField=${selectedRelation.relatedField}&queryValue=${_keyValue}&$relatedNameField=${selectedRelation.relatedNameField}&$relatedField=${selectedRelation.relatedField}&$relatedFieldValue=${relatedIdValue}'/>" />
									</c:when>
									<c:otherwise>
										<iframe width="100%" height="100%"
											style="width: 100%; height: 100%" frameborder="0"
											marginheight="0" scrolling="auto" 
											src="<c:out value='${$engineURL.engine}&objectName=${selectedRelation.relatedEntityName}&objectEvent=Query&queryField=${selectedRelation.relatedField}&queryValue=${_keyValue}&$relatedNameField=${selectedRelation.relatedNameField}&$relatedField=${selectedRelation.relatedField}&$relatedFieldValue=${relatedIdValue}'/><c:if test="${relation.name=='childrenPositions'}">&$ops=r</c:if> " />
									</c:otherwise>
								</c:choose>
							</c:when>
							<c:when test="${selectedRelation.toMapping}">

								<link href="/workbench/styles/xp/style.css" rel="stylesheet"
									type="text/css" />
								<table align="top" width="60%" border="0" cellpadding="2"
									cellspacing="1" class="tableBoder">
									<tr class="tableTitle1 ">
										<td width="40%" align="center">
											<fmt:message key="ID" />
										</td>
										<td width="30%" align="center">
											<fmt:message key="name" />
										</td>
										<td width="30%" align="center">
											<fmt:message key="parentPosition" />
										</td>
									</tr>
									<c:forEach var="_x" items="${relatedValues}">
										<tr class="tableContent">
											<td align="center">
												<c:out value='${_x.positionId}' />
											</td>
											<td align="center">
												<c:out value='${_x[selectedRelation.relatedNameField]}' />
											</td>
											<td align="center">
													<a
														href="<c:out value='/workbench/web_engine.do?&objectName=Position&objectEvent=QueryParentPositon&positionId=${_x.parentPosition.positionId}&relation=users' />"
														onmouseover="DisplayTooltip('<iframe src=<c:out value='/workbench/web_engine.do?&objectName=Position&objectEvent=QueryParentPositon&positionId=${_x.parentPosition.positionId}&relation=users' /> width=<c:out value='46%'/> height=<c:out value='300px'/> frameborder=0 ></iframe>');"
														onmouseout="DisplayTooltip('');"
														><c:out
															value='${_x.parentPosition.positionId }' />
													</a>
												
												<div class="FadingTooltip" id="FADINGTOOLTIP"  
													style="Z-INDEX: 103; LEFT: 16px; VISIBILITY: hidden; WIDTH: 360px; POSITION: absolute; TOP: 478px; HEIGHT: 30px">
												</div>
										</tr>
									</c:forEach>
									<tr class="tableContent">
										<td colspan="3" align="center">
											<std:urlencode var="_value" value="${pkValue}" />
											<input type="button" value="<fmt:message key='Update'/>"
												class="button"
												onclick="window.location='<c:out value='${$engineURL.push}&objectEvent=PreSetMapping&${thisObj.dsMeta.pkField}=${_value}&relation=${relation.name}' />'" />
										</td>
									</tr>
									
								</table>
								
							</c:when>
						</c:choose>
					</td>
				</tr>
			</table>
		</td>
	</tr>

</table>
<br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br><br>
</br>
