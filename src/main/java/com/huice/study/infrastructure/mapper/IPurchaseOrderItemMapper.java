package com.huice.study.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderItemEntity;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface IPurchaseOrderItemMapper extends BaseMapper<PurchaseOrderItemEntity> {


//插入是不知一条数据，所以准备有个List<PurchaseOrderItemEntity> list来承载数据
int batchInsertItems(List<PurchaseOrderItemEntity> list);  //单个不需要注解起别称


//    // 更新时传整个 Entity 对象，MyBatis Plus 只更新非 null 字段（需要配置）。
//    // @Param("entity") 对应 XML 中的 #{entity.warehouseName} 这样的写法。
//    int updateItemById(@Param("entity") PurchaseOrderItemEntity entity);       mybaties-plus已经有了基础功能
}

////增删查改都是在entity里面实现的，和充血模型的相互转换是在哪里完成的？