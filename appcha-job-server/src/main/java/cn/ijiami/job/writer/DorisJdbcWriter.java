package cn.ijiami.job.writer;

import cn.ijiami.job.reflect.CachedClassFields;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.annotation.TableName;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

@Component
@DS("doris")
public class DorisJdbcWriter {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private CachedClassFields cachedClassFields;

    @Transactional
    public <T> int[] batchInsert(List<T> entities){
        if (entities.isEmpty()) return new int[0];

        Class<?> clazz = entities.get(0).getClass();
        String sql = generateInsertSQL(clazz);

        return jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                T entity = entities.get(i);
                List<Field> fields = cachedClassFields.getCachedFields(clazz);
                for (int j = 0; j < fields.size(); j++) {
                    Field field = fields.get(j);
                    field.setAccessible(true);
                    try {
                        Object value = cachedClassFields.convertType(field.get(entity));
                        ps.setObject(j + 1, value);
                    }catch (Exception e){
                    }
                }
            }

            @Override
            public int getBatchSize() {
                return entities.size();
            }
        });
    }

    /**
     * 动态拼接sql
     * @param clazz
     * @return
     */
    private String generateInsertSQL(Class<?> clazz) {
        List<Field> fields = cachedClassFields.getCachedFields(clazz);
        TableName annotation = clazz.getAnnotation(TableName.class);
        String tableName = annotation.value();

        List<String> columns = fields.stream()
                .map(field -> cachedClassFields.resolveColumnName(field))
                .filter(field -> StringUtils.isNotEmpty(field))
                .collect(Collectors.toList());

        return String.format("INSERT INTO %s (%s) VALUES (%s)",
                tableName,
                String.join(",", columns),
                String.join(",", Collections.nCopies(columns.size(), "?")));
    }

}
