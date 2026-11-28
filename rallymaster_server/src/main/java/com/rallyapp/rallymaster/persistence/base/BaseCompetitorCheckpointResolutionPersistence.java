package com.rallyapp.rallymaster.persistence.base;




import com.rallyapp.rallymaster.entity.CompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseCompetitorCheckpointResolutionPersistence<E extends CompetitorCheckpointResolutionEntity, ID> extends JpaRepository<E, ID>
{
    public List<E> findByOrganizationId(Long organizationId);


    public E findFirstByOrganizationIdAndCheckpointResultId(Long organizationId, Long checkpointResultId);


}
