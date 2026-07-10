package com.huice.study.setting.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.infrastructure.lock.GoodSkuLockKeys;
import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.query.GoodSkuQuery;
import com.huice.study.setting.domain.model.types.GoodSkuStatus;
import com.huice.study.setting.domain.repository.IGoodSkuRepository;
import com.huice.study.setting.domain.service.GoodSkuDomainService;
import com.huice.study.support.domain.exception.SystemException;
import com.huice.study.support.lock.IDistributedObjectLock;
import com.huice.study.support.lock.ISingleObjectLocker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service            //好像不准备final也可以？但是会不会影响计算
public class GoodSkuApplicationService {

    @Resource
    private IGoodSkuRepository goodSkuRepository;//存储层方法

    @Resource
    private GoodSkuDomainService goodSkuDomainService;

    @Resource
    private IDistributedObjectLock distributedObjectLock;

    public IPage<GoodSku> queryPage(GoodSkuQuery query) {
        return goodSkuRepository.findPage(query);
    }

    //这个好像是封装好的查询
    public GoodSku getGoodSku(Long id) {
        return goodSkuDomainService.findById(id);
    }

    @Transactional
    public Long createGoodSku(GoodSku goodSku) {




        if (StringUtils.isBlank(goodSku.getSkuCode())) {
            throw new SystemException("GOODSKU_CODE_EMPTY", "状态码不能为空");
        }

        GoodSkuStatus status = goodSku.getStatus() == null ? GoodSkuStatus.ACTIVE : goodSku.getStatus();

        if (GoodSkuStatus.ACTIVE.equals(status)
                && goodSkuDomainService.isStatusCodeOccupied(goodSku.getSkuCode(), GoodSkuStatus.ACTIVE.getCode())) {
            throw new SystemException("GOODSKU_CODE_EXISTS", "已经存在同状态码的启用商品: " + goodSku.getSkuCode());
        }








        goodSkuDomainService.createGoodSku(goodSku);


        return goodSku.getId();
    }

    @Transactional
    public void updateGoodSku(Long id, GoodSku goodSku) {
        try (ISingleObjectLocker locker = distributedObjectLock.lock(GoodSkuLockKeys.GOODSKU, id)) {
            if (locker.isFail()) {
                throw new SystemException("LOCK_FAILED", "operation is too frequent, please try again later");
            }

            GoodSku existing = goodSkuDomainService.findById(id);
            if (existing == null) {
                throw new SystemException("GOODSKU_NOT_FOUND", "good sku does not exist");
            }

            //移除日志判断，直接更新
                goodSkuDomainService.upadteGoodSku(goodSku, id);

        }
    }

    public void deleteGoodSku(Long id) {
        try (ISingleObjectLocker locker = distributedObjectLock.lock(GoodSkuLockKeys.GOODSKU, id)) {
            if (locker.isFail()) {
                throw new SystemException("LOCK_FAILED", "operation is too frequent, please try again later");
            }

            GoodSku existing = goodSkuDomainService.findById(id);
            if (existing == null) {
                throw new SystemException("GOODSKU_NOT_FOUND", "good sku does not exist");
            }
        }

        goodSkuDomainService.deleteGoodSku(id);
    }

    @Transactional
    public void batchUpdateStatus(List<Long> ids, Integer status) {


        if (ids == null || ids.isEmpty()) {
            return;
        }
        if (status == null) {
            throw new SystemException("GOODSKU_STATUS_EMPTY", "状态码不能为空");
        }
        if (!status.equals(0) && !status.equals(1)) {
            throw new SystemException("GOODSKU_STATUS_ERROR", "good sku status must be 0 or 1");
        }


        // Change: disabling can update directly; enabling must check skuCode conflicts first.---486sesu--
        if (status.equals(0)) {
            checkBeforeBatchEnable(ids);
        }

        goodSkuDomainService.batchUpdateStatus(ids, status);
    }

    private void checkBeforeBatchEnable(List<Long> ids) {      //就是为上面那个服务的，通过状态检查
        Set<String> selectedSkuCodes = new HashSet<>();

        for (Long id : ids) {
            GoodSku goodSku = goodSkuDomainService.findById(id);
            if (goodSku == null) {
                throw new SystemException("GOODSKU_NOT_FOUND", "good sku does not exist");
            }

            String skuCode = goodSku.getSkuCode();
            if (StringUtils.isBlank(skuCode)) {
                throw new SystemException("GOODSKU_CODE_EMPTY", "skuCode cannot be empty when enabling");
            }

            if (!selectedSkuCodes.add(skuCode)) { //检查选中商品是否有重复编码
                throw new SystemException("GOODSKU_CODE_DUPLICATE", "选中有重复编码: " + skuCode);
            }

            if (goodSkuDomainService.existsActiveSkuCodeExceptIds(skuCode, ids)) {
                throw new SystemException("GOODSKU_CODE_EXISTS", "已经存在同状态码的启用商品: " + skuCode);
            }
        }
    }


}
