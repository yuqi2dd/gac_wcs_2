<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
    <title>文件学习</title>
    <%@ include file="/basepage/header.jsp" %>
    <style>
        .center {
            text-align: center !important;
        }
        td,.center,.page-bar {
            padding:5px;
        }

        td {
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }

        input,select {
            min-height: 25px;
        }

        .radio-container {
            display: table-cell;
            vertical-align: middle;
            height: 30px;
        }

        .radio-item {
            vertical-align: middle;
            margin: 0 2px;
        }

        .bottom_tool {
            height:28px;
            text-align:center;
            background:#ededed;
            border-top: 1px solid #d3d3d3;
            overflow: hidden;
            padding: 3px;
        }
    </style>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body class="easyui-layout" data-options="border:false,fit:true">
<div data-options="region:'center',border:false">
    <iframe  id="pdfFrame" name="pdfFrame" src="<%=basePath%>collection/cases/actions/pdf/viewAttachmentPdf.jsp?objectName=Attachment&objectEvent=ShowImsPdfPage&pdfFileName=<c:out value='${pdfFileName }'/>&pdfFilePath=<c:out value='${pdfFilePath }'/>&userName=<%=session.getAttribute("username")%>&viewTime=<c:out value='${viewTime }'/>&cols=2&alpha=0.2"
             frameborder="0" style="width: 100%;height: 100%;display: block;" scrolling="no"></iframe>
</div>
<!--布局一：center结束-->
<!--布局一：south开始-->
<div data-options="region:'south',border:false" class="bottom_tool">
    <button  id="closeBtn" type="button" onclick="closeWindow()" class="btn default blue"><fmt:message key="CLSOUT"/><span id="countdown" style="color: red"></span></button>
</div>
</body>
<!-- END BODY -->

<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
<script>
    // 倒计时变量
    var countdown = parseInt('<c:out value="${studyInfo.studyTime}" />');
    var countdownInterval;

    // 初始化倒计时
    function startCountdown() {
        //top.$('.panel-tool-close').hide();
        $("#closeBtn").attr("disabled","disabled");
        countdownInterval = setInterval(() => {
            countdown--;
            if(countdown == 0) {
                $('#countdown').text("");
            }else {
                $('#countdown').text("(" + countdown + ")");
            }

            if (countdown <= 0) {
                clearInterval(countdownInterval);
                // 倒计时结束后发起AJAX请求而不是关闭窗口
                finishStudy();
            }
        }, 1000);
    }

    function finishStudy(isView) {
       //top.$('.panel-tool-close').show();
        $("#closeBtn").removeAttr("disabled");
        if(!isView) {
            $.ajax({
                url: '<%=basePath%>base/ajaxpage.jsp',
                type: 'post',
                dataType:'json',
                data: {
                    objectName: 'StudyPerson',
                    objectEvent: 'StudyFinish',
                    id : '<c:out value='${id }'/>'
                },
                success: function(data) {
                    // 请求成功后的处理逻辑（如果需要）
                    if(data.success) {
                        _dialogOpenerRefresh();
                    }
                    console.log(data);
                },
                error: function(xhr, status, error) {
                    // 错误处理（如果需要）
                    console.error('Error sending FinishStudy request:', error);
                }
            });
        }
    }

    $(function(){
        // 页面加载完成后执行

        _dialogOpenerRefresh();
        <c:if test="${needStudy and !param.onlyView == 'true'}">
        startCountdown();
        </c:if>
        <c:if test="${!needStudy}">
        finishStudy(true);
        </c:if>
        //renderPDF();

        // 绑定关闭按钮事件
        //$('#closeBtn').on('click', closeWindow);
    })
</script>
</html>