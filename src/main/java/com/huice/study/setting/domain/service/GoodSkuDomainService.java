package com.huice.study.setting.domain.service;

import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.entity.Warehouse;
import com.huice.study.setting.domain.repository.IGoodSkuRepository;
import com.huice.study.support.domain.exception.SystemException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 仓库领域服务 —— 封装"仓库"这个业务概念的核心操作逻辑。
 * 领域服务（Domain Service） vs 应用服务（Application Service）：
 *   领域服务：跟业务强相关，一个方法对应一个业务规则（如"创建仓库时需要检查编码唯一性"）
 *   应用服务：编排多个领域服务，处理事务、锁、日志等"非业务"的横切关注点
 *   Spring 会把这个类实例化并放入容器（IoC 容器）。
 *   ★ IoC（控制反转）：不是 new 出来的对象，而是 Spring 帮你创建和管理。
 *   参考 Spring IoC 入门：https://docs.spring.io/spring-framework/reference/core/beans/introduction.html
 */




@Service  //注解声明是业务层
public class GoodSkuDomainService {


@Resource
private IGoodSkuRepository goodSkuRepository;//准备一个能调用接口方法的对象



//按照ID搜索查询，一些功能依赖这个
    public GoodSku findById(Long id) {
        return goodSkuRepository.findById(id);
    }



//第一个功能，创建新商品 这个是领域层的，因为是领域层层调动领域层业务
    public Long createGoodSku(GoodSku goodSku){
       goodSku.initDefaults();

           return goodSkuRepository.save(goodSku);


    }

    //修改更新
public void upadteGoodSku(GoodSku goodSku,Long id){
        goodSku.setId(id);//要更新商品的id，把一个要更新的


        goodSkuRepository.update(goodSku);

}



    //删除功能，直接删除
public void deleteGoodSku(Long id){
        //需要仓储去删除
goodSkuRepository.deleteById(id);
}




    /**
     * 批量更新状态
     */
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        goodSkuRepository.batchUpdateStatus(ids, status);
    }

    /**
     * 检查状态码是否被【启用(1)】的商品占用
     */
    public boolean isStatusCodeOccupied(String statusCode, Integer status) {
        return goodSkuRepository.existsByStatusCodeAndStatus(statusCode, status);
    }

    public boolean existsActiveSkuCodeExceptIds(String skuCode, List<Long> excludeIds) {
        // 修改：给批量启用使用，判断 skuCode 是否被本次选择之外的启用商品占用。---486sesu--
        return goodSkuRepository.existsActiveSkuCodeExceptIds(skuCode, excludeIds);
    }
}
