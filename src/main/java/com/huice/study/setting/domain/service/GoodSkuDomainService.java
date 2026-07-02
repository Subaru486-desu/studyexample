package com.huice.study.setting.domain.service;

import org.springframework.stereotype.Service;

/**
 * 仓库领域服务 —— 封装"仓库"这个业务概念的核心操作逻辑。
 *
 * 领域服务（Domain Service） vs 应用服务（Application Service）：
 *   领域服务：跟业务强相关，一个方法对应一个业务规则（如"创建仓库时需要检查编码唯一性"）
 *   应用服务：编排多个领域服务，处理事务、锁、日志等"非业务"的横切关注点
 *
 * @Service 注解：
 *   Spring 会把这个类实例化并放入容器（IoC 容器）。
 *   ★ IoC（控制反转）：不是 new 出来的对象，而是 Spring 帮你创建和管理。
 *   参考 Spring IoC 入门：https://docs.spring.io/spring-framework/reference/core/beans/introduction.html
 */

@Service
public class GoodSkuDomainService {
    //一个方法对应一个业务规则 等会儿把规则准备好


}
