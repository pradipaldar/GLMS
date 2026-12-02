
package com.glms.repository.scheme;

import java.io.StringReader;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.io.StringReader;
import java.sql.CallableStatement;
import java.sql.Types;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.glms.dto.scheme.SchemeMasterRequest;
import com.glms.dto.scheme.SchemeMasterResponse;
import com.glms.dto.scheme.SchemeSearchRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.ConnectionCallback;

@Repository
public class SchemeMasterRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	// SQL queries loaded from scheme-master-queries.properties
	@Value("${scheme.sql.insert}")
	private String insertSql;

	@Value("${scheme.sql.search}")
	private String searchSql;

	@Value("${scheme.sql.getById}")
	private String getByIdSql;

	@Value("${scheme.sql.count}")
	private String countSql;

	@Value("${scheme.sql.update}")
	private String updateSql;

	public SchemeMasterRepository(NamedParameterJdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// ==========================================
	// COMMON ROW MAPPER
	// ==========================================

	private final RowMapper<SchemeMasterResponse> rowMapper = (rs, rowNum) -> mapScheme(rs);

	private SchemeMasterResponse mapScheme(ResultSet rs) throws SQLException {

		SchemeMasterResponse response = new SchemeMasterResponse();

		response.setId(rs.getLong("ID"));
		response.setSchemeMode(rs.getString("SCHEME_MODE"));
		response.setPfmsModelType(rs.getString("PFMS_MODEL_TYPE"));
		response.setSchemeType(rs.getString("SCHEME_TYPE"));
		response.setSchemeName(rs.getString("SCHEME_NAME"));
		response.setSchemeCode(rs.getString("SCHEME_CODE"));
		response.setStatus(rs.getString("STATUS"));

		response.setStateContribution(rs.getBigDecimal("STATE_CONTRIBUTION"));

		response.setCentralContribution(rs.getBigDecimal("CENTRAL_CONTRIBUTION"));

		response.setTotal(rs.getBigDecimal("TOTAL"));

		response.setDocumentUpload(rs.getString("DOCUMENT_UPLOAD"));

		response.setRemarks1(rs.getString("REMARKS1"));

		return response;
	}

	// ==========================================
	// COMMON METHODS
	// ==========================================

	private String clean(String value) {

		if (value == null || value.trim().isEmpty()) {
			return null;
		}

		return value.trim();
	}

	private MapSqlParameterSource createParameters(SchemeSearchRequest request) {

		MapSqlParameterSource params = new MapSqlParameterSource();

		// Explicit SQL types are important for nullable Oracle parameters.
		params.addValue("schemeCode", clean(request.getSchemeCode()), Types.VARCHAR);

		params.addValue("schemeName", clean(request.getSchemeName()), Types.VARCHAR);

		params.addValue("schemeMode", clean(request.getSchemeMode()), Types.VARCHAR);

		params.addValue("pfmsModelType", clean(request.getPfmsModelType()), Types.VARCHAR);

		params.addValue("schemeType", clean(request.getSchemeType()), Types.VARCHAR);

		params.addValue("status", clean(request.getStatus()), Types.VARCHAR);

		return params;
	}

	// ==========================================
	// 1. SEARCH SCHEMES
	// Stored procedure: SP_SEARCH_SCHEME_MASTER
	// ==========================================

	public List<SchemeMasterResponse> searchSchemes(SchemeSearchRequest request, int page, int size) {

		return jdbcTemplate.getJdbcTemplate().execute((ConnectionCallback<List<SchemeMasterResponse>>) connection -> {

			try (CallableStatement cs = connection.prepareCall(searchSql)) {

				cs.setString(1, clean(request.getSchemeCode()));
				cs.setString(2, clean(request.getSchemeName()));
				cs.setString(3, clean(request.getSchemeMode()));
				cs.setString(4, clean(request.getPfmsModelType()));
				cs.setString(5, clean(request.getSchemeType()));
				cs.setString(6, clean(request.getStatus()));

				cs.setInt(7, page);
				cs.setInt(8, size);

				cs.registerOutParameter(9, Types.NUMERIC);
				cs.registerOutParameter(10, Types.REF_CURSOR);

				cs.execute();

				List<SchemeMasterResponse> records = new ArrayList<>();

				try (ResultSet rs = (ResultSet) cs.getObject(10)) {

					while (rs != null && rs.next()) {
						records.add(mapScheme(rs));
					}
				}

				return records;
			}
		});
	}

	// ==========================================
	// 2. COUNT SCHEMES
	// Direct Oracle SQL
	// ==========================================

	public long countSchemes(SchemeSearchRequest request) {

		Long count = jdbcTemplate.queryForObject(countSql, createParameters(request), Long.class);

		return count == null ? 0L : count;
	}

	// ==========================================
	// 3. INSERT SCHEME
	// Stored procedure: SP_INSERT_SCHEME_MASTER
	// ==========================================

	public Long insertScheme(SchemeMasterRequest request) {

		return jdbcTemplate.getJdbcTemplate().execute((ConnectionCallback<Long>) connection -> {

			try (CallableStatement cs = connection.prepareCall(insertSql)) {

				cs.setString(1, request.getSchemeMode());
				cs.setString(2, request.getPfmsModelType());
				cs.setString(3, request.getSchemeType());
				cs.setString(4, request.getSchemeName());
				cs.setString(5, request.getSchemeCode());
				cs.setString(6, request.getStatus());

				cs.setBigDecimal(7, request.getStateContribution());

				cs.setBigDecimal(8, request.getCentralContribution());

				cs.setString(9, request.getDocumentUpload());

				// CLOB input
				if (request.getRemarks1() == null) {
					cs.setNull(10, Types.CLOB);
				} else {
					String remarks = request.getRemarks1();

					cs.setCharacterStream(10, new StringReader(remarks), remarks.length());
				}

				// OUT: generated scheme ID
				cs.registerOutParameter(11, Types.NUMERIC);

				cs.execute();

				BigDecimal generatedId = cs.getBigDecimal(11);

				if (generatedId == null) {
					throw new SQLException("Oracle procedure did not return generated ID.");
				}

				return generatedId.longValue();
			}
		});
	}

	// ==========================================
	// 4. GET SCHEME BY ID
	// Stored procedure: SP_GET_SCHEME_MASTER_BY_ID
	// ==========================================

	public Optional<SchemeMasterResponse> getSchemeById(Long id) {

		List<SchemeMasterResponse> records = jdbcTemplate.getJdbcTemplate()
				.execute((ConnectionCallback<List<SchemeMasterResponse>>) connection -> {

					try (CallableStatement cs = connection.prepareCall(getByIdSql)) {

						cs.setLong(1, id);

						cs.registerOutParameter(2, Types.REF_CURSOR);

						cs.execute();

						List<SchemeMasterResponse> result = new ArrayList<>();

						try (ResultSet rs = (ResultSet) cs.getObject(2)) {

							while (rs != null && rs.next()) {
								result.add(mapScheme(rs));
							}
						}

						return result;
					}
				});

		if (records == null || records.isEmpty()) {
			return Optional.empty();
		}

		return Optional.of(records.get(0));
	}

	// ==========================================
	// 5. UPDATE SCHEME
	// Direct Oracle SQL
	// No UPDATE stored procedure required
	// ==========================================

	public int updateScheme(Long id, SchemeMasterRequest request) {

		return jdbcTemplate.getJdbcTemplate().execute((ConnectionCallback<Integer>) connection -> {

			try (CallableStatement cs = connection.prepareCall(updateSql)) {

				cs.setLong(1, id);
				cs.setString(2, clean(request.getSchemeMode()));
				cs.setString(3, clean(request.getPfmsModelType()));
				cs.setString(4, clean(request.getSchemeType()));
				cs.setString(5, clean(request.getSchemeName()));
				cs.setString(6, clean(request.getSchemeCode()));
				cs.setString(7, clean(request.getStatus()));
				cs.setBigDecimal(8, request.getStateContribution());
				cs.setBigDecimal(9, request.getCentralContribution());
				cs.setString(10, clean(request.getDocumentUpload()));

				String remarks = request.getRemarks1();

				if (remarks == null) {
					cs.setNull(11, Types.CLOB);
				} else {
					cs.setCharacterStream(11, new StringReader(remarks), remarks.length());
				}

				cs.registerOutParameter(12, Types.NUMERIC);

				cs.execute();

				return cs.getInt(12);
			}
		});
	}
}
