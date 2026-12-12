package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.CompetitionAlertEntity;
import com.rallyapp.rallymaster.model.CompetitionAlertAlertType;
import com.rallyapp.rallymaster.model.CompetitionAlertStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseCompetitionAlertPersistence<E extends CompetitionAlertEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public List<E> findByOrganizationIdAndRoute_Id(Long organizationId, Long routeId);
}
