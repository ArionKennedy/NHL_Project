import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.PreparedStatement;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Array;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Scanner;

public class NHL_UI
{
    private static String userName;
    private static String password;
    private static String prompt = "Please Enter a Command => ";
    private static String side = "│";
    private static String[] menuStrings =
    {
        "Commands:",
        "h - Get help",
        "p <name> - Search for player ID and their info",
        "t <team name> - Search for team ID and their info",
        "tp <team name> - Retrieve list of player IDs and player names",
        "g <date> - Search for game ID, home team, and away team",
        "of <gameID> - Search for officials who officiated a game",
        "gi <team ID> - Retrieve list of game information by team ID",
        "g <season> <team ID> - Search for list of game IDs by season",
        "gs <gameID> <player ID> - Get skater's game stats",
        "os <season> <player ID> - Get goalie's season stats",
        "ss <season> <player ID> - Get skater's season stats",
        "ts <season> <team ID> - Get team's season stats",
        "gp <game ID> - Retrieve penalty plays that occurred in the game",
        "gg <game ID> - Retrieve goals that occurred in the game",
        "q - Exit the program"
    };

    static Connection connection;

    public static void main(String[] args) throws Exception {
        // Hardcoded MSSQL connection URL
        String username = "khanz2";
        String password = "7892527";

        String connectionUrl =
            "jdbc:sqlserver://uranium.cs.umanitoba.ca:1433;"
            + "database=cs3380;"
            + "user=" + username + ";"
            + "password=" + password + ";"
            + "encrypt=false;"
            + "trustServerCertificate=false;"
            + "loginTimeout=60;";

            try (MyDatabase db = new MyDatabase(connectionUrl, username, password)) 
            {
                // Run the console interface
                runConsole(db);
            }

        System.out.println("Exiting...");
    }

