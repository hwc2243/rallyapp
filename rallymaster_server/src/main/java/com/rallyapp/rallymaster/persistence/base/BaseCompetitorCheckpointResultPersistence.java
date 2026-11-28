package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseCompetitorCheckpointResultPersistence<E extends CompetitorCheckpointResultEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndRallyEntryIdAndSubmissionId(Long organizationId, Long rallyEntryId, String submissionId);


    public E findFirstByOrganizationIdAndRallyEntryIdAndCheckpointId(Long organizationId, Long rallyEntryId, Long checkpointId);


    public List<E> findByOrganizationIdAndRoute_Id(Long organizationId, Long routeId);
    public List<E> findByOrganizationIdAndTelemetry_Id(Long organizationId, Long telemetryId);
}
