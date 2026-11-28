package com.rallyapp.rallymaster.model;

import com.rallyapp.rallymaster.model.base.BaseCompetitorTimeAllowance;
import com.rallyapp.rallymaster.model.RallyEntry;
import com.rallyapp.rallymaster.model.Route;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public interface CompetitorTimeAllowance<RALLYENTRY, ROUTE, CHECKPOINT>
    extends BaseCompetitorTimeAllowance<RALLYENTRY, ROUTE, CHECKPOINT>
{ 
}
