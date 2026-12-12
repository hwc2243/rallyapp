package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitionAlertRecipientEntity;
import com.rallyapp.rallymaster.entity.CompetitionAlertEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipient;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitionAlertRecipient")
@Table(name="competition_alert_recipient",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "alert_id", 
                       "rallyEntry_id"
               })
       }
)
public class CompetitionAlertRecipientEntity
    extends BaseCompetitionAlertRecipientEntity
    implements CompetitionAlertRecipient<CompetitionAlertEntity, RallyEntryEntity>, Serializable
{
	public CompetitionAlertRecipientEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitionAlertRecipientEntity (Builder builder)
    {
        this.status = builder.status;
        this.deliveredAt = builder.deliveredAt;
        this.acknowledgedAt = builder.acknowledgedAt;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private CompetitionAlertRecipientStatus status = null;
        private LocalDateTime deliveredAt = null;
        private LocalDateTime acknowledgedAt = null;
        private Long organizationId = null;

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
        public CompetitionAlertRecipientEntity build() {
            return new CompetitionAlertRecipientEntity(this);
        }
    }
}
