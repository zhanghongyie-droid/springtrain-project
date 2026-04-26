package com.dahaiwuliang.code.service.impl;

import com.dahaiwuliang.code.entity.ArcType;
import com.dahaiwuliang.code.entity.Article;
import com.dahaiwuliang.code.repository.ArticleRepository;
import com.dahaiwuliang.code.run.StartupRunner;
import com.dahaiwuliang.code.service.ArcTypeService;
import com.dahaiwuliang.code.service.ArticleService;
import com.dahaiwuliang.code.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Transactional
@Service("articleService")
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private ArcTypeService arcTypeService;

    @Autowired
    @Lazy
    private StartupRunner startupRunner;

    @Autowired
    private RedisTemplate<Object,Object> redisTemplate;

    private RedisSerializer redisSerializer = new StringRedisSerializer();

    //创建了一个匿名内部类的实例，实现了 Specification 接口，并覆写了其中的 toPredicate 方法。这个方法用于构建查询条件
    @Override
    public List<Article> list(Article s_article, String nickname, String s_bpublishDate, String s_epublishDate, Integer page, Integer pageSize, Sort.Direction direction, String... properties) {
        Page<Article> pageArticle = articleRepository.findAll(new Specification<Article>() {
            //Root<Article> root: 表示查询的根对象，即查询的起始对象。
            //CriteriaQuery<?> criteriaQuery: 表示 JPA 查询的查询对象。
            //CriteriaBuilder cb: 表示用于构建查询条件的构建器对象。
            @Override
            public Predicate toPredicate(Root<Article> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder cb) {
                return getPredicate(root, cb, s_bpublishDate, s_epublishDate, nickname, s_article);
            }
        }, PageRequest.of(page-1,pageSize,direction,properties));//创建了一个分页请求对象，表示查询结果的分页信息。如果不需要分页删掉即可
        return pageArticle.getContent();
    }

    @Override
    public Long getCount(Article s_article, String nickname, String s_bpublishDate, String s_epublishDate) {
        Long count = articleRepository.count(new Specification<Article>() {
            @Override
            public Predicate toPredicate(Root<Article> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder cb) {
                return getPredicate(root, cb, s_bpublishDate, s_epublishDate, nickname, s_article);
            }
        });
        return count;
    }

    /**
     * 查询条件
     * @param root
     * @param cb
     * @param s_bpublishDate
     * @param s_epublishDate
     * @param nickname
     * @param s_article
     * @return
     */
    private Predicate getPredicate(Root<Article> root, CriteriaBuilder cb, String s_bpublishDate, String s_epublishDate, String nickname, Article s_article) {
        //if 语句构建的查询条件将会以 AND 的方式连接起来，因此最终的查询结果需要同时满足所有的条件。
        Predicate predicate = cb.conjunction();
        //如果传入的开始发布日期不为空，则添加一个大于等于开始发布日期的查询条件。
        if (StringUtil.isNotEmpty(s_bpublishDate)) {
            predicate.getExpressions().add(cb.greaterThanOrEqualTo(root.get("publishDate").as(String.class), s_bpublishDate));
        }
        //如果传入的结束发布日期不为空，则添加一个小于等于结束发布日期的查询条件。
        if (StringUtil.isNotEmpty(s_epublishDate)) {
            predicate.getExpressions().add(cb.lessThanOrEqualTo(root.get("publishDate").as(String.class), s_epublishDate));
        }
        //如果传入的昵称不为空，则添加一个模糊查询条件，用于查询用户昵称包含传入的昵称的文章。
        if (StringUtil.isNotEmpty(nickname)) {            //昵称
            predicate.getExpressions().add(cb.like(root.get("user").get("nickname"), "%" + nickname + "%"));
        }
        //果传入的文章对象不为空，则根据文章对象的各个属性构建相应的查询条件。
        if (s_article != null) {
            if (StringUtil.isNotEmpty(s_article.getName())) {         //标题
                predicate.getExpressions().add(cb.like(root.get("name"), "%" + s_article.getName() + "%"));
            }
            if (s_article.isHot()) {                              //是否热门
                predicate.getExpressions().add(cb.equal(root.get("isHot"), 1));
            }
            if (s_article.getArcType() != null && s_article.getArcType().getArcTypeId() != null) {      //类型
                predicate.getExpressions().add(cb.equal(root.get("artType").get("artTypeId"), s_article.getArcType().getArcTypeId()));
            }
            if (s_article.getUser() != null && s_article.getUser().getUserId() != null) {               //用户
                predicate.getExpressions().add(cb.equal(root.get("user").get("userId"), s_article.getUser().getUserId()));
            }
            if (s_article.getState() != null) {                                         //审核状态
                predicate.getExpressions().add(cb.equal(root.get("state"), s_article.getState()));
            }
            if (!s_article.isUseful()) {                                         //资源链接是否有效
                predicate.getExpressions().add(cb.equal(root.get("isUseful"), false));
            }
        }
        return predicate;
    }

    //@Transational注解确保redis和数据库的保存操作在同一个事务中
    @Override
    public void save(Article article) {
        if(article.getState()==2){
            redisTemplate.setKeySerializer(redisSerializer);
            redisTemplate.opsForValue().set("article_"+article.getArticleId(),article);//把审核通过的资源放到redis
            startupRunner.loadData();
        }
        articleRepository.save(article);
    }

    @Override
    public void delete(Integer id) {
        redisTemplate.opsForList().remove("allarticleId",0,id);
        int arcTypeId = articleRepository.getArcTypeIdByArticleId(id);
        redisTemplate.opsForList().remove("article_type_"+arcTypeId,0,id);
        redisTemplate.delete("article_"+id);
        articleRepository.deleteById(id);
    }


    @Override
    public Article getById(Integer id) {
        if(redisTemplate.hasKey("article_"+id)){
            //Object转Article
            return (Article)redisTemplate.opsForValue().get("article_"+id);
        }else{
            //redis中找不到就去数据库找再保存到redis中
            Article article = articleRepository.getOne(id);
            if(article.getState()==2) {          //把审核通过的资源放到redis
                //设置redis的序列化 指定传输字符串键值对
                redisTemplate.setKeySerializer(redisSerializer);
                redisTemplate.opsForValue().set("article_" + article.getArticleId(), article);
            }
            return article;
        }
    }

    @Override
    public Map<String, Object> list(String type, Integer page, Integer pageSize) {
        //1、初始化redis模版 初始化返回值
        /**
         * 这三行代码是用于配置 RedisTemplate 的序列化器，并获取 RedisTemplate 对象中的 `ValueOperations` 和 `ListOperations`。
         *
         * 1. `redisTemplate.setKeySerializer(redisSerializer);`：
         * 这行代码设置 RedisTemplate 的 key 序列化器为 `redisSerializer`，即指定 Redis 中 key 的序列化方式。
         * 在 Redis 中，key 是以字节序列的形式存储的，因此需要对 key 进行序列化以便存储和检索。
         * 通常情况下，会使用 StringRedisSerializer 作为 key 的序列化器，它会将 key 序列化为字符串形式。
         *
         * 2. `ValueOperations<Object, Object> opsForValue = redisTemplate.opsForValue();`：
         * 这行代码获取 RedisTemplate 对象中用于操作值的 `ValueOperations` 对象。
         * 通过这个对象，可以进行各种对值的操作，如设置值、获取值、删除值等。
         *
         * 3. `ListOperations<Object,Object> opsForList = redisTemplate.opsForList();`：
         * 这行代码获取 RedisTemplate 对象中用于操作列表的 `ListOperations` 对象。
         * 通过这个对象，可以对 Redis 中的列表进行操作，如向列表添加元素、获取列表中的元素、删除列表中的元素等。
         * 总的来说，这三行代码用于配置 RedisTemplate 的序列化器，并获取 RedisTemplate 中用于操作值和列表的操作对象，以便后续对 Redis 进行操作。
         */
        redisTemplate.setKeySerializer(redisSerializer);
        ValueOperations<Object, Object> opsForValue = redisTemplate.opsForValue();//普通键值对操作对象
        ListOperations<Object,Object> opsForList = redisTemplate.opsForList();//list数据类型操作对象

        Map<String,Object> resultMap = new HashMap<>();
        List<Article> tempList = new ArrayList<>();
        //2、判断redis有没有资源列表
        Boolean flag = redisTemplate.hasKey("allarticleId");
        //3、如果redis里没有资源列表，去数据库查询
        if(!flag){
            //3.1、遍历资源列表
            List<Article> listStatePass = listStatePass();
            for(Article a:listStatePass){
                //3.2、将每一个资源放到redis
                opsForValue.set("article_"+a.getArticleId(),a);
                //3.3、将每一个资源id推入redis的allarticleId列表
                opsForList.rightPush("allarticleId",a.getArticleId());
                //3.4、遍历资源类型列表，将该资源推入相应的redis资源类型列表
                List<ArcType> arcTypeList = arcTypeService.listAll(Sort.Direction.ASC,"sort");
                for(ArcType arcType:arcTypeList){
                    if(a.getArcType().getArcTypeId().intValue() == arcType.getArcTypeId().intValue()){
                        opsForList.rightPush("article_type_"+arcType.getArcTypeId(),a.getArticleId());//如果redis中没有对应键名的list会自动创建
                    }
                }
            }
        }

        //4、分页资源列表并且返回当前页
        long start = (page-1)*pageSize;
        long end = pageSize*page - 1;
        List idList;
        long count;
        if("all".equals(type)){
            idList = opsForList.range("allarticleId",start,end);
            count = opsForList.size("allarticleId");
        }else{
            idList = opsForList.range("article_type_"+type,start,end);
            count = opsForList.size("article_type_"+type);
        }
        for(Object id:idList){
            tempList.add((Article) opsForValue.get("article_"+id));
        }
        resultMap.put("data",tempList);
        resultMap.put("count",count);
        return resultMap;
    }

    @Override
    public List<Article> listStatePass() {
        return articleRepository.findAll(new Specification<Article>() {
            @Override
            public Predicate toPredicate(Root<Article> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                Predicate predicate = criteriaBuilder.conjunction();
                predicate.getExpressions().add((criteriaBuilder.equal(root.get("state"),2)));
                return predicate;
            }
        },Sort.by(Sort.Direction.DESC,"publishDate"));
    }

    @Override
    public void updateClick(Integer articleId) {
        articleRepository.updateClick(articleId);
        Article article = articleRepository.getOne(articleId);
        //修改完数据的同时要更新redis里面的数据
        if(article.getState()==2) {          //把审核通过的资源放到redis
            redisTemplate.setKeySerializer(redisSerializer);
            redisTemplate.opsForValue().set("article_" + article.getArticleId(), article);
        }
    }

    @Override
    public Integer todayPublish() {
        return articleRepository.todayPublish();
    }

    @Override
    public Integer noAudit() {
        return articleRepository.noAudit();
    }

    @Override
    public List<Article> getNewArticle(Integer n) {
        return articleRepository.getNewArticle(n);
    }

    @Override
    public List<Article> getClickArticle(Integer n) {
        return articleRepository.getClickArticle(n);
    }

    @Override
    public List<Article> getRandomArticle(Integer n) {
        return articleRepository.getRandomArticle(n);
    }
}
