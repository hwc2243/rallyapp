package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitorTimeAllowance;
import com.rallyapp.rallymaster.model.base.Multitenant;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitorTimeAllowanceDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String submissionId = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime recordedAt = null;
  
  protected Long amountMillis = null;
  
  protected Long organizationId = null;
  




  protected BaseCompetitorTimeAllowanceDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitorTimeAllowanceDTO (Builder builder)
  {
    this.id = builder.id;
    this.submissionId = builder.submissionId;
    this.recordedAt = builder.recordedAt;
    this.amountMillis = builder.amountMillis;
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
  

  public LocalDateTime getRecordedAt ()
  {
    return this.recordedAt;
  }
  
  public void setRecordedAt (LocalDateTime recordedAt)
  {
    this.recordedAt = recordedAt;
  }
  

  public Long getAmountMillis ()
  {
    return this.amountMillis;
  }
  
  public void setAmountMillis (Long amountMillis)
  {
    this.amountMillis = amountMillis;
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
			
		BaseCompetitorTimeAllowanceDTO other = (BaseCompetitorTimeAllowanceDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String submissionId = null;
  
  private LocalDateTime recordedAt = null;
  
  private Long amountMillis = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder submissionId(String submissionId) {
      this.submissionId = submissionId;
      return this;
    }

    public Builder recordedAt(LocalDateTime recordedAt) {
      this.recordedAt = recordedAt;
      return this;
    }

    public Builder amountMillis(Long amountMillis) {
      this.amountMillis = amountMillis;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitorTimeAllowanceDTO build();
  }
}
