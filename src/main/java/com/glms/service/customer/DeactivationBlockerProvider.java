package com.glms.service.customer;

import java.util.List;

/**
 * Integration contract for Account Master and pending-item checks.
 * Implement this against the UFC dependency APIs before enabling deactivation checks.
 */
public interface DeactivationBlockerProvider {
    List<String> findBlockers(Long customerInternalId);
}
