package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CheckpointDTO;
import com.rallyapp.rallymaster.dto.CompetitorTimeAllowanceSnapshotDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitorTimeAllowanceSnapshot;
import com.rallyapp.rallymaster.model.base.Multitenant;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitorTimeAllowanceSnapshotDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected Long amountMillis = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime recordedAt = null;
  
  protected Long organizationId = null;
  




  protected BaseCompetitorTimeAllowanceSnapshotDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitorTimeAllowanceSnapshotDTO (Builder builder)
  {
    this.id = builder.id;
    this.amountMillis = builder.amountMillis;
    this.recordedAt = builder.recordedAt;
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


  public Long getAmountMillis ()
  {
    return this.amountMillis;
  }
  
  public void setAmountMillis (Long amountMillis)
  {
    this.amountMillis = amountMillis;
  }
  

  public LocalDateTime getRecordedAt ()
  {
    return this.recordedAt;
  }
  
  public void setRecordedAt (LocalDateTime recordedAt)
  {
    this.recordedAt = recordedAt;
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
			
		BaseCompetitorTimeAllowanceSnapshotDTO other = (BaseCompetitorTimeAllowanceSnapshotDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private Long amountMillis = null;
  
  private LocalDateTime recordedAt = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder amountMillis(Long amountMillis) {
      this.amountMillis = amountMillis;
      return this;
    }

    public Builder recordedAt(LocalDateTime recordedAt) {
      this.recordedAt = recordedAt;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitorTimeAllowanceSnapshotDTO build();
  }
}
