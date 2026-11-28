package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResolutionDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointResultDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitorCheckpointResolution;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitorCheckpointResolutionDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected CompetitorCheckpointResolutionDecision decision = null;
  
  protected Long finalPoints = null;
  
  protected CompetitorCheckpointResolutionFinalResult finalResult = null;
  
  protected String reason = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime resolvedAt = null;
  
  protected Long resolvedByUserId = null;
  
  protected Long organizationId = null;
  


  protected BaseCompetitorCheckpointResolutionDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitorCheckpointResolutionDTO (Builder builder)
  {
    this.id = builder.id;
    this.decision = builder.decision;
    this.finalPoints = builder.finalPoints;
    this.finalResult = builder.finalResult;
    this.reason = builder.reason;
    this.resolvedAt = builder.resolvedAt;
    this.resolvedByUserId = builder.resolvedByUserId;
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


  public CompetitorCheckpointResolutionDecision getDecision ()
  {
    return this.decision;
  }
  
  public void setDecision (CompetitorCheckpointResolutionDecision decision)
  {
    this.decision = decision;
  }

  public Long getFinalPoints ()
  {
    return this.finalPoints;
  }
  
  public void setFinalPoints (Long finalPoints)
  {
    this.finalPoints = finalPoints;
  }
  

  public CompetitorCheckpointResolutionFinalResult getFinalResult ()
  {
    return this.finalResult;
  }
  
  public void setFinalResult (CompetitorCheckpointResolutionFinalResult finalResult)
  {
    this.finalResult = finalResult;
  }

  public String getReason ()
  {
    return this.reason;
  }
  
  public void setReason (String reason)
  {
    this.reason = reason;
  }
  

  public LocalDateTime getResolvedAt ()
  {
    return this.resolvedAt;
  }
  
  public void setResolvedAt (LocalDateTime resolvedAt)
  {
    this.resolvedAt = resolvedAt;
  }
  

  public Long getResolvedByUserId ()
  {
    return this.resolvedByUserId;
  }
  
  public void setResolvedByUserId (Long resolvedByUserId)
  {
    this.resolvedByUserId = resolvedByUserId;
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
			
		BaseCompetitorCheckpointResolutionDTO other = (BaseCompetitorCheckpointResolutionDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private CompetitorCheckpointResolutionDecision decision = null;
  
  private Long finalPoints = null;
  
  private CompetitorCheckpointResolutionFinalResult finalResult = null;
  
  private String reason = null;
  
  private LocalDateTime resolvedAt = null;
  
  private Long resolvedByUserId = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder decision(CompetitorCheckpointResolutionDecision decision) {
      this.decision = decision;
      return this;
    }

    public Builder finalPoints(Long finalPoints) {
      this.finalPoints = finalPoints;
      return this;
    }

    public Builder finalResult(CompetitorCheckpointResolutionFinalResult finalResult) {
      this.finalResult = finalResult;
      return this;
    }

    public Builder reason(String reason) {
      this.reason = reason;
      return this;
    }

    public Builder resolvedAt(LocalDateTime resolvedAt) {
      this.resolvedAt = resolvedAt;
      return this;
    }

    public Builder resolvedByUserId(Long resolvedByUserId) {
      this.resolvedByUserId = resolvedByUserId;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitorCheckpointResolutionDTO build();
  }
}
