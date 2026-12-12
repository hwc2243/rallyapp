package com.rallyapp.rallymaster.model;

import com.rallyapp.rallymaster.model.base.BaseCompetitionAlertRecipient;
import com.rallyapp.rallymaster.model.CompetitionAlert;
import com.rallyapp.rallymaster.model.CompetitionAlertRecipientStatus;
import com.rallyapp.rallymaster.model.RallyEntry;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface CompetitionAlertRecipient<COMPETITIONALERT, RALLYENTRY> extends BaseCompetitionAlertRecipient<COMPETITIONALERT, RALLYENTRY>
{ 
}
