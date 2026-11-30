package com.rallyapp.rallymaster.dto.base;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rallyapp.rallymaster.dto.CompetitionDeviceCredentialDTO;
import com.rallyapp.rallymaster.dto.RallyEntryDTO;
import com.rallyapp.rallymaster.dto.RouteDTO;
import com.rallyapp.rallymaster.model.base.BaseCompetitionDeviceCredential;
import com.rallyapp.rallymaster.model.base.Multitenant;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCompetitionDeviceCredentialDTO
implements Multitenant,  Serializable
{
  protected Long id = null;

  protected String credentialId = null;
  
  protected String secretHash = null;
  
  protected CompetitionDeviceCredentialDeviceRole deviceRole = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime issuedAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime lastUsedAt = null;
  
@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
  protected LocalDateTime revokedAt = null;
  
  protected Long organizationId = null;
  



  protected BaseCompetitionDeviceCredentialDTO () {
  }
  
  // Private constructor to force the use of the Builder
  protected BaseCompetitionDeviceCredentialDTO (Builder builder)
  {
    this.id = builder.id;
    this.credentialId = builder.credentialId;
    this.secretHash = builder.secretHash;
    this.deviceRole = builder.deviceRole;
    this.issuedAt = builder.issuedAt;
    this.lastUsedAt = builder.lastUsedAt;
    this.revokedAt = builder.revokedAt;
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


  public String getCredentialId ()
  {
    return this.credentialId;
  }
  
  public void setCredentialId (String credentialId)
  {
    this.credentialId = credentialId;
  }
  

  public String getSecretHash ()
  {
    return this.secretHash;
  }
  
  public void setSecretHash (String secretHash)
  {
    this.secretHash = secretHash;
  }
  

  public CompetitionDeviceCredentialDeviceRole getDeviceRole ()
  {
    return this.deviceRole;
  }
  
  public void setDeviceRole (CompetitionDeviceCredentialDeviceRole deviceRole)
  {
    this.deviceRole = deviceRole;
  }

  public LocalDateTime getIssuedAt ()
  {
    return this.issuedAt;
  }
  
  public void setIssuedAt (LocalDateTime issuedAt)
  {
    this.issuedAt = issuedAt;
  }
  

  public LocalDateTime getLastUsedAt ()
  {
    return this.lastUsedAt;
  }
  
  public void setLastUsedAt (LocalDateTime lastUsedAt)
  {
    this.lastUsedAt = lastUsedAt;
  }
  

  public LocalDateTime getRevokedAt ()
  {
    return this.revokedAt;
  }
  
  public void setRevokedAt (LocalDateTime revokedAt)
  {
    this.revokedAt = revokedAt;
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
			
		BaseCompetitionDeviceCredentialDTO other = (BaseCompetitionDeviceCredentialDTO) obj;
		return id == other.id;
	}

  public abstract static class Builder {

  private Long id = null;

  private String credentialId = null;
  
  private String secretHash = null;
  
  private CompetitionDeviceCredentialDeviceRole deviceRole = null;
  
  private LocalDateTime issuedAt = null;
  
  private LocalDateTime lastUsedAt = null;
  
  private LocalDateTime revokedAt = null;
  
  private Long organizationId = null;
  


    public Builder id(Long id) {
      this.id = id;
      return this;
    }
    
    public Builder credentialId(String credentialId) {
      this.credentialId = credentialId;
      return this;
    }

    public Builder secretHash(String secretHash) {
      this.secretHash = secretHash;
      return this;
    }

    public Builder deviceRole(CompetitionDeviceCredentialDeviceRole deviceRole) {
      this.deviceRole = deviceRole;
      return this;
    }

    public Builder issuedAt(LocalDateTime issuedAt) {
      this.issuedAt = issuedAt;
      return this;
    }

    public Builder lastUsedAt(LocalDateTime lastUsedAt) {
      this.lastUsedAt = lastUsedAt;
      return this;
    }

    public Builder revokedAt(LocalDateTime revokedAt) {
      this.revokedAt = revokedAt;
      return this;
    }

    public Builder organizationId(Long organizationId) {
      this.organizationId = organizationId;
      return this;
    }

    /**
     * The build method creates and returns the immutable Entity object.
     */
    public abstract CompetitionDeviceCredentialDTO build();
  }
}
