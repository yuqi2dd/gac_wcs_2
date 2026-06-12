<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title>查看详情</title>
    <%@ include file="/basepage/header.jsp" %>
    <link href="<%=basePath%>ui/scripts/easyui1.3.6/themes/bootstrap/easyui.css" rel="stylesheet" type="text/css"/>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body class="easyui-layout" data-options="border:false,fit:true">
<div data-options="region:'center',border:false">
    <div class="easyui-tabs" data-options="border:false,fit:true,onSelect:tabOnSelect" >
        <div title="基本信息及贷款详情页" >
            <iframe  id="iframe0" name="iframe0" src="about:blank" lazySrc="<%=basePath%>base/kcss/kcssDealerEdit.jsp?objectName=KcssDealer&objectEvent=Edit&id=<c:out value="${param.id}"/>"
                     frameborder="0" style="width: 100%;height: 100%;display: block;" scrolling="no"></iframe>
        </div>
        <div title="诉讼信息">
            <iframe  id="iframe1" name="iframe1" src="about:blank" lazySrc="<%=basePath%>base/kcss/kcssLitigationEdit.jsp?objectName=KcssLitigation&objectEvent=Edit&dealerId=<c:out value="${param.id}"/>"
                     frameborder="0" style="width: 100%;height: 100%;display: block;" scrolling="no"></iframe>
        </div>
    </div>
</div>
</body>
<!-- END BODY -->


<script src="<%=basePath%>ui/scripts/easyui1.3.6/jquery.easyui.min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
<script>
    function tabOnSelect(xx,idx) {
       var $iframe = $('#iframe' + idx);
       if($iframe.attr('lazySrc') ) {
           $iframe.attr('src',$iframe.attr('lazySrc'));
           $iframe.removeAttr('lazySrc');
       }
    }

    function pReload() {
        _dialogOpenerRefresh();
    }

    function pClose() {
        closeWindow();
    }
</script>
</html>