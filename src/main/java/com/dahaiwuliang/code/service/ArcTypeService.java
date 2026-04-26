package com.dahaiwuliang.code.service;

import com.dahaiwuliang.code.entity.ArcType;
import javafx.scene.shape.Arc;
import org.springframework.data.domain.Sort.Direction;

import java.util.List;

public interface ArcTypeService {
    /**
     *分页查询资源类型列表
     * @param page
     * @param pageSize
     * @param direction
     * @param properties
     * @return
     */
    public List<ArcType> list(Integer page, Integer pageSize, Direction direction, String... properties);

    /**
     *查询资源类型列表
     * @param direction
     * @param properties
     * @return
     */
    public List listAll(Direction direction, String... properties);

    /**
     * 获取总记录数
     */
    public Long getCount();

    /**
     * 添加或修改资源类型
     */
    public void save(ArcType arcType);

    /**
     * 根据id删除一条资源类型
     */
    public void delete(Integer id);

    /**
     * 根据id查询一条资源类型
     */
    public ArcType getById(Integer id);

}
