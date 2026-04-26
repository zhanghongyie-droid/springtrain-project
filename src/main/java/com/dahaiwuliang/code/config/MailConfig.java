package com.dahaiwuliang.code.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.MailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class MailConfig {
    /**
     * 获取邮件发送实例
     */
    //谨记Bean注解用于返回结果为对象的方法上，在其他类调用的时候使用@Resource和@Autowired “private 方法名 实例名”
    @Bean
    public MailSender mailSender(){
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.qq.com");          //指定用来发送Email的邮件服务器主机名
        mailSender.setPort(587);                    //默认端口，标准的SMTP端口
        mailSender.setUsername("297870922@qq.com");   //用户名
        mailSender.setPassword("");                 //授权码
        return  mailSender;
    }
}
