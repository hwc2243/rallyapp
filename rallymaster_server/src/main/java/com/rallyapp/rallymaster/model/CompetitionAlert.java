package com.rallyapp.rallymaster.model;

import com.rallyapp.rallymaster.model.base.BaseCompetitionAlert;
import com.rallyapp.rallymaster.model.CompetitionAlertAlertType;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipient;
import com.rallyapp.rallymaster.model.CompetitionAlertStatus;
import com.rallyapp.rallymaster.model.Route;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface CompetitionAlert<ROUTE, COMPETITIONALERTRECIPIENT> extends BaseCompetitionAlert<ROUTE, COMPETITIONALERTRECIPIENT>
{ 
}
