package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitorCheckpointBackupEvidenceEntity;
import com.rallyapp.rallymaster.entity.CheckpointEntity;
import com.rallyapp.rallymaster.entity.RallyEntryEntity;
import com.rallyapp.rallymaster.entity.RouteEntity;
import com.rallyapp.rallymaster.model.CompetitorCheckpointBackupEvidence;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitorCheckpointBackupEvidence")
@Table(name="competitor_checkpoint_backup_evidence",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "rallyEntry_id", 
                       "checkpoint_id"
               }),
               @UniqueConstraint(columnNames = {
                       "rallyEntry_id", 
                       "submissionId"
               })
       }
)
public class CompetitorCheckpointBackupEvidenceEntity
    extends BaseCompetitorCheckpointBackupEvidenceEntity
    implements CompetitorCheckpointBackupEvidence<RallyEntryEntity, RouteEntity, CheckpointEntity>, Serializable
{
	public CompetitorCheckpointBackupEvidenceEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitorCheckpointBackupEvidenceEntity (Builder builder)
    {
        this.submissionId = builder.submissionId;
        this.actualArrivalEpochMillis = builder.actualArrivalEpochMillis;
        this.clientPoints = builder.clientPoints;
        this.uploadedAt = builder.uploadedAt;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private String submissionId = null;
        private Long actualArrivalEpochMillis = null;
        private Long clientPoints = null;
        private LocalDateTime uploadedAt = null;
        private Long organizationId = null;

        public Builder submissionId(String submissionId) {
            this.submissionId = submissionId;
            return this;
        }

        public Builder actualArrivalEpochMillis(Long actualArrivalEpochMillis) {
            this.actualArrivalEpochMillis = actualArrivalEpochMillis;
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
        public CompetitorCheckpointBackupEvidenceEntity build() {
            return new CompetitorCheckpointBackupEvidenceEntity(this);
        }
    }
}
