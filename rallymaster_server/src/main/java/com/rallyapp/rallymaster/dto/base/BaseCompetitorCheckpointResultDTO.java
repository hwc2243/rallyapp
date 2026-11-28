package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResolutionDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.dto.CompetitorTelemetryDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitorCheckpointResult;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitorCheckpointResultDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String submissionId = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime submittedAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime processedAt = null;
  
  protected String clientCalculationVersion = null;
  
  protected Long timingPlanVersion = null;
  
  protected Long clientActualArrivalEpochMillis = null;
  
  protected Long clientExpectedArrivalEpochMillis = null;
  
  protected Long clientAppliedTaMillis = null;
  
  protected Long clientVarianceMillis = null;
  
  protected Long clientPoints = null;
  
  protected CompetitorCheckpointResultClientResult clientResult = null;
  
  protected Long serverActualArrivalEpochMillis = null;
  
  protected Long serverExpectedArrivalEpochMillis = null;
  
  protected Long serverAppliedTaMillis = null;
  
  protected Long serverVarianceMillis = null;
  
  protected Long serverPoints = null;
  
  protected CompetitorCheckpointResultServerResult serverResult = null;
  
  protected CompetitorCheckpointResultStatus status = null;
  
  protected Long organizationId = null;
  






  protected BaseCompetitorCheckpointResultDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitorCheckpointResultDTO (Builder builder)
  {
    this.id = builder.id;
    this.submissionId = builder.submissionId;
    this.submittedAt = builder.submittedAt;
    this.processedAt = builder.processedAt;
    this.clientCalculationVersion = builder.clientCalculationVersion;
    this.timingPlanVersion = builder.timingPlanVersion;
    this.clientActualArrivalEpochMillis = builder.clientActualArrivalEpochMillis;
    this.clientExpectedArrivalEpochMillis = builder.clientExpectedArrivalEpochMillis;
    this.clientAppliedTaMillis = builder.clientAppliedTaMillis;
    this.clientVarianceMillis = builder.clientVarianceMillis;
    this.clientPoints = builder.clientPoints;
    this.clientResult = builder.clientResult;
    this.serverActualArrivalEpochMillis = builder.serverActualArrivalEpochMillis;
    this.serverExpectedArrivalEpochMillis = builder.serverExpectedArrivalEpochMillis;
    this.serverAppliedTaMillis = builder.serverAppliedTaMillis;
    this.serverVarianceMillis = builder.serverVarianceMillis;
    this.serverPoints = builder.serverPoints;
    this.serverResult = builder.serverResult;
    this.status = builder.status;
    this.organizationId = builder.organizationId;
  }

  public Long getId ()
  {
    return this.id;
  }
  
  public void setId (Long id)
  {
    this.id = id;
  }


  public String getSubmissionId ()
  {
    return this.submissionId;
  }
  
  public void setSubmissionId (String submissionId)
  {
    this.submissionId = submissionId;
  }
  

  public LocalDateTime getSubmittedAt ()
  {
    return this.submittedAt;
  }
  
  public void setSubmittedAt (LocalDateTime submittedAt)
  {
    this.submittedAt = submittedAt;
  }
  

  public LocalDateTime getProcessedAt ()
  {
    return this.processedAt;
  }
  
  public void setProcessedAt (LocalDateTime processedAt)
  {
    this.processedAt = processedAt;
  }
  

  public String getClientCalculationVersion ()
  {
    return this.clientCalculationVersion;
  }
  
  public void setClientCalculationVersion (String clientCalculationVersion)
  {
    this.clientCalculationVersion = clientCalculationVersion;
  }
  

  public Long getTimingPlanVersion ()
  {
    return this.timingPlanVersion;
  }
  
  public void setTimingPlanVersion (Long timingPlanVersion)
  {
    this.timingPlanVersion = timingPlanVersion;
  }
  

  public Long getClientActualArrivalEpochMillis ()
  {
    return this.clientActualArrivalEpochMillis;
  }
  
  public void setClientActualArrivalEpochMillis (Long clientActualArrivalEpochMillis)
  {
    this.clientActualArrivalEpochMillis = clientActualArrivalEpochMillis;
  }
  

  public Long getClientExpectedArrivalEpochMillis ()
  {
    return this.clientExpectedArrivalEpochMillis;
  }
  
  public void setClientExpectedArrivalEpochMillis (Long clientExpectedArrivalEpochMillis)
  {
    this.clientExpectedArrivalEpochMillis = clientExpectedArrivalEpochMillis;
  }
  

  public Long getClientAppliedTaMillis ()
  {
    return this.clientAppliedTaMillis;
  }
  
  public void setClientAppliedTaMillis (Long clientAppliedTaMillis)
  {
    this.clientAppliedTaMillis = clientAppliedTaMillis;
  }
  

  public Long getClientVarianceMillis ()
  {
    return this.clientVarianceMillis;
  }
  
  public void setClientVarianceMillis (Long clientVarianceMillis)
  {
    this.clientVarianceMillis = clientVarianceMillis;
  }
  

  public Long getClientPoints ()
  {
    return this.clientPoints;
  }
  
  public void setClientPoints (Long clientPoints)
  {
    this.clientPoints = clientPoints;
  }
  

  public CompetitorCheckpointResultClientResult getClientResult ()
  {
    return this.clientResult;
  }
  
  public void setClientResult (CompetitorCheckpointResultClientResult clientResult)
  {
    this.clientResult = clientResult;
  }

  public Long getServerActualArrivalEpochMillis ()
  {
    return this.serverActualArrivalEpochMillis;
  }
  
  public void setServerActualArrivalEpochMillis (Long serverActualArrivalEpochMillis)
  {
    this.serverActualArrivalEpochMillis = serverActualArrivalEpochMillis;
  }
  

  public Long getServerExpectedArrivalEpochMillis ()
  {
    return this.serverExpectedArrivalEpochMillis;
  }
  
  public void setServerExpectedArrivalEpochMillis (Long serverExpectedArrivalEpochMillis)
  {
    this.serverExpectedArrivalEpochMillis = serverExpectedArrivalEpochMillis;
  }
  

  public Long getServerAppliedTaMillis ()
  {
    return this.serverAppliedTaMillis;
  }
  
  public void setServerAppliedTaMillis (Long serverAppliedTaMillis)
  {
    this.serverAppliedTaMillis = serverAppliedTaMillis;
  }
  

  public Long getServerVarianceMillis ()
  {
    return this.serverVarianceMillis;
  }
  
  public void setServerVarianceMillis (Long serverVarianceMillis)
  {
    this.serverVarianceMillis = serverVarianceMillis;
  }
  

  public Long getServerPoints ()
  {
    return this.serverPoints;
  }
  
  public void setServerPoints (Long serverPoints)
  {
    this.serverPoints = serverPoints;
  }
  

  public CompetitorCheckpointResultServerResult getServerResult ()
  {
    return this.serverResult;
  }
  
  public void setServerResult (CompetitorCheckpointResultServerResult serverResult)
  {
    this.serverResult = serverResult;
  }

  public CompetitorCheckpointResultStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (CompetitorCheckpointResultStatus status)
  {
    this.status = status;
  }

  public Long getOrganizationId ()
  {
    return this.organizationId;
  }
  
  public void setOrganizationId (Long organizationId)
  {
    this.organizationId = organizationId;
  }
  







    @Override
	public int hashCode() {
		return Objects.hash(id);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
			
		BaseCompetitorCheckpointResultDTO other = (BaseCompetitorCheckpointResultDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String submissionId = null;
  
  private LocalDateTime submittedAt = null;
  
  private LocalDateTime processedAt = null;
  
  private String clientCalculationVersion = null;
  
  private Long timingPlanVersion = null;
  
  private Long clientActualArrivalEpochMillis = null;
  
  private Long clientExpectedArrivalEpochMillis = null;
  
  private Long clientAppliedTaMillis = null;
  
  private Long clientVarianceMillis = null;
  
  private Long clientPoints = null;
  
  private CompetitorCheckpointResultClientResult clientResult = null;
  
  private Long serverActualArrivalEpochMillis = null;
  
  private Long serverExpectedArrivalEpochMillis = null;
  
  private Long serverAppliedTaMillis = null;
  
  private Long serverVarianceMillis = null;
  
  private Long serverPoints = null;
  
  private CompetitorCheckpointResultServerResult serverResult = null;
  
  private CompetitorCheckpointResultStatus status = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder submissionId(String submissionId) {
      this.submissionId = submissionId;
      return this;
    }

    public Builder submittedAt(LocalDateTime submittedAt) {
      this.submittedAt = submittedAt;
      return this;
    }

    public Builder processedAt(LocalDateTime processedAt) {
      this.processedAt = processedAt;
      return this;
    }

    public Builder clientCalculationVersion(String clientCalculationVersion) {
      this.clientCalculationVersion = clientCalculationVersion;
      return this;
    }

    public Builder timingPlanVersion(Long timingPlanVersion) {
      this.timingPlanVersion = timingPlanVersion;
      return this;
    }

    public Builder clientActualArrivalEpochMillis(Long clientActualArrivalEpochMillis) {
      this.clientActualArrivalEpochMillis = clientActualArrivalEpochMillis;
      return this;
    }

    public Builder clientExpectedArrivalEpochMillis(Long clientExpectedArrivalEpochMillis) {
      this.clientExpectedArrivalEpochMillis = clientExpectedArrivalEpochMillis;
      return this;
    }

    public Builder clientAppliedTaMillis(Long clientAppliedTaMillis) {
      this.clientAppliedTaMillis = clientAppliedTaMillis;
      return this;
    }

    public Builder clientVarianceMillis(Long clientVarianceMillis) {
      this.clientVarianceMillis = clientVarianceMillis;
      return this;
    }

    public Builder clientPoints(Long clientPoints) {
      this.clientPoints = clientPoints;
      return this;
    }

    public Builder clientResult(CompetitorCheckpointResultClientResult clientResult) {
      this.clientResult = clientResult;
      return this;
    }

    public Builder serverActualArrivalEpochMillis(Long serverActualArrivalEpochMillis) {
      this.serverActualArrivalEpochMillis = serverActualArrivalEpochMillis;
      return this;
    }

    public Builder serverExpectedArrivalEpochMillis(Long serverExpectedArrivalEpochMillis) {
      this.serverExpectedArrivalEpochMillis = serverExpectedArrivalEpochMillis;
      return this;
    }

    public Builder serverAppliedTaMillis(Long serverAppliedTaMillis) {
      this.serverAppliedTaMillis = serverAppliedTaMillis;
      return this;
    }

    public Builder serverVarianceMillis(Long serverVarianceMillis) {
      this.serverVarianceMillis = serverVarianceMillis;
      return this;
    }

    public Builder serverPoints(Long serverPoints) {
      this.serverPoints = serverPoints;
      return this;
    }

    public Builder serverResult(CompetitorCheckpointResultServerResult serverResult) {
      this.serverResult = serverResult;
      return this;
    }

    public Builder status(CompetitorCheckpointResultStatus status) {
      this.status = status;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitorCheckpointResultDTO build();
  }
}
