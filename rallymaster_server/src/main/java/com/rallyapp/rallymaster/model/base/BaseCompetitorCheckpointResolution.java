package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResult;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitorCheckpointResolution<COMPETITORCHECKPOINTRESULT>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public CompetitorCheckpointResolutionDecision getDecision ();
  public void setDecision (CompetitorCheckpointResolutionDecision decision);
  

  public Long getFinalPoints ();
  public void setFinalPoints (Long finalPoints);
  

  public CompetitorCheckpointResolutionFinalResult getFinalResult ();
  public void setFinalResult (CompetitorCheckpointResolutionFinalResult finalResult);
  

  public String getReason ();
  public void setReason (String reason);
  

  public LocalDateTime getResolvedAt ();
  public void setResolvedAt (LocalDateTime resolvedAt);
  

  public Long getResolvedByUserId ();
  public void setResolvedByUserId (Long resolvedByUserId);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public COMPETITORCHECKPOINTRESULT getCheckpointResult ();
  public void setCheckpointResult (COMPETITORCHECKPOINTRESULT checkpointResult);


}
