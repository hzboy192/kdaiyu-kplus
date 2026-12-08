package cn.kdaiy.common.boot.config;

import com.mybatisflex.core.FlexGlobalConfig;
import com.mybatisflex.core.audit.AuditManager;
import com.mybatisflex.core.dialect.DbType;
import com.mybatisflex.core.dialect.DialectFactory;
import com.mybatisflex.core.dialect.KeywordWrap;
import com.mybatisflex.core.dialect.LimitOffsetProcessor;
import com.mybatisflex.core.dialect.impl.CommonsDialectImpl;
import com.mybatisflex.core.query.QueryColumnBehavior;
import com.mybatisflex.spring.boot.MyBatisFlexCustomizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class MyBatisFlexConfig implements MyBatisFlexCustomizer {
    
    @Value("${mybatis-flex.audit-sql-enable:false}")
    private Boolean auditEnabled;

    @Override
    public void customize(FlexGlobalConfig flexGlobalConfig) {
        flexGlobalConfig.setPrintBanner(false);
        flexGlobalConfig.setLogicDeleteColumn("del_flag");
        flexGlobalConfig.setDbType(DbType.POSTGRE_SQL);
        // 自定义方言设置，处理postgresql生成的SQL中字段带双引号问题。
        DialectFactory.registerDialect(DbType.POSTGRE_SQL, new CommonsDialectImpl(KeywordWrap.NONE, LimitOffsetProcessor.POSTGRESQL));

        // 使用内置规则自动忽略 null 和 空白字符串
        QueryColumnBehavior.setIgnoreFunction(QueryColumnBehavior.IGNORE_BLANK);
        //开启审计功能
        AuditManager.setAuditEnable(auditEnabled);

        //设置 SQL 审计收集器
        AuditManager.setMessageCollector(auditMessage -> {
            log.debug("==> SQL: {}, Cost: {}", auditMessage.getFullSql().replaceAll("[\\r\\n\\t]+", "").replaceAll("[ ]+", " "), auditMessage.getElapsedTime());
        });
    }
}
