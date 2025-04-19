package vn.f19.contrast.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.f19.contrast.entity.Audit;
import vn.f19.contrast.service.AuditService;
import vn.f19.contrast.service.IAuthenticationFacade;

import java.util.Date;

@Service
public class AuditServiceImpl implements AuditService {

    @Autowired
    private IAuthenticationFacade authenticationFacade;

    @Override
    public void setCreationAudit(Audit entity, String username) {
        Date now = new Date();
        entity.setCreatedBy(username);
        entity.setCreatedDate(now);
    }

    @Override
    public void setUpdateAudit(Audit entity, String username) {
        entity.setUpdatedBy(username);
        entity.setUpdatedDate(new Date());
    }

    @Override
    public void setCreationAudit(Audit entity) {
        String username = getCurrentUsername();
        setCreationAudit(entity, username);
    }

    @Override
    public void setUpdateAudit(Audit entity) {
        String username = getCurrentUsername();
        setUpdateAudit(entity, username);
    }
    
    private String getCurrentUsername() {
        try {
            return authenticationFacade.getCurrentUser().getUsername();
        } catch (Exception e) {
            return "system";
        }
    }
} 