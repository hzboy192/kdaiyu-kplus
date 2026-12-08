package cn.kdaiy.common.boot.ext.flex;

import com.mybatisflex.core.FlexGlobalConfig;
import com.mybatisflex.core.dialect.DbType;
import com.mybatisflex.core.dialect.DialectFactory;
import com.mybatisflex.core.query.FunctionQueryColumn;
import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.query.QueryMethods;
import com.mybatisflex.core.util.LambdaGetter;
import com.mybatisflex.core.util.LambdaUtil;

import static cn.kdaiy.common.boot.ext.flex.FuncName.COALESCE;

/**
 * MyBatis-flex 查询函数
 *
 * @author: peng_hao
 * @date: 2025/1/20 15:30:18
 * @version: v1.0
 */
public class MyQueryMethods {
    
    /**
     * COALESCE 函数。
     */
    public static QueryColumn coalesce(String nullColumn, String elseColumn) {
        return new FunctionQueryColumn(COALESCE, new QueryColumn(nullColumn), new QueryColumn(elseColumn));
    }

    /**
     * COALESCE 函数。
     */
    public static QueryColumn coalesce(QueryColumn nullColumn, QueryColumn elseColumn) {
        return new FunctionQueryColumn(COALESCE, nullColumn, elseColumn);
    }

    /**
     * COALESCE 函数。
     */
    public static <N, E> QueryColumn coalesce(LambdaGetter<N> nullColumn, LambdaGetter<E> elseColumn) {
        return new FunctionQueryColumn(COALESCE, LambdaUtil.getQueryColumn(nullColumn), LambdaUtil.getQueryColumn(elseColumn));
    }

    /**
     * COALESCE 函数。
     */
    public static <N> QueryColumn coalesce(LambdaGetter<N> nullColumn, QueryColumn elseColumn) {
        return coalesce(LambdaUtil.getQueryColumn(nullColumn), elseColumn);
    }

    /**
     * COALESCE 函数。
     */
    public static <N> QueryColumn coalesce(LambdaGetter<N> nullColumn, String elseColumn) {
        return coalesce(nullColumn, new QueryColumn(elseColumn));
    }

    public static QueryColumn DlIfNull(String nullColumn, String elseColumn) {
        if (DialectFactory.getHintDbType().equals(DbType.POSTGRE_SQL)) {
            return coalesce(nullColumn, elseColumn);
        } else {
            return QueryMethods.ifNull(nullColumn, elseColumn);
        }
    }

    public static QueryColumn DlIfNull(QueryColumn nullColumn, QueryColumn elseColumn) {
        if (FlexGlobalConfig.getDefaultConfig().getDbType().equals(DbType.POSTGRE_SQL)) {
            return coalesce(nullColumn, elseColumn);
        } else {
            return QueryMethods.ifNull(nullColumn, elseColumn);
        }
    }

    public static <N, E> QueryColumn DlIfNull(LambdaGetter<N> nullColumn, LambdaGetter<E> elseColumn) {
        if (FlexGlobalConfig.getDefaultConfig().getDbType().equals(DbType.POSTGRE_SQL)) {
            return coalesce(nullColumn, elseColumn);
        } else {
            return QueryMethods.ifNull(nullColumn, elseColumn);
        }
    }

    public static <N> QueryColumn DlIfNull(LambdaGetter<N> nullColumn, String elseColumn) {
        if (FlexGlobalConfig.getDefaultConfig().getDbType().equals(DbType.POSTGRE_SQL)) {
            return coalesce(nullColumn, elseColumn);
        } else {
            return QueryMethods.ifNull(nullColumn, elseColumn);
        }
    }
}