    public static void runConsole(MyDatabase db) 
    {
        int introOffset = 4;
        Scanner console = new Scanner(System.in);
        String introMessage = "\n" + side + " COMP 3380 Database Project - Group 4 (Arion Kennedy, Janela Gayot, Zaid Khan) " + side + "\n";
        int introStringSize = introMessage.length() - introOffset;
        String topLineMessage = Helper.maketop(introStringSize);
        String bottomLineMessage = Helper.makeBottom(introStringSize);
        System.out.println(topLineMessage + introMessage + bottomLineMessage + "\n");
        System.out.print(prompt);
        String line = console.nextLine();
        String[] parts;
        String arg = "";

        while (line != null && !line.equals("q")) 
        {
            parts = line.split("\\s+");

            if (line.indexOf(" ") > 0)
                arg = line.substring(line.indexOf(" ")).trim();

            if (parts[0].equals("h"))
                printMenu();

            else if (parts[0].equals("p")) 
            {
                if(parts.length == 2)
                {
                    db.searchPlayerInfo(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a name.");
                }

            }
            else if (parts[0].equals("t")) 
            {
                if(parts[1] != null)
                {
                    db.searchTeamInfo(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a team name.");
                }
            }
            else if (parts[0].equals("tp")) 
            {
                if(parts[1] != null)
                {
                    db.getTeamPlayers(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a team name.");
                }
            }
            else if (parts[0].equals("g")) 
            {
                if(parts[1] != null)
                {
                    db.searchGame(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a date (format: YYYY/MM/DDT00:00:00Z).");
                }
            }
            else if (parts[0].equals("of")) 
            {
                if(parts[1] != null)
                {
                    db.searchOfficialsInfo(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a game ID.");
                }
            }
            else if (parts[0].equals("gi")) 
            {
                if(parts[1] != null)
                {
                    db.getTeamGames(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a team ID.");
                }
            }
            else if (parts[0].equals("g")) 
            {
                if (parts.length >= 3) 
                {
                    db.getTeamSeasonGames(parts[1], parts[2]);
                }
                else 
                {
                    System.out.println("Please enter a season and team ID.");
                }
            }
            else if (parts[0].equals("gs")) 
            {
                if(parts.length >= 3)
                {
                    db.getSkaterGameStats(parts[1], parts[2]);
                }
                else
                {
                    System.out.println("Please enter a game ID and player ID.");
                }
            }
            else if (parts[0].equals("os")) 
            {
                if(parts.length >= 3)
                {
                    db.getGoalieSeasonStats(parts[1], parts[2]);
                }
                else
                {
                    System.out.println("Please enter a season and player ID.");
                }
            }
            else if (parts[0].equals("ss")) 
            {
                if(parts.length >= 3)
                {
                    db.getSkaterSeasonStats(parts[1], parts[2]);
                }
                else
                {
                    System.out.println("Please enter a season and player ID.");
                }
            }
            else if (parts[0].equals("ts")) 
            {
                if(parts.length >= 3)
                {
                    db.getTeamSeasonStats(parts[1], parts[2]);
                }
                else
                {
                    System.out.println("Please enter a season and team ID.");
                }
            }
            else if (parts[0].equals("gp")) 
            {
                if(parts[1] != null)
                {
                    db.getGamePenaltyPlays(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a game ID.");
                }
            }
            else if (parts[0].equals("gg")) 
            {
                if(parts[1] != null)
                {
                    db.getGameGoalPlays(parts[1]);
                }
                else
                {
                    System.out.println("Please enter a game ID.");
                }
            }
            else 
                System.out.println("Get help. Enter h"); 


            System.out.print(prompt);
            line = console.nextLine();
        }

        console.close();
    }

    private static void printMenu() 
    {

        int sizeOffset = 2;
        int longestStringSize = 0;
        String topLine;
        String bottomLine;

        longestStringSize = Helper.largestString(menuStrings);

        topLine = Helper.maketop(longestStringSize + sizeOffset);

        System.out.println(topLine);

        for(int index = 0; index < menuStrings.length; index++)
        {
            String deadSpace = Helper.addSpace(longestStringSize, menuStrings[index].length());
            System.out.println(side + " " + menuStrings[index] + deadSpace + side);
        }

        bottomLine = Helper.makeBottom(longestStringSize + sizeOffset);

        System.out.println(bottomLine);
    }
}

class Helper
{
    private static int sizeOffset = 2;
    private static String topNBottom = "─";
    private static String side = "│";
    private static String topLeftCorner = "┌";
    private static String topRightCorner = "┐";
    private static String bottomLeftCorner = "└";
    private static String bottomRightCorner = "┘";
    private static String middleLeft = "├";
    private static String middleRight = "┤";
    private static String topMiddle = "┬";
    private static String bottomMiddle = "┴";
    private static String centerMiddle = "┼";

    protected Helper() 
    {
        // Constructor
    }

    protected static void setSizes(String[] colNames, int[] columnSizes) 
    {
        for(int index = 0; index < colNames.length; index++)
        {
            columnSizes[index] = colNames[index].length();
        }
    }

    protected static String addSpace(int longerSize, int shorterSize)
    {
        String result = "";

        for(int index = 0; index < longerSize - shorterSize; index++)
        {
            result += " ";
        }

        return result + " ";
    }

    protected static String maketop(int stringLength) 
    {
        String result = topLeftCorner;

        if (stringLength >= 0) 
        {
            for(int index = 0; index < stringLength; ++index) 
            {
                result = result + topNBottom;
            }
        }

        result = result + topRightCorner;
        return result;
    }

    protected static String makeBottom(int stringLength) 
    {
        String result = bottomLeftCorner;

        if (stringLength >= 0) 
        {
            for(int index = 0; index < stringLength; ++index) 
            {
                result = result + topNBottom;
            }
        }

        result = result + bottomRightCorner;
        return result;
    }

    protected static int largestString(String[] stringList)
    {
        int result = 0;

        for(int index = 0; index < stringList.length; index++)
        {
            if(stringList[index].length() > result)
            {
                result = stringList[index].length();
            }
        }

        return result;
    }

    protected static String makeResultTop(int[] columnSizes, String[] colNames) 
    {
        String result = topLeftCorner;
        for(int index = 0; index < columnSizes.length; index++) 
        {
            for(int i = 0; i < columnSizes[index] + sizeOffset; i++)
            {
                result = result + topNBottom;
            }
            if(index == columnSizes.length - 1)
            {
                result += topRightCorner;
            }
            else
            {
                result += topMiddle;
            }
        }

        result += "\n" + side;
        for(int index = 0; index < columnSizes.length; index++) 
        {
            result += " " + colNames[index] + addSpace(columnSizes[index], colNames[index].length()) + side;
        }
        result += "\n" + middleLeft;
        for(int index = 0; index < columnSizes.length; index++) 
        {
            for(int i = 0; i < columnSizes[index] + sizeOffset; i++)
            {
                result += topNBottom;
            }
            if(index == columnSizes.length - 1)
            {
                result += middleRight + "\n";
            }
            else
            {
                result += centerMiddle;
            }
        }
        return result;
    }

    protected static String makeResultCenter(ArrayList[] results, int[] columnSizes) 
    {
        String result = "";

        for(int index = 0; index < results[0].size(); index++) 
        {
            String dataString = side;
            String underString = "";
            for(int innerIndex = 0; innerIndex < columnSizes.length; innerIndex++) 
            {
                dataString += " " + results[innerIndex].get(index) + addSpace(columnSizes[innerIndex], results[innerIndex].get(index).toString().length()) + side;
            }

            dataString += "\n";

            if(index != results[0].size() - 1) 
            {
                underString += middleLeft;
                for(int innerIndex = 0; innerIndex < columnSizes.length; innerIndex++) 
                {
                    for(int i = 0; i < columnSizes[innerIndex] + sizeOffset; i++)
                    {
                        underString += topNBottom;
                    }

                    if(innerIndex == columnSizes.length - 1)
                    {
                        underString += middleRight + "\n";
                    }
                    else
                    {
                        underString += centerMiddle;
                    }
                }
            }
            result += dataString + underString;
        }

        return result;
    }

    protected static String makeResultBottom(int[] columnSizes) 
    {
        String result = bottomLeftCorner;
        for(int index = 0; index < columnSizes.length; index++) 
        {
            for(int i = 0; i < columnSizes[index] + sizeOffset; i++)
            {
                result = result + topNBottom;
            }

            if(index == columnSizes.length - 1)
            {
                result += bottomRightCorner + "\n";
            }
            else
            {
                result += bottomMiddle;
            }
        }
        return result;
    }

    protected static String printResults(ArrayList<String>[] arrayLists, int[] columnSizes, String[] colNames) 
    {
        return Helper.makeResultTop(columnSizes, colNames) + Helper.makeResultCenter(arrayLists, columnSizes) + Helper.makeResultBottom(columnSizes);
    }

    protected static ArrayList<String>[] getArrayLists(int numColumns) 
    {
        ArrayList<String>[] arrayLists = new ArrayList[numColumns];

        for(int i = 0; i < numColumns; i++) 
        {
            arrayLists[i] = new ArrayList<String>();
        }

        return arrayLists;
    }
}

class MyDatabase implements AutoCloseable {
    private Connection connection;

    public MyDatabase(String connectionUrl, String username, String password) {
        try {
            // Load the MSSQL JDBC driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            // Create a connection to the database
            connection = DriverManager.getConnection(connectionUrl, username, password);
            System.out.println("Database connection established.");
        } catch (ClassNotFoundException e) {
            System.err.println("MSSQL JDBC driver not found.");
            e.printStackTrace(System.out);
        } catch (SQLException e) {
            System.err.println("Failed to connect to the database.");
            e.printStackTrace(System.out);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Failed to close the database connection.");
            e.printStackTrace(System.out);
        }
    }

    @Override
    public void close() {
        closeConnection();
    }

    // Existing methods for database operations
    public void searchPlayerInfo(String name) {
        // Setup
        int numColumns = 8;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"name", "playerID", "height", "nationality", "birthDate", "birthCity", "birthStateProvince", "primaryPosition"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);

        // Updated SQL query with CAST
        String sql = "SELECT * FROM player WHERE LOWER(CAST(name AS NVARCHAR(MAX))) LIKE ?";

        Helper.setSizes(colNames, columnSizes);

        try 
        {
            // Prepare and execute
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, name + "%");
            ResultSet resultSet = statement.executeQuery();

            // Get Results and sizes
            while (resultSet.next()) 
            {
                // Add to lists
                arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));
                arrayLists[5].add(resultSet.getString(colNames[5]));
                arrayLists[6].add(resultSet.getString(colNames[6]));
                arrayLists[7].add(resultSet.getString(colNames[7]));

                // Check for largest string in each column
                for (int index = 0; index < numColumns; index++) {
                    if (arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                // Increment result number
                resultNumber++;
            }

            // Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

            resultSet.close();
            statement.close();
        } 
        catch (SQLException e)
        {
            e.printStackTrace(System.out);
        }
    }

    public void searchTeamInfo(String teamname)
    {
        //Setup
        int numColumns = 5;//
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"teamName", "teamID", "franchiseID", "shortName", "abbreviation"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT * FROM team WHERE LOWER(teamName) LIKE ?";

        Helper.setSizes(colNames, columnSizes);

        try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, "%"+ teamname + "%");
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
				arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch (SQLException e)
        {
			e.printStackTrace(System.out);
		}
    }

    public void getTeamPlayers(String teamname)
    {
        //Setup
        int numColumns = 3;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String colNames[] = {"teamID", "playerID", "name"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "WITH teamInfo AS ( " +
            "SELECT t.teamID, t.teamName " +
            "FROM team t "+
            "WHERE t.teamName LIKE ? "+
        ") " +
        "SELECT DISTINCT ti.teamID, p.playerID, p.name "+
        "FROM teamInfo ti "+
        "JOIN playerTeam pt ON pt.teamID = ti.teamID "+
        "JOIN player p ON pt.playerID = p.playerID";
        
        Helper.setSizes(colNames, columnSizes);

		try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, teamname + "%");
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
				arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
    }

    public void searchGame(String date)
    {
        //Setup
        int numColumns = 6;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"gameID", "season", "date", "time", "homeRinkSide", "outcome"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT * FROM game WHERE date = ?";

        Helper.setSizes(colNames, columnSizes);

		try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, date);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
				arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));
                arrayLists[5].add(resultSet.getString(colNames[5]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }
                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
    }

    public void searchOfficialsInfo(String gid)
    {
        //Setup
        int numColumns = 3;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"gameID", "officialName", "officialType"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT g.gameID, o.officialName, o.officialType FROM officials o JOIN game g ON g.gameID = o.gameID WHERE g.gameID = ?";

        Helper.setSizes(colNames, columnSizes);

		try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, gid);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
				arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
    }

    public void getTeamGames(String tid)
    {
        //Setup
        int numColumns = 6;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"gameID", "outcome", "homeGoals", "awayGoals", "homeTeamID", "awayTeamID"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT " + 
                        "g.gameID, g.outcome, g.homeGoals, g.awayGoals, g.homeTeamID, g.awayTeamID " +
                        "FROM game g" +
                        "WHERE c.homeTeamID = ? " + 
                        "OR c.awayTeamID = ? " + 
                        "ORDER BY g.gameID";

        Helper.setSizes(colNames, columnSizes);

		try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, tid);
            statement.setString(2, tid);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
				arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));
                arrayLists[5].add(resultSet.getString(colNames[5]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
    }

    public void getTeamSeasonStats(String season, String tid)
    {
        //Setup
        int numColumns = 5;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"teamName", "wins", "numHome", "numAway", "avgPIM"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT t.teamName, COUNT(CASE WHEN gti.won = 1 THEN 1 END) AS wins, "+
            "COUNT(CASE WHEN gti.HoA = 'home' THEN 1 END) AS numHome, "+
            "COUNT(CASE WHEN gti.HoA = 'away' THEN 1 END) AS numAway, "+
            "AVG(gti.pim) AS avgPIM "+
            "FROM gameTeamInformation ts "+
            "JOIN game g ON gti.gameID = g.gameID "+
            "JOIN team t ON gti.teamID = t.teamID "+
            "WHERE gti.teamID = ? "+
            "AND g.season = ?";

        Helper.setSizes(colNames, columnSizes);

		try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, tid);
            statement.setString(2, season);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
                arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));
				
                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
    }

    public void getTeamSeasonGames(String season, String tid){
        //Setup
        int numColumns = 6;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNamesStrings = {"gameID", "outcome", "homeGoals", "awayGoals", "homeTeamID", "awayTeamID"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT " + 
        "g.gameID, g.outcome, g.homeGoals, g.awayGoals, g.homeTeamID, g.awayTeamID " +
        "FROM game g" +
        "WHERE g.season = ? and (g.homeTeamID = ? " + 
        "OR g.awayTeamID = ? )" + 
        "GROUP BY g.gameID";

        Helper.setSizes(colNamesStrings, columnSizes);

        try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, season);
            statement.setString(2, tid);
            statement.setString(3, tid);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
                arrayLists[0].add(resultSet.getString(colNamesStrings[0]));
                arrayLists[1].add(resultSet.getString(colNamesStrings[1]));
                arrayLists[2].add(resultSet.getString(colNamesStrings[2]));
                arrayLists[3].add(resultSet.getString(colNamesStrings[3]));
                arrayLists[4].add(resultSet.getString(colNamesStrings[4]));
                arrayLists[5].add(resultSet.getString(colNamesStrings[5]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNamesStrings));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
        
    }

    public void getSkaterGameStats(String gid, String pid)
    {
        //Setup
        int numColumns = 8;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"season", "shots", "goals", "assists", "timeOnIce", "hits", "ppGoals", "ppAssists"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD 
        String sql = "SELECT " + 
                        "g.season, " + 
                        "SUM(sk.shots) AS shots, " +
                        "SUM(sk.goals) AS goals " + 
                        "SUM(sk.assists) AS assists, " +
                        "SUM(sk.timeOnIce) AS timeOnIce, " +
                        "SUM(sk.hits) AS hits, " +
                        "SUM(sk.ppGoals) AS ppGoals, " + 
                        "SUM(sk.ppAssists) AS ppAssists " + 
                        "FROM skaterStats sk " +
                        "JOIN game g ON sk.gameID = g.gameID " +
                        "WHERE sk.playerID = ? " + 
                        "AND g.gameID = ?";

        Helper.setSizes(colNames, columnSizes);

        try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, pid);
            statement.setString(2, gid);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
                arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));
                arrayLists[5].add(resultSet.getString(colNames[5]));
                arrayLists[6].add(resultSet.getString(colNames[6]));
                arrayLists[7].add(resultSet.getString(colNames[7]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
        
    }

    public void getGoalieSeasonStats(String season, String pid)
    {
        //Setup
        int numColumns = 7;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"season", "shots", "assists", "timeOnIce", "saves", "pim", "ppSaves"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD 
        String sql = "SELECT g.season, SUM(go.shots) as shots, SUM(go.assists) as assists, SUM(go.timeOnIce) as timeOnIce, SUM(go.saves) as saves, SUM(go.pim) as pim, SUM(go.ppSaves) as ppSaves " + 
                        "FROM goalieStats go JOIN game g ON go.gameID = g.gameID " +
                        "WHERE go.playerID = ? " + 
                        "AND g.season = ?";
        
        Helper.setSizes(colNames, columnSizes);
        
        try{
             //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, pid);
            statement.setString(2, season);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
                arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));
                arrayLists[5].add(resultSet.getString(colNames[5]));
                arrayLists[6].add(resultSet.getString(colNames[6]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
        }
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}       
    }

    public void getSkaterSeasonStats(String season, String pid)
    {
        //Setup
        int numColumns = 8;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"season", "shots", "goals", "assists", "timeOnIce", "hits", "ppGoals", "ppAssists"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        String sql = "SELECT g.season,SUM(sk.shots) as shots, SUM(sk.goals) as goals, SUM(sk.assists) as assists, SUM(sk.timeOnIce) as timeOnIce, SUM(sk.hits) as hits, SUM(sk.ppGoals) as ppGoals, SUM(sk.ppAssists)as ppAssists " +
                        "FROM skaterStats sk " + 
                        "JOIN game g ON sk.gameID = g.gameID " +
                        "WHERE sk.playerID = ? " +
                        "AND g.season = ?";

        Helper.setSizes(colNames, columnSizes);

        try {
             //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, pid);
            statement.setString(2, season);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
                arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                arrayLists[4].add(resultSet.getString(colNames[4]));
                arrayLists[5].add(resultSet.getString(colNames[5]));
                arrayLists[6].add(resultSet.getString(colNames[6]));
                arrayLists[7].add(resultSet.getString(colNames[7]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();

        }
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}   
    }

    public void getGamePenaltyPlays(String gid)
    {
        //Setup
        int numColumns = 3;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"playID", "penaltyMinutes", "penaltySeverity"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT p.playID, pen.penaltyMinutes, pen.penaltySeverity " +
                    "FROM game g JOIN plays p ON g.gameID = p.gameID " +
                    "JOIN penalties pen ON p.playID = pen.playID " +
                    "WHERE g.gameID = ?";

        Helper.setSizes(colNames, columnSizes);

		try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, gid);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
				arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));

                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }

                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}

    }

    public void getGameGoalPlays(String gid)
    {
        //Setup
        int numColumns = 4;
        int resultNumber = 0;
        int[] columnSizes = new int[numColumns];
        String[] colNames = {"playID", "strength", "gameWinningGoal", "emptyNet"};
        ArrayList<String>[] arrayLists = Helper.getArrayLists(numColumns);
        // GOOD
        String sql = "SELECT p.playID, go.strength, go.gameWinningGoal, go.emptyNet" 
                    +"FROM game g JOIN plays p ON g.gameID = p.gameID" +
                    "JOIN goals go ON p.playID = go.playID"
                    +"WHERE g.gameID = ?";

        Helper.setSizes(colNames, columnSizes);

		try
        {
            //Prepare and execute
			PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, gid);
			ResultSet resultSet = statement.executeQuery();

            //Get Results and sizes
			while(resultSet.next()) 
            {
                //Add to lists
				arrayLists[0].add(resultSet.getString(colNames[0]));
                arrayLists[1].add(resultSet.getString(colNames[1]));
                arrayLists[2].add(resultSet.getString(colNames[2]));
                arrayLists[3].add(resultSet.getString(colNames[3]));
                
                //Check for largest string in each column
                for(int index = 0; index < numColumns; index++)
                {
                    if(arrayLists[index].get(resultNumber).length() > columnSizes[index])
                        columnSizes[index] = arrayLists[index].get(resultNumber).length();
                }
                //Increment result number
                resultNumber++;
			}

            //Print Results
            System.out.println(Helper.printResults(arrayLists, columnSizes, colNames));

			resultSet.close();
			statement.close();
		}
        catch(SQLException e)
        {
			e.printStackTrace(System.out);
		}
    }
}
