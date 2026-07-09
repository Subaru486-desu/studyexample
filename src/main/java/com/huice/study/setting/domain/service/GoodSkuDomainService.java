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
private IGoodSkuRepository goodSkuRepository;//准备好接口



//按照ID搜索查询
    public GoodSku findById(Long id) {
        return goodSkuRepository.findById(id);
    }

    public void validateGoodSkuExists(Long id) {
        GoodSku existing = goodSkuRepository.findById(id);
        if (existing == null) {
            throw new SystemException("WAREHOUSE_NOT_FOUND", "商品不存在");
        }
    }




//第一个功能，创建新商品 这个是领域层的，因为是领域层层调动领域层业务
    public Long createGoodSku(GoodSku goodSku){
goodSku.initDefaults();
        try {
           return goodSkuRepository.save(goodSku);
        } catch (Exception e) {
            if (isDuplicateKeyException(e)) {
                throw new SystemException("WAREHOUSE_CODE_EXISTS", "商品已存在");
            }
            throw e;
        }//这个也要看  如果最后返回的话，会被储存两遍

    }
//差一个单品查找

//变更判断功能，这个日志生成功能在领域层entity里面设定，而在领域服务层制作完整的打印功能，需要在appliciation层进行应用

public String computeChangeMessage(GoodSku old,GoodSku newGoodSku){
        return old.computeChangeMessage(newGoodSku);
}

    //修改更新
public void upadteGoodSku(GoodSku goodSku,Long id){
        goodSku.setId(id);//更新商品的id
//    goodSku.setUpdateTime(LocalDateTime.now());
    //还得对仓储进行判断是否有重复异常
    try {
        goodSkuRepository.update(goodSku);
    } catch (Exception e) {
        if (isDuplicateKeyException(e)) {
            throw new SystemException("GOODSKU_CODE_EXISTS", "商品编码已存在");
        }
        throw e;
    }
}



    //删除功能
public void deleteGoodSku(Long id){
        //需要仓储去删除
goodSkuRepository.deleteById(id);
}


    /**
     * 判断异常是否为 DuplicateKeyException。
     *
     * ★ 为什么用 while(cause != null) 遍历 cause 链？
     *   Spring 的事务管理可能会把原始异常包在多层的 RuntimeException 中，
     *   真正的 DuplicateKeyException 可能在最内层。
     *   getCause() 获取原始异常 → 再 getCause() 获取更原始的异常 → 直到 null。
     *   学习异常链：https://docs.oracle.com/javase/tutorial/essential/exceptions/chained.html
     */
    private boolean isDuplicateKeyException(Exception e) {
        Throwable cause = e;
        while (cause != null) {
            if (cause instanceof DuplicateKeyException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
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
