package com.huice.study.setting.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huice.study.infrastructure.mapper.entity.PurchaseSummaryEntity;
import com.huice.study.setting.domain.model.query.PurchaseSummaryQuery;
import com.huice.study.setting.domain.repository.IPurchaseSummaryRepository;
import com.huice.study.setting.interfaces.web.vo.PurchaseSummaryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@Service
public class PurchaseSummaryApplicationService {
    @Resource
    private IPurchaseSummaryRepository purchaseSummaryRepository;

//查询页面的具体方法
    public IPage<PurchaseSummaryVO> queryPurchaseSummaryPage(PurchaseSummaryQuery query){

       //已经得到了entity，准备组装VO，实际上是在仓储层组装的VO

        IPage<PurchaseSummaryEntity> entityPage = purchaseSummaryRepository.queryPurchaseSummaryPage(query);

        List<PurchaseSummaryVO> voList = new ArrayList<>();

        for (PurchaseSummaryEntity entity : entityPage.getRecords()) {
            PurchaseSummaryVO vo = new PurchaseSummaryVO();

            vo.setSkuId(entity.getSkuId());
            vo.setSkuCode(entity.getSkuCode());
            vo.setSkuName(entity.getSkuName());
            vo.setSupplier(entity.getSupplier());
            vo.setTotalQuantity(entity.getTotalQuantity());
            vo.setTotalAmount(entity.getTotalAmount());

            voList.add(vo);
        }





        Page<PurchaseSummaryVO> voPage = new Page<>(
                entityPage.getCurrent(),
                entityPage.getSize(),
                entityPage.getTotal()
        );
//setRecords 是把当前页的数据列表放进分页对象里
        voPage.setRecords(voList);
        return voPage;



    }

}
