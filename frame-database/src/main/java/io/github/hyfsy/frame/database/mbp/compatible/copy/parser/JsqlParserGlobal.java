/*
 * Copyright (c) 2011-2023, baomidou (jobob@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */

package io.github.hyfsy.frame.database.mbp.compatible.copy.parser;

import io.github.hyfsy.frame.database.mbp.compatible.copy.parser.cache.JsqlParseCache;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;

/**
 * @author miemie
 * @since 2023-08-05
 */
public class JsqlParserGlobal {

    private static JsqlParserFunction<String, Statement> parserSingleFunc = CCJSqlParserUtil::parse;
    private static JsqlParserFunction<String, Statements> parserMultiFunc = CCJSqlParserUtil::parseStatements;
    private static JsqlParserFunction<String, Expression> parserConditionFunc = CCJSqlParserUtil::parseCondExpression;
    private static JsqlParseCache                         jsqlParseCache;

    public static Statement parse(String sql) throws JSQLParserException {
        if (jsqlParseCache == null) {
            return parserSingleFunc.apply(sql);
        }
        Statement statement = jsqlParseCache.getStatement(sql);
        if (statement == null) {
            statement = parserSingleFunc.apply(sql);
            jsqlParseCache.putStatement(sql, statement);
        }
        statement = parserSingleFunc.apply(sql); // 缓存拿到后会进行修改，此处临时去除缓存功能
        return statement;
    }

    public static Statements parseStatements(String sql) throws JSQLParserException {
        if (jsqlParseCache == null) {
            return parserMultiFunc.apply(sql);
        }
        Statements statements = jsqlParseCache.getStatements(sql);
        if (statements == null) {
            statements = parserMultiFunc.apply(sql);
            jsqlParseCache.putStatements(sql, statements);
        }
        statements = parserMultiFunc.apply(sql); // 缓存拿到后会进行修改，此处临时去除缓存功能
        return statements;
    }

    // addNew
    public static Expression parseCondition(String sql) throws JSQLParserException {
        if (jsqlParseCache == null) {
            return parserConditionFunc.apply(sql);
        }
        Expression expression = jsqlParseCache.get(sql, Expression.class);
        if (expression == null) {
            expression = parserConditionFunc.apply(sql);
            jsqlParseCache.put(sql, expression);
        }
        expression = parserConditionFunc.apply(sql); // 缓存拿到后会进行修改，此处临时去除缓存功能
        return expression;
    }

    public static void setParserSingleFunc(JsqlParserFunction<String, Statement> parserSingleFunc) {
        JsqlParserGlobal.parserSingleFunc = parserSingleFunc;
    }

    public static void setParserMultiFunc(JsqlParserFunction<String, Statements> parserMultiFunc) {
        JsqlParserGlobal.parserMultiFunc = parserMultiFunc;
    }

    public static void setParserConditionFunc(JsqlParserFunction<String, Expression> parserConditionFunc) {
        JsqlParserGlobal.parserConditionFunc = parserConditionFunc;
    }

    public static void setJsqlParseCache(JsqlParseCache jsqlParseCache) {
        JsqlParserGlobal.jsqlParseCache = jsqlParseCache;
    }
}
