package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseCompetitionAlertRecipientPersistence<E extends CompetitionAlertRecipientEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndAlertIdAndRallyEntryId(Long organizationId, Long alertId, Long rallyEntryId);


}
