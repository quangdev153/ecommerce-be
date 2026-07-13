package ecommerce.common.config;

import ecommerce.common.utils.SnowFlake;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

public class SnowflakeIdGenerator implements IdentifierGenerator {

    private final SnowFlake snowFlake = new SnowFlake();

    @Override
    public Object generate(SharedSessionContractImplementor session, Object object) {
        return snowFlake.nextId();
    }

}
