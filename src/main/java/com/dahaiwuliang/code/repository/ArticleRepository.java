package com.dahaiwuliang.code.repository;

import com.dahaiwuliang.code.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article,Integer>, JpaSpecificationExecutor<Article> {
    /**
     * 点击+1
     */
    //?1 表示一个占位符，用于表示SQL语句中的参数位置。?1 中的数字 1 表示参数的索引，表示这是第一个参数;nativeQuery表示这是个原始数据库语句
    @Query(value = "update article set click=click+1 where article_id=?1",nativeQuery = true)
    //在执行修改操作时，需要添加这个注解来告诉Spring Data JPA该方法会修改数据库
    @Modifying
    public void updateClick(Integer articleId);

    /**
     * 今日发布资源总数
     */
    @Query(value="select count(*) from article where TO_DAYS(publish_date) = TO_DAYS(NOW());",nativeQuery = true)
    public Integer todayPublish();

    /**
     * 未审核资源总数
     */
    @Query(value="select count(*) from article where state=1",nativeQuery = true)
    public Integer noAudit();

    /**
     * 根据资源id获取类别id
     */
    @Query(value = "select arc_type_id from article where article_id=?1",nativeQuery = true)
    public int getArcTypeIdByArticleId(Integer articleId);
    //10条最新资源
    @Query(value = "select * from article where state=2 order by publish_date desc limit ?1",nativeQuery = true)
    public List<Article> getNewArticle(Integer n);

    //10条热门资源(按点击排序)
    @Query(value = "select * from article where state=2 order by click desc limit ?1",nativeQuery = true)
    public List<Article> getClickArticle(Integer n);

    //10条随机资源（热搜推荐）
    @Query(value = "select * from article where state=2 order by RAND() limit ?1",nativeQuery = true)
    public List<Article> getRandomArticle(Integer n);
}
