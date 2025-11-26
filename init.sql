USE cs3380;

-- Drop tables in reverse order of dependencies to avoid foreign key issues
DROP TABLE IF EXISTS skaterStats;
DROP TABLE IF EXISTS goalieStats;
DROP TABLE IF EXISTS officials;
DROP TABLE IF EXISTS penalties;
DROP TABLE IF EXISTS goals;
DROP TABLE IF EXISTS playPlayers;
DROP TABLE IF EXISTS plays;
DROP TABLE IF EXISTS shifts;
DROP TABLE IF EXISTS gameTeamInformation;
DROP TABLE IF EXISTS playerTeam;
DROP TABLE IF EXISTS game;
DROP TABLE IF EXISTS team;
DROP TABLE IF EXISTS player;

-- Create tables in the correct order of dependencies
CREATE TABLE team (
    teamID NUMERIC PRIMARY KEY,
    franchiseID NUMERIC,
    shortName TEXT,
    teamName TEXT,
    abbreviation TEXT
);

CREATE TABLE player (
    playerID NUMERIC PRIMARY KEY,
    name TEXT,
    nationality TEXT,
    birthCity TEXT,
    primaryPosition TEXT,
    birthDate DATE,
    birthStateProvince TEXT,
    height FLOAT
);

CREATE TABLE game (
    gameID NUMERIC PRIMARY KEY,
    season TEXT,
    date DATE,
    time TIME,
    awayTeamID NUMERIC,
    homeTeamID NUMERIC,
    awayGoals NUMERIC,
    homeGoals NUMERIC,
    outcome TEXT,
    homeRinkSide TEXT,
    type TEXT,
    FOREIGN KEY (awayTeamID) REFERENCES team(teamID),
    FOREIGN KEY (homeTeamID) REFERENCES team(teamID)
);

CREATE TABLE skaterStats (
    gameID NUMERIC,
    playerID NUMERIC,
    teamID NUMERIC,
    timeOnIce NUMERIC,
    assists NUMERIC,
    goals NUMERIC,
    shots NUMERIC,
    hits NUMERIC,
    ppGoals NUMERIC,
    ppAssists NUMERIC,
    PRIMARY KEY (gameID, playerID, teamID),
    FOREIGN KEY (gameID) REFERENCES game(gameID),
    FOREIGN KEY (playerID) REFERENCES player(playerID),
    FOREIGN KEY (teamID) REFERENCES team(teamID)
);

CREATE TABLE goalieStats (
    gameID NUMERIC,
    playerID NUMERIC,
    teamID NUMERIC,
    timeOnIce NUMERIC,
    shots NUMERIC,
    saves NUMERIC,
    ppSaves NUMERIC,
    pim NUMERIC,
    PRIMARY KEY (gameID, playerID, teamID),
    FOREIGN KEY (gameID) REFERENCES game(gameID),
    FOREIGN KEY (playerID) REFERENCES player(playerID),
    FOREIGN KEY (teamID) REFERENCES team(teamID)
);

CREATE TABLE officials (
    gameID NUMERIC PRIMARY KEY,
    officialName TEXT,
    officialType TEXT,
    FOREIGN KEY (gameID) REFERENCES game(gameID)
);

CREATE TABLE plays (
    playID BIGINT PRIMARY KEY,
    gameID NUMERIC,
    teamIDFor NUMERIC,
    teamIDAgainst NUMERIC,
    event TEXT,
    secondary TEXT,
    x NUMERIC,
    y NUMERIC,
    period NUMERIC,
    periodType TEXT,
    FOREIGN KEY (gameID) REFERENCES game(gameID),
    FOREIGN KEY (teamIDFor) REFERENCES team(teamID),
    FOREIGN KEY (teamIDAgainst) REFERENCES team(teamID)
);

CREATE TABLE penalties (
    playID BIGINT PRIMARY KEY,
    penaltySeverity TEXT,
    penaltyMinutes NUMERIC,
    FOREIGN KEY (playID) REFERENCES plays(playID)
);

CREATE TABLE goals (
    playID BIGINT PRIMARY KEY,
    strength TEXT,
    gameWinningGoal TEXT,
    emptyNet TEXT,
    FOREIGN KEY (playID) REFERENCES plays(playID)
);

CREATE TABLE playerTeam (
    teamID NUMERIC,
    playerID NUMERIC,
    gameID NUMERIC,
    PRIMARY KEY (gameID, playerID, teamID),
    FOREIGN KEY (gameID) REFERENCES game(gameID),
    FOREIGN KEY (playerID) REFERENCES player(playerID),
    FOREIGN KEY (teamID) REFERENCES team(teamID)
);

CREATE TABLE playPlayers (
    playID BIGINT PRIMARY KEY,
    playerID NUMERIC,
    playerType TEXT,
    FOREIGN KEY (playID) REFERENCES plays(playID),
    FOREIGN KEY (playerID) REFERENCES player(playerID)
);

CREATE TABLE shifts (
    gameID NUMERIC,
    playerID NUMERIC,
    period NUMERIC,
    shiftStart NUMERIC,
    shiftEnd NUMERIC,
    PRIMARY KEY (gameID, playerID, period, shiftStart),
    FOREIGN KEY (gameID) REFERENCES game(gameID),
    FOREIGN KEY (playerID) REFERENCES player(playerID)
);

CREATE TABLE gameTeamInformation (
    gameID NUMERIC,
    teamID NUMERIC,
    HoA TEXT,
    won BIT,
    settledIn TEXT,
    headCoach TEXT,
    goals NUMERIC,
    shots NUMERIC,
    hits NUMERIC,
    pim NUMERIC,
    PRIMARY KEY (gameID, teamID),
    FOREIGN KEY (gameID) REFERENCES game(gameID),
    FOREIGN KEY (teamID) REFERENCES team(teamID)
);
