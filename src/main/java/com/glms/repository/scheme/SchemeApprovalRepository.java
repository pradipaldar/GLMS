package com.glms.repository.scheme;

import com.glms.dto.scheme.ApprovalResponse;
import com.glms.enums.scheme.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.time.OffsetDateTime;
import java.util.*;

@Repository
public class SchemeApprovalRepository {
    private final JdbcTemplate jdbc;
    public SchemeApprovalRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private ApprovalResponse map(ResultSet r, int n) throws SQLException {
        Timestamp maker = r.getTimestamp("MAKER_AT");
        Timestamp checker = r.getTimestamp("CHECKER_AT");
        return new ApprovalResponse(r.getLong("APPROVAL_PK"), r.getLong("SCHEME_ID"),
            ApprovalAction.valueOf(r.getString("ACTION_TYPE")),
            ApprovalStatus.valueOf(r.getString("REQUEST_STATUS")),
            r.getString("MAKER_ID"), maker == null ? null : maker.toInstant().atOffset(java.time.ZoneOffset.UTC),
            r.getString("CHECKER_ID"), checker == null ? null : checker.toInstant().atOffset(java.time.ZoneOffset.UTC),
            r.getString("CHECKER_REMARKS"), r.getString("REFERENCE_NO"), r.getString("REQUEST_REASON"));
    }

    public Long create(Long schemeId, ApprovalAction action, String payload, String reason, String maker) {
        Long id = jdbc.queryForObject("SELECT SEQ_SCHEME_APPROVAL.NEXTVAL FROM DUAL", Long.class);
        String ref = "SCH-" + UUID.randomUUID().toString().replace("-", "").substring(0,20).toUpperCase();
        jdbc.update("INSERT INTO SCHEME_MASTER_APPROVAL (APPROVAL_PK, SCHEME_ID, ACTION_TYPE, REQUEST_STATUS, REQUEST_PAYLOAD, REQUEST_REASON, MAKER_ID, MAKER_AT, REFERENCE_NO) VALUES (?,?,?,'PENDING',?,?,?,SYSTIMESTAMP,?)",
            id, schemeId, action.name(), payload, reason, maker, ref);
        return id;
    }

    public boolean hasPending(Long schemeId) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM SCHEME_MASTER_APPROVAL WHERE SCHEME_ID=? AND REQUEST_STATUS='PENDING'", Integer.class, schemeId);
        return count != null && count > 0;
    }
    public List<ApprovalResponse> pending() {
        return jdbc.query("SELECT * FROM SCHEME_MASTER_APPROVAL WHERE REQUEST_STATUS='PENDING' ORDER BY MAKER_AT", this::map);
    }
    public Optional<ApprovalResponse> findPending(Long id) {
        return jdbc.query("SELECT * FROM SCHEME_MASTER_APPROVAL WHERE APPROVAL_PK=? AND REQUEST_STATUS='PENDING'", this::map, id).stream().findFirst();
    }
    public String payload(Long id) {
        return jdbc.queryForObject("SELECT REQUEST_PAYLOAD FROM SCHEME_MASTER_APPROVAL WHERE APPROVAL_PK=?", String.class, id);
    }
    public void decide(Long id, ApprovalStatus status, String checker, String remarks) {
        jdbc.update("UPDATE SCHEME_MASTER_APPROVAL SET REQUEST_STATUS=?, CHECKER_ID=?, CHECKER_AT=SYSTIMESTAMP, CHECKER_REMARKS=? WHERE APPROVAL_PK=? AND REQUEST_STATUS='PENDING'",
            status.name(), checker, remarks, id);
    }
    public void audit(Long schemeId, String ref, String action, String actor, String oldValue, String newValue, String remarks) {
        Long id=jdbc.queryForObject("SELECT SEQ_SCHEME_AUDIT.NEXTVAL FROM DUAL", Long.class);
        jdbc.update("INSERT INTO SCHEME_MASTER_AUDIT (AUDIT_PK, SCHEME_ID, REFERENCE_NO, ACTION_TYPE, ACTOR_ID, ACTION_AT, OLD_VALUE, NEW_VALUE, REMARKS) VALUES (?,?,?,?,?,SYSTIMESTAMP,?,?,?)",
            id, schemeId, ref, action, actor, oldValue, newValue, remarks);
    }
    public List<Map<String,Object>> history(Long id) {
        return jdbc.queryForList("SELECT REFERENCE_NO, ACTION_TYPE, ACTOR_ID, ACTION_AT, OLD_VALUE, NEW_VALUE, REMARKS FROM SCHEME_MASTER_AUDIT WHERE SCHEME_ID=? ORDER BY ACTION_AT DESC", id);
    }
}
