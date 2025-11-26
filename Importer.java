import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Importer {

    Connection connection = null;

    public Importer(Connection connection) throws SQLException {
        this.connection = connection;
    }

    public void importData() {
        try {

            // System.out.println("Importing play players data...");
            // importPlayPlayersData();

            System.out.println("Importing shifts data...");
            importShiftsData();

            // System.out.println("Importing game team information data...");
            // importGameTeamInformationData();

            System.out.println("Data import completed successfully!");
        } catch (Exception e) {
            System.out.println("An error occurred during data import: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void importPlayPlayersData() {
        try {
            String fileName = "data/game_plays_players.csv";
            BufferedReader reader = new BufferedReader(new FileReader(fileName));
            String line = reader.readLine(); // Skip the header line
            int size = 4; // Adjust based on the number of columns in the CSV
            String[] fixedData = new String[size];

            while ((line = reader.readLine()) != null) {
                line = line.replaceAll("\"", ""); // Remove all quotes from the line
                System.out.println(line);

                String[] currData = line.split(",");

                if (currData.length < size) {
                    System.out.println("Skipping line due to insufficient data: " + line);
                    continue; // Skip this line
                }

                for (int i = 0; i < fixedData.length; i++) {
                    if (i < currData.length && currData[i] != null && !currData[i].trim().isEmpty()) {
                        fixedData[i] = currData[i];
                    } else if(i == 0 || i == 1) {
                        fixedData[i] = "0";
                    } else {
                        fixedData[i] = "NA"; // Default value for playerID and playerType
                    }
                }

                fixedData[0] = fixedData[0].replaceAll("_+", ""); // Remove all whitespace from playID
                System.out.println("Fixed playID: " + fixedData[0]);
                System.out.println("Fixed playerID: " + fixedData[1]);
                System.out.println("Fixed playerType: " + fixedData[2]);

                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO playPlayers (playID, playerID, playerType) VALUES (?, ?, ?)")) {

                    stmt.setLong(1, Long.parseLong(fixedData[0])); // playID
                    stmt.setInt(2, Integer.parseInt(fixedData[2])); // playerID
                    stmt.setString(3, fixedData[3]); // playerType

                    stmt.executeUpdate();
                } catch (SQLException e) {
                    System.out.println("Error executing query: " + e.getMessage());
                }
            }
            reader.close();
        } catch (IOException ioe) {
            System.out.println("Error reading file: " + ioe.getMessage());
        }
    }

    public void importShiftsData() {
        try {
            String fileName = "data/game_shifts.csv";
            BufferedReader reader = new BufferedReader(new FileReader(fileName));
            String line = reader.readLine(); // Skip the header line
            int size = 5; // Adjust based on the number of columns in the CSV
            String[] fixedData = new String[size];

            while ((line = reader.readLine()) != null) {
                line = line.replaceAll("\"", ""); // Remove all quotes from the line
                System.out.println(line);

                String[] currData = line.split(",");

                if (currData.length < size) {
                    System.out.println("Skipping line due to insufficient data: " + line);
                    continue; // Skip this line
                }

                for (int i = 0; i < fixedData.length; i++) {
                    if (i < currData.length && currData[i] != null && !currData[i].trim().isEmpty()) {
                        fixedData[i] = currData[i];
                    } else if(i == 0 || i == 1 || i == 2 || i == 3 || i == 4) {
                        fixedData[i] = "0"; // Default value
                    }
                }

                try (PreparedStatement stmt = connection.prepareStatement(
                        "INSERT INTO shifts (gameID, playerID, period, shiftStart, shiftEnd) VALUES (?, ?, ?, ?, ?)")) {
                    stmt.setInt(1, Integer.parseInt(fixedData[0])); // gameID
                    stmt.setInt(2, Integer.parseInt(fixedData[1])); // playerID
                    stmt.setInt(3, Integer.parseInt(fixedData[2])); // period
                    stmt.setInt(4, Integer.parseInt(fixedData[3])); // shiftStart
                    stmt.setInt(5, Integer.parseInt(fixedData[4])); // shiftEnd

                    stmt.executeUpdate();
                } catch (SQLException e) {
                    System.out.println("Error executing query: " + e.getMessage());
                }
            }
            reader.close();
        } catch (IOException ioe) {
            System.out.println("Error reading file: " + ioe.getMessage());
        }
    }

    /*
    0 game_id,              1 gameID NUMERIC,
    1 team_id,              2 teamID NUMERIC,
    2 HoA,                  3 HoA TEXT,
    3 won,                  4 won BIT,
    4 settled_in,           5 settledIn TEXT,
    5 head_coach,           6 headCoach TEXT,
    6 goals,                7 goals NUMERIC,
    7 shots,                8 shots NUMERIC,
    8 hits,                 9 hits NUMERIC,
    9 pim,                  10 pim NUMERIC,
    */
    public void importGameTeamInformationData() {
        try {
            String fileName = "data/game_team_stats.csv";
            BufferedReader reader = new BufferedReader(new FileReader(fileName));
            String line = reader.readLine(); // Skip the header line
            int size = 10; // Adjust based on the number of columns in the CSV
            String[] fixedData = new String[size];

            while ((line = reader.readLine()) != null) {
                line = line.replaceAll("\"", ""); // Remove all quotes from the line
                System.out.println(line);

                String[] currData = line.split(",");

                if (currData.length < size) {
                    System.out.println("Skipping line due to insufficient data: " + line);
                    continue; // Skip this line
                }

                for (int i = 0; i < fixedData.length; i++) {
                    if (i < currData.length && currData[i] != null && !currData[i].trim().isEmpty()) {
                        fixedData[i] = currData[i];
                    } else if(i == 0 || i == 1 || i == 2 || i == 4 || i == 7 || i == 8 || i == 9) {
                        fixedData[i] = "0";
                    } else {
                        fixedData[i] = "NA"; // Default value for playerID and playerType
                    }
                }

                try (PreparedStatement stmt = connection.prepareStatement("INSERT INTO gameTeamInformation (gameID, teamID, HoA, won, settledIn, head_coach, goals, shots, hits, pim) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    
                    stmt.setInt(1, Integer.parseInt(fixedData[0])); // gameID
                    stmt.setInt(2, Integer.parseInt(fixedData[1])); // teamID
                    stmt.setString(3, fixedData[2]); // Hoa

                    if(fixedData[3].equals("True"))
                    {
                        stmt.setInt(4, 1); // won
                    }
                    else
                    {
                        stmt.setInt(4, 0); // won
                    }

                    stmt.setString(5, fixedData[4]); // settledIn
                    stmt.setString(6, fixedData[5]); // head_coach 
                    stmt.setInt(7, Integer.parseInt(fixedData[6])); // goals
                    stmt.setInt(8, Integer.parseInt(fixedData[7])); // shots
                    stmt.setInt(9, Integer.parseInt(fixedData[8])); // hits
                    stmt.setInt(10, Integer.parseInt(fixedData[9])); // pim

                    stmt.executeUpdate();
                } catch (SQLException e) {
                    System.out.println("Error executing query: " + e.getMessage());
                }
            }
            reader.close();
        } catch (IOException ioe) {
            System.out.println("Error reading file: " + ioe.getMessage());
        }
    }
}
