package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitionDeviceCredentialEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredential;
import com.rallyapp.rallymaster.model.CompetitionDeviceCredentialDeviceRole;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitionDeviceCredential")
@Table(name="competition_device_credential",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "credentialId"
               })
       }
)
public class CompetitionDeviceCredentialEntity
    extends BaseCompetitionDeviceCredentialEntity
    implements CompetitionDeviceCredential<RallyEntryEntity, RouteEntity>, Serializable
{
	public CompetitionDeviceCredentialEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitionDeviceCredentialEntity (Builder builder)
    {
        this.credentialId = builder.credentialId;
        this.secretHash = builder.secretHash;
        this.deviceRole = builder.deviceRole;
        this.issuedAt = builder.issuedAt;
        this.lastUsedAt = builder.lastUsedAt;
        this.revokedAt = builder.revokedAt;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private String credentialId = null;
        private String secretHash = null;
        private CompetitionDeviceCredentialDeviceRole deviceRole = null;
        private LocalDateTime issuedAt = null;
        private LocalDateTime lastUsedAt = null;
        private LocalDateTime revokedAt = null;
        private Long organizationId = null;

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
        public CompetitionDeviceCredentialEntity build() {
            return new CompetitionDeviceCredentialEntity(this);
        }
    }
}
