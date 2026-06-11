package com.example.employeemanagement.repository.mongo;

import com.example.employeemanagement.model.EmployeeAudit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EmployeeAuditRepositoryImpl implements EmployeeAuditRepository {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeAuditRepositoryImpl.class);

    private final MongoTemplate mongoTemplate;

    public EmployeeAuditRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public EmployeeAudit saveAudit(EmployeeAudit audit) {
        EmployeeAudit saved = mongoTemplate.save(audit);
        logger.info("Mongo audit created for employeeId={} operation={}", audit.getEmployeeId(), audit.getOperationType());
        return saved;
    }

    @Override
    public List<EmployeeAudit> findAuditHistory(Long employeeId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("employeeId").is(employeeId));
        query.with(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "operationDate"));
        return mongoTemplate.find(query, EmployeeAudit.class);
    }
}
