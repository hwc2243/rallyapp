package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CompetitionAlertDTO;
import com.rallyapp.rallymaster.dto.CompetitionAlertRecipientDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitionAlertRecipient;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitionAlertRecipientDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected CompetitionAlertRecipientStatus status = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime deliveredAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime acknowledgedAt = null;
  
  protected Long organizationId = null;
  



  protected BaseCompetitionAlertRecipientDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitionAlertRecipientDTO (Builder builder)
  {
    this.id = builder.id;
    this.status = builder.status;
    this.deliveredAt = builder.deliveredAt;
    this.acknowledgedAt = builder.acknowledgedAt;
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


  public CompetitionAlertRecipientStatus getStatus ()
  {
    return this.status;
  }
  
  public void setStatus (CompetitionAlertRecipientStatus status)
  {
    this.status = status;
  }

  public LocalDateTime getDeliveredAt ()
  {
    return this.deliveredAt;
  }
  
  public void setDeliveredAt (LocalDateTime deliveredAt)
  {
    this.deliveredAt = deliveredAt;
  }
  

  public LocalDateTime getAcknowledgedAt ()
  {
    return this.acknowledgedAt;
  }
  
  public void setAcknowledgedAt (LocalDateTime acknowledgedAt)
  {
    this.acknowledgedAt = acknowledgedAt;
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
			
		BaseCompetitionAlertRecipientDTO other = (BaseCompetitionAlertRecipientDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private CompetitionAlertRecipientStatus status = null;
  
  private LocalDateTime deliveredAt = null;
  
  private LocalDateTime acknowledgedAt = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder status(CompetitionAlertRecipientStatus status) {
      this.status = status;
      return this;
    }

    public Builder deliveredAt(LocalDateTime deliveredAt) {
      this.deliveredAt = deliveredAt;
      return this;
    }

    public Builder acknowledgedAt(LocalDateTime acknowledgedAt) {
      this.acknowledgedAt = acknowledgedAt;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitionAlertRecipientDTO build();
  }
}
