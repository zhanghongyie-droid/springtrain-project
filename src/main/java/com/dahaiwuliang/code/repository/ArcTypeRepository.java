package com.dahaiwuliang.code.repository;

import com.dahaiwuliang.code.entity.ArcType;
import com.dahaiwuliang.code.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ArcTypeRepository extends JpaRepository<ArcType,Integer>, JpaSpecificationExecutor<ArcType> {

}
