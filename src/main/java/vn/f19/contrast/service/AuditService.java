package vn.f19.contrast.service;

import org.springframework.stereotype.Service;
import vn.f19.contrast.entity.Audit;

import java.util.Date;

@Service
public interface AuditService {

    void setCreationAudit(Audit entity, String username);
    void setUpdateAudit(Audit entity, String username);
    void setCreationAudit(Audit entity);
    void setUpdateAudit(Audit entity);
} 