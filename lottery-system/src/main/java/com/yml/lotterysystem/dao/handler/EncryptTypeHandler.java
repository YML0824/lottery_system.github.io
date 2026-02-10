package com.yml.lotterysystem.dao.handler;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import com.yml.lotterysystem.dao.dataobject.Encrypt;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * User: YY_ang
 */
@MappedTypes(Encrypt.class)                 //被处理的类型
@MappedJdbcTypes({JdbcType.VARCHAR})        //转换后的JDBC 类型
public class EncryptTypeHandler extends BaseTypeHandler<Encrypt> {
    //密钥
    private final byte[] KEY = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);

    /**
     * 设置非空参数到 PreparedStatement
     * 将 Encrypt 对象转换为数据库可存储的加密字符串
     *
     * @param ps PreparedStatement 对象
     * @param i 参数索引位置（从1开始）
     * @param parameter 要设置的 Encrypt 对象
     * @param jdbcType JDBC 类型（可空）
     * @throws SQLException 如果设置参数时发生错误
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Encrypt parameter, JdbcType jdbcType) throws SQLException {
        if(parameter == null || parameter.getValue() == null) {
            ps.setString(i, null);
            return;
        }

        //加密
        AES  aes = SecureUtil.aes(KEY);
        String  str = aes.encryptHex(parameter.getValue());
        ps.setString(i, str);
    }

    //获取值
    @Override
    public Encrypt getNullableResult(ResultSet rs, String columnName) throws SQLException {

        return decrypt(rs.getString(columnName));
    }

    //获取值
    @Override
    public Encrypt getNullableResult(ResultSet rs, int columnIndex) throws SQLException {

        return decrypt(rs.getString(columnIndex));
    }

    //获取值
    @Override
    public Encrypt getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {

        return decrypt( cs.getString(columnIndex) );
    }

    //解密
    private Encrypt decrypt(String str) {
        if(!StringUtils.hasText(str)) {
            return null;
        }
        return new Encrypt(SecureUtil.aes(KEY).decryptStr(str));
    }
}
