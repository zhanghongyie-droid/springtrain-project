package com.dahaiwuliang.code.util;

import java.util.Random;

public class StringUtil {
    public static boolean isEmpty(String str){
        if (str == null || str.trim()==""){
            return true;
        }
        return false;
    }

    public static boolean isNotEmpty(String str){
        if (str != null && str.trim()!=""){
            return true;
        }
        return false;
    }

    public static String genSixRandom(){
        Random random = new Random();
        String result = "";
        for (int i = 0;i<6;i++){
            result+=random.nextInt(10);
        }
        return result;
    }

    /**
     * 去除html标签
     */
    public static String stripHtml(String content){
        //<p>段落替换成换行
        content = content.replaceAll("<p .*?>","\r\n");
        //<br><br/>替换成换行
        content.replaceAll("<br\\s*/?>","\r\n");
        //去掉其它<>之间的东西
        content = content.replaceAll("\\<.*?>","");
        //去掉空格
        content = content.replaceAll(" ","");
        return content;
    }

    /**
     * 转义大于小于
     */
    public static String esc(String content){
        return content.replace("<","&lt;").replace(">","&gt;");
    }
}
