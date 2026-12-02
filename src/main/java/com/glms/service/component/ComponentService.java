package com.glms.service.component;
import com.glms.dto.component.*;
import com.glms.exception.component.*;
import com.glms.repository.component.ComponentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class ComponentService {
 private final ComponentRepository repo;
 public ComponentService(ComponentRepository repo){this.repo=repo;}
 @Transactional public ComponentResponse createDraft(ComponentRequest r,String actor){if(repo.codeExists(r.componentCode().trim()))throw new BusinessException("Component Code already exists.");return repo.createDraft(r,actor);}
 @Transactional public ComponentResponse updateDraft(Long id,ComponentRequest r,String actor){if(repo.findById(id).isEmpty())throw new NotFoundException("Component not found: "+id);return repo.updateDraft(id,r,actor);}
 @Transactional public void submit(Long id,String actor){if(repo.findById(id).isEmpty())throw new NotFoundException("Component not found: "+id);repo.submit(id,actor);}
 @Transactional(readOnly=true) public ComponentResponse get(Long id){return repo.findById(id).orElseThrow(()->new NotFoundException("Component not found: "+id));}
 @Transactional(readOnly=true) public List<ComponentResponse> search(String id,String name,String mapped,String status){return repo.search(id,name,mapped,status);}
}
