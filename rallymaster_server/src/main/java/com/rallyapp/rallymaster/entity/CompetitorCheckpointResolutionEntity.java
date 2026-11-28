package com.rallyapp.rallymaster.entity;


import com.rallyapp.rallymaster.entity.base.BaseCompetitorCheckpointResolutionEntity;
import com.rallyapp.rallymaster.entity.CompetitorCheckpointResultEntity;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolution;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionDecision;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolutionFinalResult;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity(name="CompetitorCheckpointResolution")
@Table(name="competitor_checkpoint_resolution",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = {
                       "checkpointResult_id"
               })
       }
)
public class CompetitorCheckpointResolutionEntity
    extends BaseCompetitorCheckpointResolutionEntity
    implements CompetitorCheckpointResolution<CompetitorCheckpointResultEntity>, Serializable
{
	public CompetitorCheckpointResolutionEntity ()
	{
		super();
	}
	
    // Private constructor to force the use of the Builder
    private CompetitorCheckpointResolutionEntity (Builder builder)
    {
        this.decision = builder.decision;
        this.finalPoints = builder.finalPoints;
        this.finalResult = builder.finalResult;
        this.reason = builder.reason;
        this.resolvedAt = builder.resolvedAt;
        this.resolvedByUserId = builder.resolvedByUserId;
        this.organizationId = builder.organizationId;
    }

    public static class Builder {

        private CompetitorCheckpointResolutionDecision decision = null;
        private Long finalPoints = null;
        private CompetitorCheckpointResolutionFinalResult finalResult = null;
        private String reason = null;
        private LocalDateTime resolvedAt = null;
        private Long resolvedByUserId = null;
        private Long organizationId = null;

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
        public CompetitorCheckpointResolutionEntity build() {
            return new CompetitorCheckpointResolutionEntity(this);
        }
    }
}
