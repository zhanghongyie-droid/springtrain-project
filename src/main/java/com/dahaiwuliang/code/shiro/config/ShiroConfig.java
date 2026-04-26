package com.dahaiwuliang.code.shiro.config;

import com.dahaiwuliang.code.shiro.realm.MyRealm;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.LifecycleBeanPostProcessor;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class ShiroConfig {
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager){
        ShiroFilterFactoryBean shiroFilterFactoryBean = new ShiroFilterFactoryBean();
        shiroFilterFactoryBean.setSecurityManager(securityManager);
        //设置登录的URL，当用户尝试访问一个需要认证（即登录）的页面时，Shiro会自动将用户重定向到这个URL
        shiroFilterFactoryBean.setLoginUrl("/");

        Map<String,String> filterChainDefinitionMap = new LinkedHashMap<>();
        //anno的是都不会被拦截的
        //对于路径“/”（即首页），不进行任何拦截，所有人都可以访问
        filterChainDefinitionMap.put("/","anon");
        //Shiro的过滤器链是有顺序的，它会按照添加的顺序进行匹配，一旦匹配成功，就不会继续向下匹配
        filterChainDefinitionMap.put("/static/**","anon");
        filterChainDefinitionMap.put("/ueditor/**","anon");
        filterChainDefinitionMap.put("/upload/**","anon");
        filterChainDefinitionMap.put("/user/register.html","anon");
        filterChainDefinitionMap.put("/user/findPassword.html","anon");
        filterChainDefinitionMap.put("/user/login.html","anon");
        filterChainDefinitionMap.put("/user/register","anon");
        filterChainDefinitionMap.put("/user/login","anon");
        filterChainDefinitionMap.put("/user/sendEmail","anon");
        filterChainDefinitionMap.put("/user/checkYzm","anon");
        filterChainDefinitionMap.put("/article/**","anon");
        filterChainDefinitionMap.put("/comment/**","anon");

        filterChainDefinitionMap.put("/admin/login.html","anon");

        //配置退出过滤器
        /**
         * 这个过滤器会清除用户的认证信息，实现用户的退出登录。这个代码不一定要放在最后
         * 只要保证在filterChainDefinitionMap.put("/**", "authc")之前就可以
         * 因为一旦匹配到/**，就不会继续向下匹配了。
         */
        filterChainDefinitionMap.put("/user/logout","logout");
        //配置拦截请求:对于所有路径如果用户没有认证（即登录），则会被重定向到登录页面
        filterChainDefinitionMap.put("/**","authc");

        shiroFilterFactoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
        return shiroFilterFactoryBean;
    }

    @Bean
    public SecurityManager securityManager(){
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(myRealm());
        return securityManager;
    }

    @Bean
    public MyRealm myRealm(){
        MyRealm myRealm = new MyRealm();
        return myRealm;
    }

    @Bean
    public LifecycleBeanPostProcessor lifeycleBeanPostProcessor(){
        return new LifecycleBeanPostProcessor();
    }

    //启动Shiro中使用的所有bean，并绑定Shiro的时钟周期，生成一个必要的Shiro配置类后期定义的一个自动管理相关Bean正常工作的代理对象advisorAutoProxyCreator
    @Bean
    @DependsOn("lifeycleBeanPostProcessor")
    public DefaultAdvisorAutoProxyCreator advisorAutoProxyCreator(){
        DefaultAdvisorAutoProxyCreator advisorAutoProxyCreator = new DefaultAdvisorAutoProxyCreator();
        advisorAutoProxyCreator.setProxyTargetClass(true);
        return advisorAutoProxyCreator;
    }

    //和上面的成对出现，上面的负责创建代理对象，这个负责处理Shiro安全的注解，由于比上面的方法更需要知道当前用户的权限信息所以需要setSecurityManager
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(){
        AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor = new AuthorizationAttributeSourceAdvisor();
        authorizationAttributeSourceAdvisor.setSecurityManager(securityManager());
        return authorizationAttributeSourceAdvisor;
    }

}
