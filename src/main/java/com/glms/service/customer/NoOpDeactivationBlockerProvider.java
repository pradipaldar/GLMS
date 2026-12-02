
package com.glms.service.customer;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class NoOpDeactivationBlockerProvider
        implements DeactivationBlockerProvider {

    @Override
    public List<String> findBlockers(Long customerInternalId) {
        return List.of();
    }
}
