package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.CompetitorCheckpointBackupEvidenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseCompetitorCheckpointBackupEvidencePersistence<E extends CompetitorCheckpointBackupEvidenceEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(Long organizationId, Long rallyEntryId, Long checkpointId);


    public E findFirstByOrganizationIdAndRallyEntryIdAndSubmissionId(Long organizationId, Long rallyEntryId, String submissionId);


    public List<E> findByOrganizationIdAndRoute_Id(Long organizationId, Long routeId);
}
