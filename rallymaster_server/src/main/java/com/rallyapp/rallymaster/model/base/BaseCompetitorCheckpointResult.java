package com.rallyapp.rallymaster.model.base;

import com.rallyapp.rallymaster.model.Checkpoint;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolution;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import com.rallyapp.rallymaster.model.CompetitorTelemetry;
import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface BaseCompetitorCheckpointResult<RALLYENTRY, ROUTE, CHECKPOINT, COMPETITORTELEMETRY, COMPETITORCHECKPOINTRESOLUTION>
 extends Multitenant, Serializable
{ 
  public Long getId ();
  public void setId (Long id);


  public String getSubmissionId ();
  public void setSubmissionId (String submissionId);
  

  public LocalDateTime getSubmittedAt ();
  public void setSubmittedAt (LocalDateTime submittedAt);
  

  public LocalDateTime getProcessedAt ();
  public void setProcessedAt (LocalDateTime processedAt);
  

  public String getClientCalculationVersion ();
  public void setClientCalculationVersion (String clientCalculationVersion);
  

  public Long getTimingPlanVersion ();
  public void setTimingPlanVersion (Long timingPlanVersion);
  

  public Long getClientActualArrivalEpochMillis ();
  public void setClientActualArrivalEpochMillis (Long clientActualArrivalEpochMillis);
  

  public Long getClientExpectedArrivalEpochMillis ();
  public void setClientExpectedArrivalEpochMillis (Long clientExpectedArrivalEpochMillis);
  

  public Long getClientAppliedTaMillis ();
  public void setClientAppliedTaMillis (Long clientAppliedTaMillis);
  

  public Long getClientVarianceMillis ();
  public void setClientVarianceMillis (Long clientVarianceMillis);
  

  public Long getClientPoints ();
  public void setClientPoints (Long clientPoints);
  

  public CompetitorCheckpointResultClientResult getClientResult ();
  public void setClientResult (CompetitorCheckpointResultClientResult clientResult);
  

  public Long getServerActualArrivalEpochMillis ();
  public void setServerActualArrivalEpochMillis (Long serverActualArrivalEpochMillis);
  

  public Long getServerExpectedArrivalEpochMillis ();
  public void setServerExpectedArrivalEpochMillis (Long serverExpectedArrivalEpochMillis);
  

  public Long getServerAppliedTaMillis ();
  public void setServerAppliedTaMillis (Long serverAppliedTaMillis);
  

  public Long getServerVarianceMillis ();
  public void setServerVarianceMillis (Long serverVarianceMillis);
  

  public Long getServerPoints ();
  public void setServerPoints (Long serverPoints);
  

  public CompetitorCheckpointResultServerResult getServerResult ();
  public void setServerResult (CompetitorCheckpointResultServerResult serverResult);
  

  public CompetitorCheckpointResultStatus getStatus ();
  public void setStatus (CompetitorCheckpointResultStatus status);
  

  public Long getOrganizationId ();
  public void setOrganizationId (Long organizationId);
  

  public RALLYENTRY getRallyEntry ();
  public void setRallyEntry (RALLYENTRY rallyEntry);
  

  public ROUTE getRoute ();
  public void setRoute (ROUTE route);
  

  public CHECKPOINT getCheckpoint ();
  public void setCheckpoint (CHECKPOINT checkpoint);
  

  public COMPETITORTELEMETRY getTelemetry ();
  public void setTelemetry (COMPETITORTELEMETRY telemetry);
  

  public COMPETITORCHECKPOINTRESOLUTION getResolution ();
  public void setResolution (COMPETITORCHECKPOINTRESOLUTION resolution);


}
