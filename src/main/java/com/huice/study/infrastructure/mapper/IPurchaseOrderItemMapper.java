package com.huice.study.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderItemEntity;
import com.huice.study.setting.interfaces.web.vo.PurchaseOrderItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IPurchaseOrderItemMapper extends BaseMapper<PurchaseOrderItemEntity> {


//插入是不知一条数据，所以准备有个List<PurchaseOrderItemEntity> list来承载数据
int batchInsertItems(List<PurchaseOrderItemEntity> list);  //单个不需要注解起别称

    // 修改：更新采购单时先删除旧明细，再重新插入新明细。---486sesu--
    int deleteByOrderId(@Param("orderId") Long orderId);

    // 编辑回显时，根据采购单 id 查询该采购单的所有明细，并带出商品编码和名称。---486desu--
    List<PurchaseOrderItemVO> selectItemsByOrderId(@Param("orderId") Long orderId);


//    // 更新时传整个 Entity 对象，MyBatis Plus 只更新非 null 字段（需要配置）。
//    // @Param("entity") 对应 XML 中的 #{entity.warehouseName} 这样的写法。
//    int updateItemById(@Param("entity") PurchaseOrderItemEntity entity);       mybaties-plus已经有了基础功能
}

////增删查改都是在entity里面实现的，和充血模型的相互转换是在哪里完成的？
