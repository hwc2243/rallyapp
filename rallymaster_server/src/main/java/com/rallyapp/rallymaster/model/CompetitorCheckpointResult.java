package com.rallyapp.rallymaster.model;

import com.rallyapp.rallymaster.model.base.BaseCompetitorCheckpointResult;
import com.rallyapp.rallymaster.model.Checkpoint;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultClientResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultServerResult;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResultStatus;
import com.rallyapp.rallymaster.model.CompetitorTelemetry;
import com.rallyapp.rallymaster.model.CompetitorCheckpointResolution;
import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface CompetitorCheckpointResult<RALLYENTRY, ROUTE, CHECKPOINT, COMPETITORTELEMETRY, COMPETITORCHECKPOINTRESOLUTION> extends BaseCompetitorCheckpointResult<RALLYENTRY, ROUTE, CHECKPOINT, COMPETITORTELEMETRY, COMPETITORCHECKPOINTRESOLUTION>
{ 
}
