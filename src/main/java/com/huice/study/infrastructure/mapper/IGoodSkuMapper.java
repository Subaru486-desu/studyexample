package com.huice.study.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huice.study.infrastructure.mapper.entity.GoodSkuEntity;
import com.huice.study.infrastructure.mapper.entity.WarehouseEntity;
import com.huice.study.infrastructure.mapper.entity.WarehouseLogEntity;
import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.query.GoodSkuQuery;
import com.huice.study.setting.domain.model.query.WarehouseQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


///一个 Java 接口（Interface）。它通过以下两种方式与 SQL 绑定：
/// XML 映射：你在 Mapper.xml 文件中写 SQL，通过 id 与 Mapper 接口里的方法名对应。
/// 注解：直接在 Mapper 接口的方法上写 @Select("SELECT * FROM ...")
@Mapper
public interface IGoodSkuMapper extends BaseMapper<GoodSkuEntity> {
    IPage<GoodSkuEntity> selectPageByConditions(Page<GoodSkuEntity> page,
                                                  @Param("query") GoodSkuQuery query,
                                                  @Param("tenantId") String tenantId);

    GoodSkuEntity selectByIdAndTenantId(@Param("id") Long id, @Param("tenantId") String tenantId);

    // 返回值 int 表示"受影响的行数"。
    // 如果返回 0 说明没有匹配的记录，业务层可以据此判断删除是否成功。
    int deleteByIdAndTenantId(@Param("id") Long id, @Param("tenantId") String tenantId);

    // 更新时传整个 Entity 对象，MyBatis Plus 只更新非 null 字段（需要配置）。
    // @Param("entity") 对应 XML 中的 #{entity.warehouseName} 这样的写法。
    int updateByIdAndTenantId(@Param("entity") GoodSkuEntity entity, @Param("tenantId") String tenantId);

}
