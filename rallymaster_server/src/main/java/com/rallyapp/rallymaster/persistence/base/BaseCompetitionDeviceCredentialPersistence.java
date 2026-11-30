package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.CompetitionDeviceCredentialEntity;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseCompetitionDeviceCredentialPersistence<E extends CompetitionDeviceCredentialEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndCredentialId(Long organizationId, String credentialId);


    public List<E> findByOrganizationIdAndRallyEntry_Id(Long organizationId, Long rallyEntryId);
    public List<E> findByOrganizationIdAndRoute_Id(Long organizationId, Long routeId);
}
