package com.huice.study.setting.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.query.GoodSkuQuery;

import java.util.List;

/**定义仓储接口
 *
 */

public interface IGoodSkuRepository {
    IPage<GoodSku> findPage(GoodSkuQuery query);
    GoodSku findById(Long id);
    Long save(GoodSku goodSku);
    void update(GoodSku goodSku);
    void deleteById(Long id);
//业务方法
    void batchUpdateStatus(List<Long> ids, Integer status);
    boolean existsByStatusCodeAndStatus(String statusCode, Integer status);

}
