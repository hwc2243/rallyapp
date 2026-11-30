package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.CompetitorCheckpointBackupEvidenceDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitorCheckpointBackupEvidence;
import com.rallyapp.rallymaster.model.base.Multitenant;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitorCheckpointBackupEvidenceDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String submissionId = null;
  
  protected Long actualArrivalEpochMillis = null;
  
  protected Long primaryAppliedTaMillis = null;
  
  protected Long clientPoints = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime uploadedAt = null;
  
  protected Long organizationId = null;
  




  protected BaseCompetitorCheckpointBackupEvidenceDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitorCheckpointBackupEvidenceDTO (Builder builder)
  {
    this.id = builder.id;
    this.submissionId = builder.submissionId;
    this.actualArrivalEpochMillis = builder.actualArrivalEpochMillis;
    this.primaryAppliedTaMillis = builder.primaryAppliedTaMillis;
    this.clientPoints = builder.clientPoints;
    this.uploadedAt = builder.uploadedAt;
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
  

  public Long getActualArrivalEpochMillis ()
  {
    return this.actualArrivalEpochMillis;
  }
  
  public void setActualArrivalEpochMillis (Long actualArrivalEpochMillis)
  {
    this.actualArrivalEpochMillis = actualArrivalEpochMillis;
  }
  

  public Long getPrimaryAppliedTaMillis ()
  {
    return this.primaryAppliedTaMillis;
  }
  
  public void setPrimaryAppliedTaMillis (Long primaryAppliedTaMillis)
  {
    this.primaryAppliedTaMillis = primaryAppliedTaMillis;
  }
  

  public Long getClientPoints ()
  {
    return this.clientPoints;
  }
  
  public void setClientPoints (Long clientPoints)
  {
    this.clientPoints = clientPoints;
  }
  

  public LocalDateTime getUploadedAt ()
  {
    return this.uploadedAt;
  }
  
  public void setUploadedAt (LocalDateTime uploadedAt)
  {
    this.uploadedAt = uploadedAt;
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
			
		BaseCompetitorCheckpointBackupEvidenceDTO other = (BaseCompetitorCheckpointBackupEvidenceDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String submissionId = null;
  
  private Long actualArrivalEpochMillis = null;
  
  private Long primaryAppliedTaMillis = null;
  
  private Long clientPoints = null;
  
  private LocalDateTime uploadedAt = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder submissionId(String submissionId) {
      this.submissionId = submissionId;
      return this;
    }

    public Builder actualArrivalEpochMillis(Long actualArrivalEpochMillis) {
      this.actualArrivalEpochMillis = actualArrivalEpochMillis;
      return this;
    }

    public Builder primaryAppliedTaMillis(Long primaryAppliedTaMillis) {
      this.primaryAppliedTaMillis = primaryAppliedTaMillis;
      return this;
    }

    public Builder clientPoints(Long clientPoints) {
      this.clientPoints = clientPoints;
      return this;
    }

    public Builder uploadedAt(LocalDateTime uploadedAt) {
      this.uploadedAt = uploadedAt;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitorCheckpointBackupEvidenceDTO build();
  }
}
