package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseRallyEntryPersistence<E extends RallyEntryEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndRouteIdAndCarNumber(Long organizationId, Long routeId, Long carNumber);


    public E findFirstByOrganizationIdAndRouteIdAndPrimaryDeviceId(Long organizationId, Long routeId, String primaryDeviceId);


    public List<E> findByOrganizationIdAndRally_Id(Long organizationId, Long rallyId);
}
