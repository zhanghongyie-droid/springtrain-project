package com.dahaiwuliang.code.run;

import com.dahaiwuliang.code.service.ArcTypeService;
import com.dahaiwuliang.code.service.ArticleService;
import com.dahaiwuliang.code.util.Consts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import javax.servlet.ServletContext;

@Component("StartupRunner")
public class StartupRunner implements CommandLineRunner {
    @Autowired
    private ServletContext application;

    @Autowired
    private ArcTypeService arcTypeService;

    @Autowired
    @Lazy               //延迟初始化对象的创建,因为该service和startuprunner存在循环调用
    private ArticleService articleService;

    @Override
    public void run(String... args) throws Exception {
        loadData();
    }

    public void loadData(){
        application.setAttribute(Consts.ARC_TYPE_LIST,arcTypeService.listAll(Sort.Direction.ASC,"sort"));   //所有资源分类
        application.setAttribute(Consts.NEW_ARTICLE,articleService.getNewArticle(10));                  //10条最新资源
        application.setAttribute(Consts.CLICK_ARTICLE,articleService.getClickArticle(10));              //10条热门资源
        application.setAttribute(Consts.RANDOM_ARTICLE,articleService.getRandomArticle(10));            //10条随机资源（热搜推荐）
    }

}

//        application.setAttribute(Consts.LINK_LIST,linkService.listAll(Sort.Direction.ASC,"sort"));          //所有友情链接