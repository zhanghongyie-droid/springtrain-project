function checkRole() {
    layui.use('layer', function(){
        var layer = layui.layer;
        layer.msg('You are not a member yet.');
    });
}

//登陆弹窗
function login() {
    layui.use('layer', function(){
        var layer = layui.layer;
        layer.open({
            type : 2,
            title : false,
            area : [ '450px', '370px' ], //宽高
            closeBtn : 0, //不显示关闭按钮
            scrollbar: false, //禁止浏览器出现滚动条
            resize: false, //禁止拉伸
            move : false, //禁止拖拽
            shade : 0.8, //遮罩

            shadeClose : true, //开启遮罩关闭
            content : '/user/login.html', //这里content是一个Url
        });
    });
}

//注册弹窗
function register() {
    layui.use('layer', function(){
        var layer = layui.layer;
        layer.open({
            type : 2,
            title : false,
            area : [ '450px', '480px' ], //宽高
            closeBtn : 0, //不显示关闭按钮
            scrollbar: false, //禁止浏览器出现滚动条
            resize: false, //禁止拉伸
            move : false, //禁止拖拽
            shade : 0.8, //遮罩
            shadeClose : true, //开启遮罩关闭
            content : '/user/register.html', //这里content是一个Url
        });
    });
}

$(function () {
    
    $("#loginLi").hover(function (){
        $(".layui-nav-child").show();
    },function (){
       $(".layui-nav-child").hide();
    });

    //用户中心菜单切换
    $("#LAY_mine li").click(function (obj) {
        $(this).addClass("layui-this");
        $(this).siblings().removeClass("layui-this");
        var id = $(this).attr("lay-id");
        $("#"+id).addClass("layui-show");
        $("#"+id).siblings().removeClass("layui-show");
    });

});

function mzsm() {
    layui.use('layer', function(){
        var layer = layui.layer;
        layer.msg("All resources are shared by netizens, only for learning and communication use, if the infringement of your legitimate rights and interests, please send an email to 10001@qq.com for immediate treatment。", {
            time: 30000, //30s后自动关闭
            btn: ['OK']
        });
    });
}

function sjvip() {
    layui.use('layer', function(){
        var layer = layui.layer;
        layer.msg("Become a VIP of this site, enjoy the entire site resources free points download！Please contact the administrator：10001@qq.com ", {
            time: 30000, //30s后自动关闭
            btn: ['OK']
        });
    });
}

function jfcz() {
    layui.use('layer', function(){
        var layer = layui.layer;
        layer.msg("Recharge points，Please contact the administrator：10001@qq.com ", {
            time: 20000, //20s后自动关闭
            btn: ['OK']
        });
    });
}

//登出
function userLogout() {
    layui.use('layer', function(){
        var layer = layui.layer;
        layer.confirm('Are you sure you want to log out?', {
            icon : 3,
            title : 'System prompt'
        }, function() {
            window.location.href = '/user/logout';
        });
    });
}
