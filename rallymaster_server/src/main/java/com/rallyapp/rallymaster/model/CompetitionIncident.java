package com.rallyapp.rallymaster.model;

import com.rallyapp.rallymaster.model.base.BaseCompetitionIncident;
import com.rallyapp.rallymaster.model.CompetitionIncidentIncidentType;
import com.rallyapp.rallymaster.model.CompetitionIncidentStatus;
import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface CompetitionIncident<RALLYENTRY, ROUTE> extends BaseCompetitionIncident<RALLYENTRY, ROUTE>
{ 
}
