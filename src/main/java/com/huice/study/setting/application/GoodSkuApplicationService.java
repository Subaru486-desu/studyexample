package com.huice.study.setting.application;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.infrastructure.lock.GoodSkuLockKeys;
import com.huice.study.infrastructure.lock.WarehouseLockKeys;
import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.query.GoodSkuQuery;
import com.huice.study.setting.domain.repository.IGoodSkuRepository;
import com.huice.study.setting.domain.service.GoodSkuDomainService;
import com.huice.study.setting.interfaces.web.vo.GoodSkuVO;
import com.huice.study.support.domain.exception.SystemException;
import com.huice.study.support.lock.IDistributedObjectLock;
import com.huice.study.support.lock.ISingleObjectLocker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
，目前看来更像是指挥层，按照过去思想，应该是类似于项目主函数那样，调度领域层的方法来处理仓储层的数据，
 是要用来处理日志这样的横切向业务*
 *也就是说可以最后去处理
 *
 *
 * */

@Slf4j

@Service
public class GoodSkuApplicationService {










    @Resource
    public IGoodSkuRepository goodSkuRepository;


    @Resource
    private GoodSkuDomainService goodSkuDomainService;

    //上面的内容要使用他们的方法，依赖注入了


    @Resource
    private IDistributedObjectLock distributedObjectLock;//先无脑加入        //看我有脑放弃


    //分页查询商品
    public IPage<GoodSku> queryPage(GoodSkuQuery query) {
        return goodSkuRepository.findPage(query);
    }


    //单个商品查询
    public GoodSku getGoodSku(Long id) {
        GoodSku goodSku = goodSkuDomainService.findById(id);

        //我只需要返回商品就行
        return goodSku;
    }

    @Transactional
    public Long createGoodSku(GoodSku goodSku) {


        goodSkuDomainService.createGoodSku(goodSku);
        Long goodSkuId = goodSku.getId();         //创建后返回ID
        return goodSkuId;

    }


    //更新商品功能
    @Transactional
    public void updateGoodSku(Long id, GoodSku goodSku) {
        try (ISingleObjectLocker locker = distributedObjectLock.lock(GoodSkuLockKeys.GOODSKU, id)) {
            if (locker.isFail()) {
                // 获取锁失败：说明另一个请求正在操作同一条记录
                throw new SystemException("LOCK_FAILED", "操作过于频繁，请稍后重试");
            }
            //判断是否存在
            GoodSku existing = goodSkuDomainService.findById(id);
            if (existing == null) {
                throw new SystemException("GOODSKU_NOT_FOUND", "商品不存在");
            }
            //计算差异，使用领域层的计算变化，然后返回
            String changeMessage = goodSkuDomainService.computeChangeMessage(existing, goodSku);
            if (StringUtils.isNotBlank(changeMessage)) {
                goodSkuDomainService.upadteGoodSku(goodSku, id);
            }
        }

    }

    public void deleteGoodSku(Long id) {
        try (ISingleObjectLocker locker = distributedObjectLock.lock(GoodSkuLockKeys.GOODSKU, id)) {
            if (locker.isFail()) {
                // 获取锁失败：说明另一个请求正在操作同一条记录
                throw new SystemException("LOCK_FAILED", "操作过于频繁，请稍后重试");
            }
            GoodSku existing = goodSkuDomainService.findById(id);
            if (existing == null) {
                throw new SystemException("GOODSKU_NOT_FOUND", "商品不存在");
            }
        }
        //通过检验直接删除，不用管日志了
            goodSkuDomainService.deleteGoodSku(id);


    }


    /**
     * 极简版：批量启用/停用商品
     */
    @Transactional
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 直接指挥领域层去干活
        goodSkuDomainService.batchUpdateStatus(ids, status);
    }

    /**
     * 极简版：生成唯一状态码（不与启用的商品重复）
     */
    public String generateUniqueStatusCode() {
        int maxRetries = 10;
        String code;
        for (int i = 0; i < maxRetries; i++) {
            // 生成一个随机码（比如时间戳后6位）
            code = "SKU" + (System.currentTimeMillis() % 1000000);

            // 指挥领域层去查一下有没有冲突
            boolean isConflict = goodSkuDomainService.isStatusCodeOccupied(code, 1);

            if (!isConflict) {
                return code; // 没冲突，直接用
            }
        }
        throw new SystemException("GENERATE_CODE_FAILED", "生成状态码失败，请重试");
    }


}