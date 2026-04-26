package com.dahaiwuliang.code.lucene;

import com.dahaiwuliang.code.entity.ArcType;
import com.dahaiwuliang.code.entity.Article;
import com.dahaiwuliang.code.entity.User;
import com.dahaiwuliang.code.util.DateUtil;
import com.dahaiwuliang.code.util.StringUtil;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.search.highlight.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class ArticleIndex {
    private Directory dir = null;

    //从配置文件中读取名为 lucenePath 的属性值，并将其注入到 lucenePath 字段中，表示 Lucene 索引文件的路径。
    @Value("${lucenePath}")
    private String lucenePath;

    /**
     * 获取IndexWriter实例
     * @return
     */
    private IndexWriter getWriter() throws Exception {
        //打开一个 FSDirectory 对象，表示 Lucene 索引文件的存储目录
        dir = FSDirectory.open(Paths.get(lucenePath));
        //创建一个中文智能分词器 SmartChineseAnalyzer，用于分析文本内容
        SmartChineseAnalyzer analyzer = new SmartChineseAnalyzer();
        //创建一个 IndexWriterConfig 对象，配置索引写入器，传入上一步创建的分词器。
        IndexWriterConfig iwc = new IndexWriterConfig(analyzer);
        //创建一个 IndexWriter 对象，用于创建、修改和删除 Lucene 索引。这里传入了存储目录和配置对象
        IndexWriter writer = new IndexWriter(dir,iwc);
        return writer;
    }

    //因为Lucene就是基于索引锁事务的框架，所以所有的CRUD操作都要调用ReentrantLock，还有将具体的操作语句放到try catch语句中
    /**
     * 添加资源索引
     */
    public void addIndex(Article article){
        //创建一个可重入锁 ReentrantLock 对象，并加锁，确保多线程环境下的线程安全
        ReentrantLock lock = new ReentrantLock();
        lock.lock();
        try {
            //获取 IndexWriter 对象
            IndexWriter writer = getWriter();
            //将文章对象转换为 Lucene 文档对象
            Document doc = getIndexableFields(article);
            //使用获取到的 IndexWriter 对象将文档添加到 Lucene 索引中
            writer.addDocument(doc);
            //关闭indexwriter后解锁，正常来说是writer.commit();语句解锁更好
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            lock.unlock();
        }
    }

    /**
     * 修改资源索引
     */
    public void updateIndex(Article article){
        ReentrantLock lock = new ReentrantLock();
        lock.lock();
        try {
            IndexWriter writer = getWriter();
            Document doc = getIndexableFields(article);
            writer.updateDocument(new Term("id",String.valueOf(article.getArticleId())),doc);
            // close() 方法被调用，这个方法会自动提交未提交的事务并关闭 IndexWriter，从而将更改持久化到磁盘上
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            lock.unlock();
        }
    }

    //索引库是搜索引擎的核心组成部分，它负责将文档数据转换为可被搜索的结构，提供高效的检索功能
    private Document getIndexableFields(Article article) throws Exception{
        //档被转换为 Document 对象存储在索引中，Document 对象由多个 Field 组成
        Document doc = new Document();
        //将对象中的各个字段映射到 Document 的各个 Field 中，并指定字段的类型，以便在搜索时能够准确地匹配和检索
        //StringField 存储的是单个不分词的字符串，而 TextField 存储的是可被分词的文本，通常用于存储文章内容等需要进行全文检索的信息
        /**
         * 第一个参数是字段的名称，用于标识这个字段在索引中的含义，比如 "id"、"name" 等。
         * 第二个参数是字段的值，表示要存储的具体内容，可以是字符串、数字等。
         * 第三个参数是一个枚举值，表示字段是否需要被存储。枚举类型 Field.Store 有两个值：YES 表示需要存储字段值，NO 表示不需要存储字段值。通常情况下，如果需要在搜索结果中显示字段的内容，就需要将其存储。
         */
        doc.add(new StringField("id", String.valueOf(article.getArticleId()), Field.Store.YES));
        doc.add(new TextField("name", article.getName(), Field.Store.YES));
        doc.add(new StringField("publishDate", DateUtil.formatDate(article.getPublishDate(), "yyyy-MM-dd HH:mm"), Field.Store.YES));
        doc.add(new TextField("content", article.getContentNoTag(), Field.Store.YES));
        doc.add(new StringField("points", String.valueOf(article.getPoints()), Field.Store.YES));
        doc.add(new StringField("click", String.valueOf(article.getClick()), Field.Store.YES));
        doc.add(new StringField("arcTypeName", article.getArcType().getArcTypeName(), Field.Store.YES));
        doc.add(new StringField("headPortrait", article.getUser().getHeadPortrait(), Field.Store.YES));
        doc.add(new StringField("nickname", article.getUser().getNickname(), Field.Store.YES));
        doc.add(new StringField("isVip", String.valueOf(article.getUser().isVip()), Field.Store.YES));
        doc.add(new StringField("vipGrade", String.valueOf(article.getUser().getVipGrade()), Field.Store.YES));
        doc.add(new StringField("isFree", String.valueOf(article.isFree()), Field.Store.YES));
        doc.add(new StringField("isHot", String.valueOf(article.isHot()), Field.Store.YES));
        return doc;
    }

    /**
     * 删除资源索引
     */
    public void deleteIndex(String id){
        ReentrantLock lock = new ReentrantLock();
        lock.lock();
        try {
            IndexWriter writer = getWriter();
            //使用 deleteDocuments() 方法删除指定 Term 的文档
            //Term表示要更新的文档的唯一标识通常是指定文档的某个唯一字段，比如文档的 ID。
            writer.deleteDocuments(new Term("id",id));
            //强制删除，合并删除的文档在删除文档后，索引文件可能会产生碎片，这会影响搜索性能和索引文件大小。调用 forceMergeDeletes() 方法可以将这些碎片合并
            writer.forceMergeDeletes();
            //对索引的更改保存到磁盘上。在更新索引时，需要手动提交事务来确保更新的操作被持久化
            writer.commit();
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            lock.unlock();
        }
    }

    /**
     * 查询资源无高亮列表
     */
    public List<Article> searchNoHighLighter(String q) throws IOException, ParseException {
        /**
         * ^ 表示匹配除了指定字符集以外的任意字符。
         * 0-9 表示匹配数字 0 到 9。
         * a-zA-Z 表示匹配英文字母 a 到 z 和 A 到 Z。
         * \u4e00-\u9fa5 表示匹配中文字符范围，即从Unicode编码中的第一个中文字符到最后一个中文字符。
         */
        q = q.replaceAll("[^0-9a-zA-Z\u4e00-\u9fa5]","");
        dir = FSDirectory.open(Paths.get(lucenePath));
        // 读取索引目录并创建索引搜索器
        IndexReader reader = DirectoryReader.open(dir);
        IndexSearcher is = new IndexSearcher(reader);
        SmartChineseAnalyzer analyzer = new SmartChineseAnalyzer();
        // 创建查询解析器，用于解析查询字符串。参数为希望查询名称字段中包含查询字符串的文档
        QueryParser parser = new QueryParser("name",analyzer);
        // 该对象表示了一个完整的查询条件，包括要搜索的字段、搜索的内容、搜索的逻辑关系等信息。生成的 Query 对象可以直接传递给 Lucene 的搜索引擎，执行搜索操作
        Query query = parser.parse(q);
        QueryParser parser2 = new QueryParser("content",analyzer);
        Query query2 = parser2.parse(q);
        //用于构建布尔查询的辅助类，可以将多个查询条件组合成一个布尔查询
        BooleanQuery.Builder booleanQuery = new BooleanQuery.Builder();
        booleanQuery.add(query, BooleanClause.Occur.SHOULD);
        booleanQuery.add(query2, BooleanClause.Occur.SHOULD);
        //搜索条件是通过 booleanQuery.build() 方法构建出的复合查询对象，最多返回10个搜索结果
        //包含了搜索匹配的文档以及每个文档的相关信息,TopDocs 中的 scoreDocs 是一个数组，包含了搜索结果的排名列表，每个元素是一个 ScoreDoc 对象。
        TopDocs hits = is.search(booleanQuery.build(),10);
        List<Article> articleList = new ArrayList<>();
        ScoreDoc[] scoreDocs = hits.scoreDocs;
        for(ScoreDoc scoreDoc:scoreDocs){
            //通过 IndexSearcher 对象 is 的 doc() 方法获取搜索结果中的文档对象 doc，其中 scoreDoc.doc 表示文档在索引中的内部编号
            Document doc = is.doc(scoreDoc.doc);
            Article article = new Article();
            //Document对象本身就是键值对集合，字符串的分析过程就是在建立键值对
            article.setArticleId(Integer.parseInt(doc.get("id")));
            article.setName(doc.get("name"));
            article.setClick(Integer.parseInt(doc.get("click")));
            articleList.add(article);
        }
        return articleList;
    }

    /**
     * 查询资源详细列表，带高亮信息
     */
    public List<Article> search(String q) throws IOException, ParseException, InvalidTokenOffsetsException, java.text.ParseException {
        q = q.replaceAll("[^0-9a-zA-Z\u4e00-\u9fa5]","");
        dir = FSDirectory.open(Paths.get(lucenePath));
        IndexReader reader = DirectoryReader.open(dir);
        IndexSearcher is = new IndexSearcher(reader);
        SmartChineseAnalyzer analyzer = new SmartChineseAnalyzer();
        QueryParser parser = new QueryParser("name",analyzer);
        Query query = parser.parse(q);
        QueryParser parser2 = new QueryParser("content",analyzer);
        Query query2 = parser2.parse(q);
        BooleanQuery.Builder booleanQuery = new BooleanQuery.Builder();
        booleanQuery.add(query, BooleanClause.Occur.SHOULD);
        booleanQuery.add(query2, BooleanClause.Occur.SHOULD);
        TopDocs hits = is.search(booleanQuery.build(),100);
        List<Article> articleList = new ArrayList<>();
        QueryScorer scorer = new QueryScorer(query);

        Fragmenter fragmenter = new SimpleSpanFragmenter(scorer);
        //将匹配的文本用 HTML 标记标记为高亮状态,接受两个参数，分别是开始标记和结束标记,表示将匹配文本用红色加粗字体显示
        SimpleHTMLFormatter simpleHTMLFormatter = new SimpleHTMLFormatter("<b><font color='red'>","</font></b>");
        Highlighter highlighter = new Highlighter(simpleHTMLFormatter,scorer);
        highlighter.setTextFragmenter(fragmenter);
        ScoreDoc[] scoreDocs = hits.scoreDocs;
        for(ScoreDoc scoreDoc:scoreDocs){
            Document doc = is.doc(scoreDoc.doc);
            Article article = new Article();
            article.setArticleId(Integer.parseInt(doc.get("id")));
            String name = doc.get("name");
            if(name!=null){
                //StringReader可将里面的字符串变成字符流
                TokenStream tokenStream = analyzer.tokenStream("name",new StringReader(name));
                //从 tokenStream 和 name 中获取最佳匹配的高亮片段。根据 tokenStream 中的词汇单元流，在原始文本 name 中找到匹配的片段，然后将匹配的关键词进行高亮处理。
                String hName = highlighter.getBestFragment(tokenStream,name);
                if(StringUtil.isEmpty(hName)){
                    article.setName(name);
                }else{
                    article.setName(hName);
                }
            }
            article.setClick(Integer.parseInt(doc.get("click")));
            article.setPublishDate(DateUtil.formatString(doc.get("publishDate"),"yyyy-MM-dd HH:mm"));
            article.setPoints(Integer.parseInt(doc.get("points")));
            article.setFree(Boolean.valueOf(doc.get("isFree")));
            article.setHot(Boolean.valueOf(doc.get("isHot")));
            ArcType arcType = new ArcType();
            arcType.setArcTypeName(doc.get("arcTypeName"));
            article.setArcType(arcType);
            User user = new User();
            user.setHeadPortrait(doc.get("headPortrait"));
            user.setNickname(doc.get("nickname"));
            user.setVip(Boolean.valueOf(doc.get("isVip")));
            user.setVipGrade(Integer.parseInt(doc.get("vipGrade")));
            article.setUser(user);
            articleList.add(article);
        }
        return articleList;
    }
}
