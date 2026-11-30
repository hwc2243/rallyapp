package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.RouteCheckpointDispositionEntity;
import com.rallyapp.rallymaster.model.RouteCheckpointDispositionDisposition;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseRouteCheckpointDispositionPersistence<E extends RouteCheckpointDispositionEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndRouteIdAndCheckpointId(Long organizationId, Long routeId, Long checkpointId);


}
