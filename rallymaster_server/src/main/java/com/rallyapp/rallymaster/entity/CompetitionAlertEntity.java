package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitionAlertEntity;
import com.rallyapp.rallymaster.entity.CompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitionAlert;
import com.rallyapp.rallymaster.model.CompetitionAlertAlertType;
import com.rallyapp.rallymaster.model.CompetitionAlertStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitionAlert")
@Table(name="competition_alert")
public class CompetitionAlertEntity
    extends BaseCompetitionAlertEntity
    implements CompetitionAlert<RouteEntity, CompetitionAlertRecipientEntity>, Serializable
{
	public CompetitionAlertEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitionAlertEntity (Builder builder)
    {
        this.alertType = builder.alertType;
        this.status = builder.status;
        this.message = builder.message;
        this.createdAt = builder.createdAt;
        this.createdByUserId = builder.createdByUserId;
        this.cancelledAt = builder.cancelledAt;
        this.cancelledByUserId = builder.cancelledByUserId;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private CompetitionAlertAlertType alertType = null;
        private CompetitionAlertStatus status = null;
        private String message = null;
        private LocalDateTime createdAt = null;
        private Long createdByUserId = null;
        private LocalDateTime cancelledAt = null;
        private Long cancelledByUserId = null;
        private Long organizationId = null;

        public Builder alertType(CompetitionAlertAlertType alertType) {
            this.alertType = alertType;
            return this;
        }

        public Builder status(CompetitionAlertStatus status) {
            this.status = status;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder createdByUserId(Long createdByUserId) {
            this.createdByUserId = createdByUserId;
            return this;
        }

        public Builder cancelledAt(LocalDateTime cancelledAt) {
            this.cancelledAt = cancelledAt;
            return this;
        }

        public Builder cancelledByUserId(Long cancelledByUserId) {
            this.cancelledByUserId = cancelledByUserId;
            return this;
        }

        public Builder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }

        /**
         * The build method creates and returns the immutable Entity object.
         */
        public CompetitionAlertEntity build() {
            return new CompetitionAlertEntity(this);
        }
    }
}
