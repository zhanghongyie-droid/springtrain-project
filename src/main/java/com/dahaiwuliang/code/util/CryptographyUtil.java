package com.dahaiwuliang.code.util;

import org.apache.shiro.crypto.hash.Md5Hash;

public class CryptographyUtil {
    public final static String SALT = "code";

    public static String md5(String str,String salt){
        if (str == null || salt == null) {
            // 处理空引用的情况
            System.out.println("ERROR!");
        }
        return new Md5Hash(str,salt).toString();
    }

    public static void main(String[] args){
        String password = "123456";
        System.out.println(CryptographyUtil.md5(password,SALT));
    }
}
