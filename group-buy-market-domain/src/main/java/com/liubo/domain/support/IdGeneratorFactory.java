package com.liubo.domain.support;

import com.liubo.types.common.Constants;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * ID 生成器工厂：根据类型选择对应策略并生成 ID。
 *
 * @author 68
 * 2026/7/27 08:16
 */
@Component
public class IdGeneratorFactory {

    private final Map<Constants.Ids, IIdGenerator> idGeneratorMap = new EnumMap<>(Constants.Ids.class);

    public IdGeneratorFactory(List<IIdGenerator> idGenerators) {
        for (IIdGenerator idGenerator : idGenerators) {
            idGeneratorMap.put(idGenerator.getType(), idGenerator);
        }
    }

    public long nextId(Constants.Ids ids) {
        return get(ids).nextId();
    }

    private IIdGenerator get(Constants.Ids ids) {
        IIdGenerator idGenerator = idGeneratorMap.get(ids);
        if (idGenerator == null) {
            throw new IllegalArgumentException("Unsupported id generator type: " + ids);
        }
        return idGenerator;
    }
}
