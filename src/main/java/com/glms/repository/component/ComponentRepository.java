package com.glms.repository.component;

import com.glms.dto.component.ComponentRequest;
import com.glms.dto.component.ComponentResponse;
import com.glms.entity.component.ComponentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ComponentRepository {

    private final JdbcTemplate jdbc;

    @Value("${component.sequence}") private String sequenceSql;
    @Value("${component.insert}") private String insertSql;
    @Value("${component.updateDraft}") private String updateDraftSql;
    @Value("${component.deleteSchemeMappings}") private String deleteSchemeMappingsSql;
    @Value("${component.deleteCustomerMappings}") private String deleteCustomerMappingsSql;
    @Value("${component.insertSchemeMapping}") private String insertSchemeMappingSql;
    @Value("${component.insertCustomerMapping}") private String insertCustomerMappingSql;
    @Value("${component.findById}") private String findByIdSql;
    @Value("${component.search}") private String searchSql;
    @Value("${component.codeExists}") private String codeExistsSql;
    @Value("${component.submit}") private String submitSql;
    @Value("${component.insertApproval}") private String insertApprovalSql;
    @Value("${component.findSchemeMappings}") private String findSchemeMappingsSql;
    @Value("${component.findCustomerMappings}") private String findCustomerMappingsSql;
    @Value("${component.countChildren}") private String countChildrenSql;

    public ComponentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public ComponentResponse createDraft(ComponentRequest request, String actor) {
        Long id = jdbc.queryForObject(sequenceSql, Long.class);
        String componentId = "CMP-" + String.format("%03d", id);

        jdbc.update(insertSql, id, componentId, request.componentCode().trim(),
                request.componentName().trim(), request.description(),
                java.sql.Date.valueOf(request.effectiveFrom()),
                request.effectiveTo() == null ? null : java.sql.Date.valueOf(request.effectiveTo()),
                actor);

        replaceMappings(id, request);
        return findById(id).orElseThrow();
    }

    public ComponentResponse updateDraft(Long id, ComponentRequest request, String actor) {
        int updated = jdbc.update(updateDraftSql, request.componentName().trim(), request.description(),
                java.sql.Date.valueOf(request.effectiveFrom()),
                request.effectiveTo() == null ? null : java.sql.Date.valueOf(request.effectiveTo()),
                actor, id);

        if (updated == 0) {
            throw new IllegalArgumentException("Component not found or not in Draft status.");
        }

        replaceMappings(id, request);
        return findById(id).orElseThrow();
    }

    private void replaceMappings(Long id, ComponentRequest request) {
        jdbc.update(deleteSchemeMappingsSql, id);
        jdbc.update(deleteCustomerMappingsSql, id);

        if (request.applicableSchemeIds() != null) {
            for (String value : new LinkedHashSet<>(request.applicableSchemeIds())) {
                jdbc.update(insertSchemeMappingSql, id, value.trim());
            }
        }

        if (request.applicableCustomerIds() != null) {
            for (String value : new LinkedHashSet<>(request.applicableCustomerIds())) {
                jdbc.update(insertCustomerMappingSql, id, value.trim());
            }
        }
    }

    public Optional<ComponentResponse> findById(Long id) {
        List<ComponentResponse> rows = jdbc.query(findByIdSql, this::map, id);
        return rows.stream().findFirst();
    }

    public List<ComponentResponse> search(String componentId, String name, String mappedTo, String status) {
        String mapping = blank(mappedTo);
        String currentStatus = blank(status);

        return jdbc.query(searchSql, this::map,
                "%" + safe(componentId) + "%",
                "%" + safe(name) + "%",
                currentStatus, currentStatus,
                mapping, mapping, mapping);
    }

    public boolean codeExists(String code) {
        Integer count = jdbc.queryForObject(codeExistsSql, Integer.class, code);
        return count != null && count > 0;
    }

    public void submit(Long id, String actor) {
        int updated = jdbc.update(submitSql, actor, id);
        if (updated == 0) {
            throw new IllegalArgumentException("Only a Draft Component can be submitted.");
        }

        jdbc.update(insertApprovalSql, id, actor,
                "CMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase());
    }

    private ComponentResponse map(ResultSet rs, int row) throws SQLException {
        long id = rs.getLong("COMPONENT_PK");

        List<String> schemes = jdbc.queryForList(findSchemeMappingsSql, String.class, id);
        List<String> customers = jdbc.queryForList(findCustomerMappingsSql, String.class, id);
        Integer children = jdbc.queryForObject(countChildrenSql, Integer.class, id);

        java.sql.Date from = rs.getDate("EFFECTIVE_FROM");
        java.sql.Date to = rs.getDate("EFFECTIVE_TO");
        OffsetDateTime created = rs.getObject("CREATED_AT", OffsetDateTime.class);
        OffsetDateTime updated = rs.getObject("UPDATED_AT", OffsetDateTime.class);

        return new ComponentResponse(
                id,
                rs.getString("COMPONENT_ID"),
                rs.getString("COMPONENT_CODE"),
                rs.getString("COMPONENT_NAME"),
                rs.getString("DESCRIPTION"),
                children != null && children > 0,
                schemes,
                customers,
                from == null ? null : from.toLocalDate(),
                to == null ? null : to.toLocalDate(),
                ComponentStatus.valueOf(rs.getString("STATUS")),
                rs.getString("CREATED_BY"),
                created,
                rs.getString("UPDATED_BY"),
                updated,
                rs.getLong("VERSION_NO"));
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
