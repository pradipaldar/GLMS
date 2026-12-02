package com.glms.repository.account;
import com.glms.dto.account.AccountRequest; import com.glms.dto.account.AccountResponse;
import org.springframework.beans.factory.annotation.Value; import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.jdbc.core.RowMapper; import org.springframework.stereotype.Repository;
import java.sql.Timestamp; import java.util.*;
@Repository public class AccountRepository {
 private final JdbcTemplate jdbc;
 @Value("${account.sequence}") private String seq; @Value("${account.insert}") private String insert; @Value("${account.updateStatus}") private String updateStatus; @Value("${account.findById}") private String findId; @Value("${account.search}") private String searchSql; @Value("${account.pending}") private String pendingSql; @Value("${account.existsNumber}") private String existsNumber; @Value("${account.defaultExists}") private String defaultExists; @Value("${account.auditInsert}") private String auditInsert;
 public AccountRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
 private RowMapper<AccountResponse> mapper=(r,n)->new AccountResponse(r.getLong("ACCOUNT_ID"),r.getString("ACCOUNT_NUMBER"),r.getString("ACCOUNT_NAME"),r.getString("ACCOUNT_TYPE"),r.getString("PURPOSE"),r.getString("IFSC"),r.getString("BRANCH_CODE"),r.getString("CURRENCY"),split(r.getString("CUSTOMER_IDS")),split(r.getString("SCHEME_CODES")),r.getInt("DEFAULT_FLAG")!=0,r.getDate("EFFECTIVE_FROM").toLocalDate(),r.getDate("EFFECTIVE_TO")==null?null:r.getDate("EFFECTIVE_TO").toLocalDate(),r.getString("STATUS"),r.getString("CBS_STATUS"),r.getString("MAKER_ID"),r.getString("CHECKER_ID"),r.getString("REMARKS"),r.getTimestamp("CREATED_AT").toInstant().atOffset(java.time.ZoneOffset.UTC),r.getTimestamp("UPDATED_AT")==null?null:r.getTimestamp("UPDATED_AT").toInstant().atOffset(java.time.ZoneOffset.UTC));
 private List<String> split(String s){return s==null||s.isBlank()?List.of():Arrays.asList(s.split(","));}
 public boolean existsAccount(String no){Integer count=jdbc.queryForObject(existsNumber,Integer.class,no);return count!=null&&count>0;}
 public boolean defaultExists(List<String> customers,List<String> schemes,String purpose){for(String c:customers)for(String s:schemes)if(jdbc.queryForObject(defaultExists,Integer.class,c,s,purpose)>0)return true;return false;}
 public AccountResponse create(AccountRequest r,String actor){Long id=jdbc.queryForObject(seq,Long.class);jdbc.update(insert,id,r.accountNumber(),r.accountName(),r.accountType(),r.purpose(),r.ifsc(),r.branchCode(),r.currency(),String.join(",",r.customerIds()),String.join(",",r.schemeCodes()),Boolean.TRUE.equals(r.defaultForPurpose())?1:0,r.effectiveFrom(),r.effectiveTo(),"PENDING_APPROVAL","CBS_VALIDATION_PENDING_INTEGRATION",actor,null,r.remarks());return find(id);}
 public AccountResponse find(long id){return jdbc.query(findId,mapper,id).stream().findFirst().orElseThrow(()->new IllegalArgumentException("Account not found: "+id));}
 public List<AccountResponse> search(String accountNumber,String customerId,String schemeCode,String status){return jdbc.query(searchSql,mapper,"%"+(accountNumber==null?"":accountNumber.trim())+"%","%"+(customerId==null?"":customerId.trim())+"%","%"+(schemeCode==null?"":schemeCode.trim())+"%",status==null?"%":status);}
 public List<AccountResponse> pending(){return jdbc.query(pendingSql,mapper);}
 public void approve(long id,String checker,String remarks){jdbc.update(updateStatus,"ACTIVE",checker,remarks,id);}
 public void reject(long id,String checker,String remarks){jdbc.update(updateStatus,"REJECTED",checker,remarks,id);}
 public void audit(long id,String action,String user,String remarks){jdbc.update(auditInsert,id,action,user,remarks);}
}
