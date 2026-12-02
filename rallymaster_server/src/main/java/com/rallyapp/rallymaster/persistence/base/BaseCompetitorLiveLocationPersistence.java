package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.CompetitorLiveLocationEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseCompetitorLiveLocationPersistence<E extends CompetitorLiveLocationEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndRallyEntryIdAndRouteId(Long organizationId, Long rallyEntryId, Long routeId);


}
