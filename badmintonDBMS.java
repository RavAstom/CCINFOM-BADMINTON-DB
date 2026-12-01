import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;
// java -cp ".;C:\rav\zzMisc\mysql-connector-j-26.10.0\mysql-connector-j-26.10.0.jar" badmintonDBMS
public class badmintonDBMS {

    /*
    ENUM CHOICE HELPERS
    Each one shows a numbered menu and reads the option (assumes valid input)
    */
    private static String pickSkillLevel(Scanner s) {
        System.out.println("Select Skill Level");
        System.out.println("[1] Beginner");
        System.out.println("[2] Intermediate");
        System.out.println("[3] Advanced");
        System.out.print("Choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1: return "Beginner";
            case 2: return "Intermediate";
            default: return "Advanced";
        }
    }

    private static String pickResult(Scanner s) {
        System.out.println("Select Result");
        System.out.println("[1] Winner");
        System.out.println("[2] Loser");
        System.out.print("Choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1: return "Winner";
            default: return "Loser";
        }
    }

    private static String pickPaymentStatus(Scanner s) {
        System.out.println("Select Payment Status");
        System.out.println("[1] Paid");
        System.out.println("[2] Unpaid");
        System.out.print("Choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1: return "Paid";
            default: return "Unpaid";
        }
    }

    private static String pickPaymentMode(Scanner s) {
        System.out.println("Select Payment Mode");
        System.out.println("[1] Cash");
        System.out.println("[2] GCash");
        System.out.println("[3] Maya");
        System.out.println("[4] Bank Transfer");
        System.out.print("Choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1: return "Cash";
            case 2: return "GCash";
            case 3: return "Maya";
            default: return "Bank Transfer";
        }
    }

    /*
    CREATE FUNCTIONS
    */
    private static void CREATE_session(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - GATHER INPUTS avoid asking for PRIMARY KEYS for non composite keys
        System.out.print("Enter Year: ");
        int year = s.nextInt();
        System.out.print("Enter Month: ");
        int month = s.nextInt();
        System.out.print("Enter Day: ");
        int day = s.nextInt();
        s.nextLine();
        System.out.print("Enter Location Name: ");
        String location = s.nextLine();
        System.out.print("Enter Time In 24hh:mm:ss: ");
        String tin = s.nextLine();
        System.out.print("Enter Time Out 24hh:mm:ss ");
        String tout = s.nextLine();
        
        // STEP 2 (OPTIONAL: FORMAT INPUTS. Concatenate DD-MM-YYYY etc)
        String session_Date = String.format("%04d-%02d-%02d", year, month, day);
        
        // STEP 3 - (Get next primary key, doesnt work for composite keys)
        String get_next_id  = "SELECT COALESCE(MAX(session_id), 0) + 1 AS next_session_id " +
                              "FROM queueing_sessions";

        // Step 4 - Set up query (Use '?' for missing values, to be filled up in step 6)
        String query = "INSERT INTO queueing_sessions " +
                       "(session_id, session_date, location_name, time_in, time_out) " +
                       "VALUES (?, ?, ?, ?, ?)";

        
        // STEP 5 - Execute
        try (Connection connection = DriverManager.getConnection(url, username, password);
            Statement session_id_Statement = connection.createStatement();
            ResultSet session_id_Result = session_id_Statement.executeQuery(get_next_id);
            java.sql.PreparedStatement statement = connection.prepareStatement(query)) {
            int next_session_id = 1;
            if (session_id_Result.next()) {
                next_session_id = session_id_Result.getInt("next_session_id");
            }

            // STEP 6 - Use statement.setInt/.setString
            statement.setInt(1, next_session_id);
            statement.setString(2, session_Date);
            statement.setString(3, location);
            statement.setString(4, tin);
            statement.setString(5, tout);

            int rowsInserted = statement.executeUpdate();
            System.out.println(rowsInserted + " session entered successfully.");
        }
    }

    private static void CREATE_player(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - GATHER INPUTS avoid asking for PRIMARY KEYS for non composite keys
        System.out.print("Enter Name: ");
        String name = s.nextLine();
        String lvl = pickSkillLevel(s);
        // STEP 2 - (OPTIONAL: FORMAT INPUTS. Concatenate DD-MM-YYYY etc)

        // STEP 3 - (Get next primary key, doesnt work for composite keys)
        String get_next_id  = "SELECT COALESCE(MAX(player_id), 0) + 1 AS next_id " +
                              "FROM player_record";
        // Step 4 - Set up query (Use '?' for missing values, to be filled up in step 6)
        String query = "INSERT INTO player_record " +
                       "(player_id, player_name, skill_level) " +
                       "VALUES (?, ?, ?)";

        // STEP 5 - Execute
        try (Connection connection = DriverManager.getConnection(url, username, password);
            Statement id_Statement = connection.createStatement();
            ResultSet id_Result = id_Statement.executeQuery(get_next_id);
            java.sql.PreparedStatement statement = connection.prepareStatement(query)) {
            int next_id = 1; // Optional
            if (id_Result.next()) {
                next_id = id_Result.getInt("next_id");
            }

            // STEP 6 - Use statement.setInt/.setString in the format of (int Question Mark Number (1-based indexing), what to replace it with)
            // its like printf but weird
            statement.setInt(1, next_id);
            statement.setString(2, name);
            statement.setString(3, lvl);

            int rowsInserted = statement.executeUpdate();
            System.out.println(rowsInserted + " player entered successfully.");
        }
    }

    private static void CREATE_team(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - GATHER INPUTS avoid asking for PRIMARY KEYS for non composite keys
        System.out.print("Enter Team Name: ");
        String t_name = s.nextLine();
        // STEP 2 - (OPTIONAL: FORMAT INPUTS. Concatenate DD-MM-YYYY etc)

        // STEP 3 - (Get next primary key, doesnt work for composite keys)
        String get_next_id  = "SELECT COALESCE(MAX(team_id), 0) + 1 AS next_id " +
                              "FROM team";
        // Step 4 - Set up query (Use '?' for missing values, to be filled up in step 6)
        String query = "INSERT INTO team " +
                       "(team_id, team_name) " +
                       "VALUES (?, ?)";

        // STEP 5 - Execute
        try (Connection connection = DriverManager.getConnection(url, username, password);
            Statement id_Statement = connection.createStatement();
            ResultSet id_Result = id_Statement.executeQuery(get_next_id);
            java.sql.PreparedStatement statement = connection.prepareStatement(query)) {
            int next_id = 1; // Optional
            if (id_Result.next()) {
                next_id = id_Result.getInt("next_id");
            }

            // STEP 6 - Use statement.setInt/.setString in the format of (int Question Mark Number (1-based indexing), what to replace it with)
            // its like printf but weird
            statement.setInt(1, next_id);
            statement.setString(2, t_name);

            int rowsInserted = statement.executeUpdate();
            System.out.println(rowsInserted + " team entered successfully.");
        }
    }

	private static void CREATE_partners(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - GATHER INPUTS avoid asking for PRIMARY KEYS for non composite keys
		System.out.print("Enter Team ID: ");
        int t_id = s.nextInt();
        System.out.print("Enter Player ID: ");
        int p_id = s.nextInt();
        System.out.print("Enter Match ID: ");
        int m_id = s.nextInt();
		s.nextLine();
        String formattedWin = pickResult(s);
        // STEP 2 - (OPTIONAL: FORMAT INPUTS. Concatenate DD-MM-YYYY etc

        // STEP 3 - (Get next primary key, doesnt work for composite keys)
        
        // Step 4 - Set up query (Use '?' for missing values, to be filled up in step 6)
        String query = "INSERT INTO team_partners" +
						"(team_id, player_id, match_id, is_winner) " +
						"VALUES (?, ?, ?, ?)";

        // STEP 5 - Execute
        try (Connection connection = DriverManager.getConnection(url, username, password);
             java.sql.PreparedStatement statement = connection.prepareStatement(query)) {

            // STEP 6 - Use statement.setInt/.setString in the format of (int Question Mark Number (1-based indexing), what to replace it with)
            // its like printf but weird
            statement.setInt(1, t_id);
			statement.setInt(2, p_id);
			statement.setInt(3, m_id);
			statement.setString(4, formattedWin);

            int rowsInserted = statement.executeUpdate();
            System.out.println(rowsInserted + " team partners entered successfully.");
        }
    }

    private static void CREATE_match(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - GATHER INPUTS avoid asking for PRIMARY KEYS for non composite keys
		System.out.print("Enter Session ID: ");
        int sess_id = s.nextInt();
		s.nextLine();
	
        // STEP 2 - (OPTIONAL: FORMAT INPUTS. Concatenate DD-MM-YYYY etc)

        // STEP 3 - (Get next primary key, doesnt work for composite keys)
        String get_next_id  = "SELECT COALESCE(MAX(match_id), 0) + 1 AS next_id " +
                              "FROM queueing_match";
        // Step 4 - Set up query (Use '?' for missing values, to be filled up in step 6)
        String query = "INSERT INTO queueing_match " +
                       "(match_id, session_id) " +
                       "VALUES (?, ?)";

        // STEP 5 - Execute
        try (Connection connection = DriverManager.getConnection(url, username, password);
            Statement id_Statement = connection.createStatement();
            ResultSet id_Result = id_Statement.executeQuery(get_next_id);
            java.sql.PreparedStatement statement = connection.prepareStatement(query)) {
            int next_id = 1; // Optional
            if (id_Result.next()) {
                next_id = id_Result.getInt("next_id");
            }

            // STEP 6 - Use statement.setInt/.setString in the format of (int Question Mark Number (1-based indexing), what to replace it with)
            // its like printf but weird
            statement.setInt(1, next_id);
			statement.setInt(2, sess_id);

            int rowsInserted = statement.executeUpdate();
            System.out.println(rowsInserted + " match entered successfully.");
        }
    }

    private static void CREATE_transaction(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - GATHER INPUTS avoid asking for PRIMARY KEYS for non composite keys
        System.out.print("Enter Player ID: ");
        int p_id = s.nextInt();
        System.out.print("Enter Session ID: ");
        int s_id = s.nextInt();
        System.out.print("Enter Number of Matches: ");
        int num_matches = s.nextInt();
        System.out.print("Enter Game Fee: ");
        double g_fee = s.nextDouble();
        System.out.print("Enter Court Fee: ");
        double c_fee = s.nextDouble();
        s.nextLine();
        String status = pickPaymentStatus(s);
        String mode = status.equals("Paid") ? pickPaymentMode(s) : null;

        // STEP 2 - (OPTIONAL: FORMAT INPUTS. Concatenate DD-MM-YYYY etc)

        // STEP 3 - (Get next primary key, doesnt work for composite keys)

        // Step 4 - Set up query (Use '?' for missing values, to be filled up in step 6)
        String query = "INSERT INTO fees " +
                "(player_id, session_id, number_of_matches, game_fee, court_fee, payment_status, payment_mode) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        // STEP 5 - Execute
        try (Connection connection = DriverManager.getConnection(url, username, password);
                java.sql.PreparedStatement statement = connection.prepareStatement(query)) {

            // STEP 6 - Use statement.setInt/.setString in the format of (int Question Mark
            // Number (1-based indexing), what to replace it with)
            // its like printf but weird
            statement.setInt(1, p_id);
            statement.setInt(2, s_id);
            statement.setInt(3, num_matches);
            statement.setDouble(4, g_fee);
            statement.setDouble(5, c_fee);
            statement.setString(6, status);
            statement.setString(7, mode);

            int rowsInserted = statement.executeUpdate();
            System.out.println(rowsInserted + " transaction entered successfully.");
        }
    }

    /*
    VIEW FUNCTIONS
    Add three options - view a single entry, view all, view with custom filter
    */
    private static void VIEW_session(Scanner s, String url, String username, String password) throws Exception {

        System.out.println("Choose Option to View Session");
        System.out.println("[1] View single entry");
        System.out.println("[2] View all");
        System.out.println("[3] View all with filter (Long sessions that lasted longer than a set amount of hours)\n");
        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        String query;

        switch (choice) {
            case 1:
                System.out.print("Enter Session ID: ");
                int session_ID = s.nextInt();
                query = "SELECT * FROM queueing_sessions WHERE session_id = " + session_ID;
                break;
            case 2:
                query = "SELECT * FROM queueing_sessions";
                break;
            case 3:
                System.out.print("Enter minimum session duration in hours: ");
                int minHours = s.nextInt();
                query = "SELECT * FROM queueing_sessions "
                        + "WHERE TIME_TO_SEC(TIMEDIFF(time_out, time_in)) > " + minHours + " * 3600 "
                        + "ORDER BY session_date, time_in";
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(query)) {

            try (ResultSet results = statement.executeQuery()) {
                System.out.printf("%-7s | %-10s | %-50s | %-8s | %-8s%n",
                        "ID", "Date", "Location", "Time In", "Time Out");
                boolean found = false;
                while (results.next()) {
                    found = true;
                    System.out.printf("%-7d | %-10s | %-50s | %-8s | %-8s%n",
                            results.getInt("session_id"),
                            results.getDate("session_date"),
                            results.getString("location_name"),
                            results.getTime("time_in"),
                            results.getTime("time_out"));
                }
                if (!found) {
                    System.out.println("No sessions found.");
                }
            }
        }
    }

    private static void VIEW_player(Scanner s, String url, String username, String password) throws Exception {
        
        // STEP 1 - Prompt user
        System.out.println("Choose Option to View Player");
        System.out.println("[1] View single entry");
        System.out.println("[2] View all");
        System.out.println("[3] View all with filter (Select player list based on skill level)\n");

        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        String query;

        // STEP 2 - Make query
        switch (choice) {
            case 1:
                System.out.print("Enter Player ID: ");
                int id = s.nextInt();
                query = "SELECT * FROM player_record WHERE player_id = " + id;
                break;
            case 2:
                query = "SELECT * FROM player_record";
                break;
            case 3:
                s.nextLine();
                System.out.print("Enter Player Skill Level (Beginner, Intermediate or Advanced): ");
                String level = s.nextLine();

                if (level.equalsIgnoreCase("Advanced") == false && 
                    level.equalsIgnoreCase("Intermediate") == false && 
                    level.equalsIgnoreCase("Beginner") == false) {
                        System.out.println("Invalid skill level.");
                        return;
                    }

                query = "SELECT * FROM player_record WHERE skill_level = '" + level + "'";
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        // STEP 3 - Execute and format
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(query)) {

            try (ResultSet results = statement.executeQuery()) {
                System.out.printf("%-7s | %-20s | %-15s%n",
                        "ID", "Player Name", "Skill Level");
                boolean found = false;
                while (results.next()) {
                    found = true;
                    System.out.printf("%-7s | %-20s | %-15s%n",
                            results.getInt("player_id"),
                            results.getString("player_name"),
                            results.getString("skill_level"));
                }
                if (!found) {
                    System.out.println("No players found.");
                }
            }
        }
    }

    private static void VIEW_team(Scanner s, String url, String username, String password) throws Exception {
        
        // STEP 1 - Prompt user
        System.out.println("Choose Option to View Team");
        System.out.println("[1] View single entry");
        System.out.println("[2] View all");
        System.out.println("[3] View all with filter (Select team list based on team name)\n"); 

        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        String query;

        // STEP 2 - Make query
        switch (choice) {
            case 1:
                System.out.print("Enter Team ID: ");
                int id = s.nextInt();
                query = "SELECT * FROM team WHERE team_id = " + id;
                break;
            case 2:
                query = "SELECT * FROM team";
                break;
            case 3:
                s.nextLine();
				System.out.print("Enter Team Name: ");
                String name = s.nextLine();
                query = "SELECT * FROM team WHERE team_name = '" + name + "' ORDER BY team_id"; // I'll leave this one since team table filter is still undefined -Lance
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        // STEP 3 - Execute and format
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(query)) {

            try (ResultSet results = statement.executeQuery()) {
                System.out.printf("%-7s | %-20s%n",
                        "ID", "Team Name");
                boolean found = false;
                while (results.next()) {
                    found = true;
                    System.out.printf("%-7s | %-20s%n",
                            results.getInt("team_id"),
                            results.getString("team_name"));
                }
                if (!found) {
                    System.out.println("No teams found.");
                }
            }
        }
    }

	private static void VIEW_partners(Scanner s, String url, String username, String password) throws Exception {
        
        // STEP 1 - Prompt user
        System.out.println("Choose Option to View Partners");
        System.out.println("[1] View single entry (by Team ID, Player ID, Match ID)");
        System.out.println("[2] View all");
        System.out.println("[3] View all with filter (Select partners list based on match_id)\n");

        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        String query;

        // STEP 2 - Make query
        switch (choice) {
            case 1:
                System.out.print("Enter Team ID: ");
       			int t_id = s.nextInt();
        		System.out.print("Enter Player ID: ");
        		int p_id = s.nextInt();
        		System.out.print("Enter Match ID: ");
        		int m_id = s.nextInt();
                query = "SELECT * FROM team_partners WHERE team_id = " + t_id + " AND player_id = " + p_id + " AND match_id = " + m_id;
                break;
            case 2:
                query = "SELECT * FROM team_partners ORDER BY match_id, team_id, player_id";
                break;
            case 3:
                System.out.print("Enter Match ID: ");
                m_id = s.nextInt();
                query = "SELECT * FROM team_partners WHERE match_id = " + m_id + " ORDER BY team_id, player_id";
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        // STEP 3 - Execute and format
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(query)) {

            try (ResultSet results = statement.executeQuery()) {
                System.out.printf("%-10s | %-10s | %-10s | %-15s%n",
								  "Team ID", "Player ID", "Match ID", "Result");
                boolean found = false;
                while (results.next()) {
                    found = true;
                    System.out.printf("%-10s | %-10s | %-10s | %-15s%n",
									 results.getInt("team_id"),
									 results.getInt("player_id"),
                          			 results.getInt("match_id"),
									 results.getString("is_winner"));
                }
                if (!found) {
                    System.out.println("No team partners found.");
                }
            }
        }
    }

	private static void VIEW_match(Scanner s, String url, String username, String password) throws Exception {
        
        // STEP 1 - Prompt user
        System.out.println("Choose Option to View Match");
        System.out.println("[1] View single entry");
        System.out.println("[2] View all");
        System.out.println("[3] View all with filter (Select match list based on session id)\n"); 
        System.out.print("Enter your choice: ");

        int choice = s.nextInt();
        String query;

        // STEP 2 - Make query
        switch (choice) {
            case 1:
                System.out.print("Enter Match ID: ");
                int id = s.nextInt();
                query = "SELECT * FROM queueing_match WHERE match_id = " + id;
                break;
            case 2:
                query = "SELECT * FROM queueing_match ORDER BY match_id";
                break;
            case 3:
				System.out.print("Enter Session ID: ");
                id = s.nextInt();
                query = "SELECT * FROM queueing_match WHERE session_id = " + id + " ORDER BY match_id"; 
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        // STEP 3 - Execute and format
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(query)) {

            try (ResultSet results = statement.executeQuery()) {
                System.out.printf("%-15s | %-15s%n",
                        "Match ID", "Session ID");
                boolean found = false;
                while (results.next()) {
                    found = true;
                    System.out.printf("%-15s | %-15s%n",
                            results.getInt("match_id"),
                            results.getInt("session_id"));
                }
                if (!found) {
                    System.out.println("No match found.");
                }
            }
        }
    }

    private static void VIEW_fees(Scanner s, String url, String username, String password) throws Exception {

        // STEP 1 - Prompt user
        System.out.println("Choose Option to View Fee");
        System.out.println("[1] View all fees and transactions of a single player");
        System.out.println("[2] View all");
        System.out.println("[3] View all with filter (Select fee records based on payment status)\n");
        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        String query;

        // STEP 2 - Make query
        switch (choice) {
            case 1:
                System.out.print("Enter Player ID: ");
                int id = s.nextInt();
                System.out.print("Enter Session ID: ");
                int s_id = s.nextInt();
                query = "SELECT * FROM fees WHERE player_id = " + id + " AND session_id = " + s_id;
                break;
            case 2:
                query = "SELECT * FROM fees";
                break;
            case 3:
                s.nextLine();
                System.out.print("Enter payment status: ");
                String status = s.nextLine();

                if (status.equalsIgnoreCase("Paid") == false &&
                    status.equalsIgnoreCase("Unpaid") == false) {
                    System.out.println("Invalid payment status.");
                    return;
                }

                query = "SELECT * FROM fees WHERE payment_status = '" + status + "'";
                break;

            default:
                System.out.println("Invalid option.");
                return;
        }

        // STEP 3 - Execute and format
        try (Connection connection = DriverManager.getConnection(url, username, password);
                PreparedStatement statement = connection.prepareStatement(query)) {

            try (ResultSet results = statement.executeQuery()) {
                System.out.printf("%-9s | %-10s | %-7s | %-8s | %-9s | %-14s | %-13s%n",
                        "Player ID", "Session ID", "Matches", "Game Fee", "Court Fee", "Payment Status", "Payment Mode");
                boolean found = false;
                while (results.next()) {
                    found = true;
                    System.out.printf("%-9d | %-10d | %-7d | %-8.2f | %-9.2f | %-14s | %-13s%n",
                            results.getInt("player_id"),
                            results.getInt("session_id"),
                            results.getInt("number_of_matches"),
                            results.getDouble("game_fee"),
                            results.getDouble("court_fee"),
                            results.getString("payment_status"),
                            results.getString("payment_mode"));
                }
                if (!found) {
                    System.out.println("No transaction found.");
                }
            }
        }
    }
    
    /*
    UPDATE FUNCTIONS
    Display the thing first before updating in a while loop YASSS
    */
    private static void UPDATE_session(Scanner s, String url, String username, String password) throws Exception {
        System.out.print("Select SESSION ID to view and update: ");

        int id = s.nextInt();
        String view_query = "SELECT * FROM queueing_sessions WHERE session_id = " + id;

        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(view_query)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No sessions found.");
                        return;
                    }
                    System.out.printf("%-7s | %-10s | %-50s | %-8s | %-8s%n",
                            "ID", "Date", "Location", "Time In", "Time Out");
                    System.out.printf("%-7d | %-10s | %-50s | %-8s | %-8s%n",
                            results.getInt("session_id"),
                            results.getDate("session_date"),
                            results.getString("location_name"),
                            results.getTime("time_in"),
                            results.getTime("time_out"));
                }
            }

            boolean quit = false;
            while (!quit) {
                System.out.println("Select which to update");
                System.out.println("[1] session_date");
                System.out.println("[2] location_name");
                System.out.println("[3] time_in");
                System.out.println("[4] time_out");
                System.out.println("[5] QUIT");

                int choice = s.nextInt();
                s.nextLine();
                String query;

                switch (choice) {
                    case 1:
                        query = "UPDATE queueing_sessions SET session_date = ? WHERE session_id = ?";
                        System.out.print("Enter new date (YYYY-MM-DD): ");
                        break;
                    case 2:
                        query = "UPDATE queueing_sessions SET location_name = ? WHERE session_id = ?";
                        System.out.print("Enter new location name: ");
                        break;
                    case 3:
                        query = "UPDATE queueing_sessions SET time_in = ? WHERE session_id = ?";
                        System.out.print("Enter new time in (HH:mm:ss): ");
                        break;
                    case 4:
                        query = "UPDATE queueing_sessions SET time_out = ? WHERE session_id = ?";
                        System.out.print("Enter new time out (HH:mm:ss): ");
                        break;
                    case 5:
                        quit = true;
                        continue;
                    default:
                        System.out.println("Invalid option.");
                        continue;
                }

                String value = s.nextLine();
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, value);
                    statement.setInt(2, id);
                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated == 0) {
                        System.out.println("No session updated.");
                    } else {
                        System.out.println("Session updated successfully.");
                    }
                }
            }
        }
    }

    private static void UPDATE_player(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - Prompt
        System.out.print("Select PLAYER ID to view and update: ");

        int id = s.nextInt();

        // STEP 2 - Format the View Query
        String view_query = "SELECT * FROM player_record WHERE player_id = " + id;

        // STEP 3 - Display the record
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(view_query)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No players found found.");
                        return;
                    }
                    // Print header 
                    System.out.printf("%-7s | %-20s | %-15s%n",
                        "ID", "Player Name", "Skill Level");

                    // print body
                    System.out.printf("%-7s | %-20s | %-15s%n",
                            results.getInt("player_id"),
                            results.getString("player_name"),
                            results.getString("skill_level"));
                }
            }


            // STEP 4 - Prompt which to update
            boolean quit = false;
            while (!quit) {
                System.out.println("Select which to update");
                System.out.println("[1] player_name");
                System.out.println("[2] skill_level");
                System.out.println("[3] QUIT");
     

                int choice = s.nextInt();
                s.nextLine();
                String query;
                String value = null;

                switch (choice) {
                    case 1:
                        query = "UPDATE player_record SET player_name = ? WHERE player_id = ?";
                        System.out.print("Enter new Player Name: ");
                        break;
                    case 2:
                        query = "UPDATE player_record SET skill_level = ? WHERE player_id = ?";
                        value = pickSkillLevel(s);
                        break;
                    case 3:
                        quit = true;
                        continue;
                    default:
                        System.out.println("Invalid option.");
                        continue;
                }

                if (value == null) {
                    value = s.nextLine();
                }

                // STEP 5 - Execute
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, value);
                    statement.setInt(2, id);
                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated == 0) {
                        System.out.println("No player updated.");
                    } else {
                        System.out.println("Player updated successfully.");
                    }
                }
            }
        }
    }

    private static void UPDATE_team(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - Prompt
        System.out.print("Select TEAM ID to view and update: ");

        int id = s.nextInt();

        // STEP 2 - Format the View Query
        String view_query = "SELECT * FROM team WHERE team_id = " + id;

        // STEP 3 - Display the record
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(view_query)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No teams found.");
                        return;
                    }
                    // Print header 
                    System.out.printf("%-7s | %-20s%n",
                        "ID", "Team Name");

                    // print body
                    System.out.printf("%-7s | %-20s%n",
                            results.getInt("team_id"),
                            results.getString("team_name"));
                }
            }


            // STEP 4 - Prompt which to update
            boolean quit = false;
            while (!quit) {
                System.out.println("Select which to update");
                System.out.println("[1] team_name");
                System.out.println("[2] QUIT");
     

                int choice = s.nextInt();
                s.nextLine();
                String query;

                switch (choice) {
                    case 1:
                        query = "UPDATE team SET team_name = ? WHERE team_id = ?";
                        System.out.print("Enter new team name: ");
                        break;
                    case 2:
                        quit = true;
                        continue;
                    default:
                        System.out.println("Invalid option.");
                        continue;
                }

                String value = s.nextLine();

                // STEP 5 - Execute
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, value);
                    statement.setInt(2, id);
                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated == 0) {
                        System.out.println("No team updated.");
                    } else {
                        System.out.println("Team updated successfully.");
                    }
                }
            }
        }
    }

	private static void UPDATE_partners(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - Prompt
        System.out.print("Enter Team ID: ");
        int t_id = s.nextInt();
        System.out.print("Enter Player ID: ");
        int p_id = s.nextInt();
        System.out.print("Enter Match ID: ");
        int m_id = s.nextInt();
        s.nextLine();

        // STEP 2 - Format the View Query
        String view_query = "SELECT * FROM team_partners WHERE team_id = " + t_id + " AND player_id = " + p_id + " AND match_id = " + m_id;

        // STEP 3 - Display the record
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(view_query)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No team partners found.");
                        return;
                    }
                    // Print header 
                    System.out.printf("%-10s | %-10s | %-10s | %-15s%n",
								  "Team ID", "Player ID", "Match ID", "Result");

                    // print body
                    System.out.printf("%-10s | %-10s | %-10s | %-15s%n",
									 results.getInt("team_id"),
									 results.getInt("player_id"),
                          			 results.getInt("match_id"),
									 results.getString("is_winner"));
                }
            }


            // STEP 4 - Prompt which to update
            boolean quit = false;
            while (!quit) {
                System.out.println("Select which to update");
                System.out.println("[1] is_winner");
                System.out.println("[2] QUIT");
     

                int choice = s.nextInt();
                s.nextLine();
                String query;
                String value;

                switch (choice) {
                    case 1:
                        query = "UPDATE team_partners SET is_winner = ? WHERE team_id = ? AND player_id = ? AND match_id = ?";
                        value = pickResult(s);
                        break;                
                    case 2:
                        quit = true;
                        continue;
                    default:
                        System.out.println("Invalid option.");
                        continue;
                }

                // STEP 5 - Execute
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, value);
                    statement.setInt(2, t_id);   
                    statement.setInt(3, p_id);   
                    statement.setInt(4, m_id); 
                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated == 0) {
                        System.out.println("No team partners updated.");
                    } else {
                        System.out.println("Team Partners updated successfully.");
                    }
                }
            }
        }
    }

	private static void UPDATE_match(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - Prompt
        System.out.print("Select MATCH ID to view and update: ");

        int id = s.nextInt();

        // STEP 2 - Format the View Query
        String view_query = "SELECT * FROM queueing_match WHERE match_id = " + id;

        // STEP 3 - Display the record
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(view_query)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No transaction found.");
                        return;
                    }
                    // Print header 
                    System.out.printf("%-15s | %-15s%n",
                        "Match ID", "Session ID");

                    // print body
                    System.out.printf("%-15s | %-15s%n",
                            results.getInt("match_id"),
                            results.getInt("session_id"));
                }
            }

            // STEP 4 - Prompt which to update
            boolean quit = false;
            while (!quit) {
                System.out.println("Select which to update");
                System.out.println("[1] session_id");
                System.out.println("[2] QUIT");
     

                int choice = s.nextInt();
                s.nextLine();
                String query;

                switch (choice) {
                    case 1:
                        query = "UPDATE queueing_match SET session_id = ? WHERE match_id = ?";
                        System.out.print("Enter new Session ID: ");
                        break;
                    case 2:
                        quit = true;
                        continue;
                    default:
                        System.out.println("Invalid option.");
                        continue;
                }

                String value = s.nextLine();

                // STEP 5 - Execute
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, value);
                    statement.setInt(2, id);
                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated == 0) {
                        System.out.println("No match updated.");
                    } else {
                        System.out.println("Match updated successfully.");
                    }
                }
            }
        }
    }

    private static void UPDATE_fee(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1 - Prompt
        System.out.print("Select PLAYER ID to view and update: ");

        int id = s.nextInt();
        System.out.print("Select SESSION ID to view and update: ");
        int s_id = s.nextInt();

        // STEP 2 - Format the View Query
        String view_query = "SELECT * FROM fees WHERE player_id = " + id + " AND session_id = " + s_id;

        // STEP 3 - Display the record
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(view_query)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No transaction found.");
                        return;
                    }
                    System.out.printf("%-9s | %-10s | %-7s | %-8s | %-9s | %-14s | %-13s%n",
                            "Player ID", "Session ID", "Matches", "Game Fee", "Court Fee", "Payment Status", "Payment Mode");
                    System.out.printf("%-9d | %-10d | %-7d | %-8.2f | %-9.2f | %-14s | %-13s%n",
                            results.getInt("player_id"),
                            results.getInt("session_id"),
                            results.getInt("number_of_matches"),
                            results.getDouble("game_fee"),
                            results.getDouble("court_fee"),
                            results.getString("payment_status"),
                            results.getString("payment_mode"));
                }
            }

            // STEP 4 - Prompt which to update
            boolean quit = false;
            while (!quit) {
                System.out.println("Select which to update");
                System.out.println("[1] number_of_matches");
                System.out.println("[2] game_fee");
                System.out.println("[3] court_fee");
                System.out.println("[4] payment_status");
                System.out.println("[5] payment_mode");
                System.out.println("[6] QUIT");

                int choice = s.nextInt();
                s.nextLine();
                String query;
                String value = null;

                switch (choice) {
                    case 1:
                        query = "UPDATE fees SET number_of_matches = ? WHERE player_id = ? AND session_id = ?";
                        System.out.print("Enter new number of matches: ");
                        break;
                    case 2:
                        query = "UPDATE fees SET game_fee = ? WHERE player_id = ? AND session_id = ?";
                        System.out.print("Enter new game fee: ");
                        break;
                    case 3:
                        query = "UPDATE fees SET court_fee = ? WHERE player_id = ? AND session_id = ?";
                        System.out.print("Enter new court fee: ");
                        break;
                    case 4:
                        query = "UPDATE fees SET payment_status = ? WHERE player_id = ? AND session_id = ?";
                        value = pickPaymentStatus(s);
                        break;
                    case 5:
                        query = "UPDATE fees SET payment_mode = ? WHERE player_id = ? AND session_id = ?";
                        value = pickPaymentMode(s);
                        break;
                    case 6:
                        quit = true;
                        continue;
                    default:
                        System.out.println("Invalid option.");
                        continue;
                }

                if (value == null) {
                    value = s.nextLine();
                }

                // STEP 5 - Execute
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, value);
                    statement.setInt(2, id);
                    statement.setInt(3, s_id);
                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated == 0) {
                        System.out.println("No transaction updated.");
                    } else {
                        System.out.println("Transaction updated successfully.");
                    }
                }
            }
        }
    }
    
    /*
    DELETE FUNCTIONS
    Display the thing to be deleted and then delete
    */
    // Deletes the row; if other records still reference it, MySQL's foreign keys block it
    private static void deleteIfUnreferenced(Connection connection, String query, String name) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            if (statement.executeUpdate() == 0) {
                System.out.println("No " + name + " deleted.");
            } else {
                System.out.println(name.substring(0, 1).toUpperCase() + name.substring(1) + " deleted successfully.");
            }
        } catch (Exception e) {
            System.out.println("Cannot delete this " + name + ": other records (matches, partners or fees) still reference it Delete those first...");
        }
    }

    private static void DELETE_session(Scanner s, String url, String username, String password) throws Exception {
        System.out.print("Select SESSION ID to view and delete: ");
        int id = s.nextInt();
        String query_view = "SELECT * FROM queueing_sessions WHERE session_id = " + id;
        String query_delete = "DELETE FROM queueing_sessions WHERE session_id = " + id;

        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(query_view)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No sessions found.");
                        return;
                    }
                    System.out.printf("%-7s | %-10s | %-50s | %-8s | %-8s%n",
                            "ID", "Date", "Location", "Time In", "Time Out");
                    System.out.printf("%-7d | %-10s | %-50s | %-8s | %-8s%n",
                            results.getInt("session_id"),
                            results.getDate("session_date"),
                            results.getString("location_name"),
                            results.getTime("time_in"),
                            results.getTime("time_out"));
                }
            }

            deleteIfUnreferenced(connection, query_delete, "session");
        }
    }

    private static void DELETE_player(Scanner s, String url, String username, String password) throws Exception {

        // STEP 1 - Prompt
        System.out.print("Select PLAYER ID to view and delete: ");
        int id = s.nextInt();
        String query_view = "SELECT * FROM player_record WHERE player_id = " + id;
        String query_delete = "DELETE FROM player_record WHERE player_id = " + id;

        // STEP 2 - Execute the View
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(query_view)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No player found.");
                        return;
                    }
                    // Print header 
                    System.out.printf("%-7s | %-20s | %-15s%n",
                        "ID", "Player Name", "Skill Level");

                    // print body
                    System.out.printf("%-7s | %-20s | %-15s%n",
                            results.getInt("player_id"),
                            results.getString("player_name"),
                            results.getString("skill_level"));
                }
            }

            // STEP 3 - Execute the Delete
            deleteIfUnreferenced(connection, query_delete, "player");
        }
    }

    private static void DELETE_team(Scanner s, String url, String username, String password) throws Exception {

        // STEP 1 - Prompt
        System.out.print("Select TEAM ID to view and delete: ");
        int id = s.nextInt();
        String query_view = "SELECT * FROM team WHERE team_id = " + id;
        String query_delete = "DELETE FROM team WHERE team_id = " + id;

        // STEP 2 - Execute the View
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(query_view)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No team found.");
                        return;
                    }
                    // Print header 
                    System.out.printf("%-7s | %-20s%n",
                        "ID", "Team Name");

                    // print body
                    System.out.printf("%-7s | %-20s%n",
                            results.getInt("team_id"),
                            results.getString("team_name"));
                }
            }

            // STEP 3 - Execute the Delete
            deleteIfUnreferenced(connection, query_delete, "team");
        }
    }

	private static void DELETE_partners(Scanner s, String url, String username, String password) throws Exception {

        // STEP 1 - Prompt
		System.out.print("Select Team ID to view and delete: ");
        int t_id = s.nextInt();
        System.out.print("Select Player ID to view and delete: ");
        int p_id = s.nextInt();
        System.out.print("Select Match ID to view and delete: ");
        int m_id = s.nextInt();
  
        String query_view = "SELECT * FROM team_partners WHERE team_id = " + t_id + " AND player_id = " + p_id + " AND match_id = " + m_id;
        String query_delete = "DELETE FROM team_partners WHERE team_id = " + t_id + " AND player_id = " + p_id + " AND match_id = " + m_id;

        // STEP 2 - Execute the View
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(query_view)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No team partners found.");
                        return;
                    }
                    // Print Header
                    System.out.printf("%-10s | %-10s | %-10s | %-15s%n",
								  "Team ID", "Player ID", "Match ID", "Result");
                    // Print Contents
                    System.out.printf("%-10s | %-10s | %-10s | %-15s%n",
									 results.getInt("team_id"),
									 results.getInt("player_id"),
                          			 results.getInt("match_id"),
									 results.getString("is_winner"));
                }
            }

            // STEP 3 - Execute the Delete
            try (PreparedStatement statement = connection.prepareStatement(query_delete)) {
                if (statement.executeUpdate() == 0) {
                    System.out.println("No team partners deleted.");
                } else {
                    System.out.println("Team partners deleted successfully.");
                }
            }
        }
    }

	 private static void DELETE_match(Scanner s, String url, String username, String password) throws Exception {

        // STEP 1 - Prompt
        System.out.print("Select MATCH ID to view and delete: ");
        int id = s.nextInt();
        String query_view = "SELECT * FROM queueing_match WHERE match_id = " + id;
        String query_delete = "DELETE FROM queueing_match WHERE match_id = " + id;

        // STEP 2 - Execute the View
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(query_view)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No match found.");
                        return;
                    }
                    // Print header 
                    System.out.printf("%-15s | %-15s%n",
                        "Match ID", "Session ID");
                    // Print contents
                    System.out.printf("%-15s | %-15s%n",
                            results.getInt("match_id"),
                            results.getInt("session_id"));
                }
            }

            // STEP 3 - Execute the Delete
            deleteIfUnreferenced(connection, query_delete, "match");
        }
    }

    private static void DELETE_transaction(Scanner s, String url, String username, String password) throws Exception {

        // STEP 1 - Prompt
        System.out.print("Select PLAYER ID to view and delete: ");
        int id = s.nextInt();
        System.out.print("Select SESSION ID to view and delete: ");
        int s_id = s.nextInt();
        String query_view = "SELECT * FROM fees WHERE player_id = " + id + " AND session_id = " + s_id;
        String query_delete = "DELETE FROM fees WHERE player_id = " + id + " AND session_id = " + s_id;

        // STEP 2 - Execute the View
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement statement = connection.prepareStatement(query_view)) {
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        System.out.println("No transaction found.");
                        return;
                    }

                    System.out.printf("%-9s | %-10s | %-7s | %-8s | %-9s | %-14s | %-13s%n",
                            "Player ID", "Session ID", "Matches", "Game Fee", "Court Fee", "Payment Status", "Payment Mode");
                    System.out.printf("%-9d | %-10d | %-7d | %-8.2f | %-9.2f | %-14s | %-13s%n",
                            results.getInt("player_id"),
                            results.getInt("session_id"),
                            results.getInt("number_of_matches"),
                            results.getDouble("game_fee"),
                            results.getDouble("court_fee"),
                            results.getString("payment_status"),
                            results.getString("payment_mode"));
                }
            }

            // STEP 3 - Execute the Delete
            try (PreparedStatement statement = connection.prepareStatement(query_delete)) {
                if (statement.executeUpdate() == 0) {
                    System.out.println("No transaction deleted.");
                } else {
                    System.out.println("Transaction deleted successfully.");
                }
            }
        }
    }

    /*
    REPORTS una yaha
    */
    private static void court_and_match_report(Scanner s, String url, String username, String password) throws Exception {
         // STEP 1, SET UP YOUR INPUTS
        System.out.print("Enter Year: ");
        int year = s.nextInt();
        System.out.print("Enter Month: ");
        int month = s.nextInt();
        
        // STEP 2 WRITE YO QUERY DOWN
        String query =
                "SELECT qs.session_id, qs.session_date, qs.location_name, " +
                "qs.time_in, qs.time_out, " +
                "ROUND(TIME_TO_SEC(TIMEDIFF(qs.time_out, qs.time_in)) / 3600, 2) AS rental_hours, " +
                "COUNT(DISTINCT qm.match_id) AS num_matches " +
                "FROM queueing_sessions qs " +
                "LEFT JOIN queueing_match qm ON qs.session_id = qm.session_id " +
                "WHERE YEAR(qs.session_date) = " + year + " " +
                "AND MONTH(qs.session_date) = "  + month + " " +
                "GROUP BY qs.session_id, qs.session_date, qs.location_name, qs.time_in, qs.time_out " +
                "ORDER BY num_matches DESC";

       
        try (Connection connection = DriverManager.getConnection(url, username, password);

            Statement statement = connection.createStatement();
            ResultSet results = statement.executeQuery(query)) {

            // STEP 3 PRINT AND FORMAT
            // for padding and alignment LMAOO
            System.out.printf("%-7s | %-10s | %-50s | %12s | %7s%n",
                    "ID", "Date", "Location", "Rental Hours", "Matches");
            while (results.next()) {
                System.out.printf("%-7d | %-10s | %-50s | %12.2f | %7d%n",
                        results.getInt("session_id"),
                        results.getDate("session_date"),
                        results.getString("location_name"),
                        results.getDouble("rental_hours"),
                        results.getInt("num_matches")
                    );
            }
        }
    }

    private static void queueing_master_billing_report(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1, SET UP YOUR INPUTS
        System.out.print("Enter Year: ");
        int year = s.nextInt();
        System.out.print("Enter Month: ");
        int month = s.nextInt();

        // STEP 2 WRITE YO QUERY DOWN
        String query = "SELECT p.player_name, p.player_id, qs.session_id, qs.session_date, " +
                "f.number_of_matches, f.game_fee, f.court_fee, f.total_fees " +
                "FROM fees f " +
                "JOIN player_record p ON f.player_id = p.player_id " +
                "JOIN queueing_sessions qs ON f.session_id = qs.session_id " +
                "WHERE YEAR(qs.session_date) = " + year + " " +
                "AND MONTH(qs.session_date) = " + month + " " +
                "ORDER BY qs.session_id, p.player_name";

        try (Connection connection = DriverManager.getConnection(url, username, password);
			 
                Statement statement = connection.createStatement();
                ResultSet results = statement.executeQuery(query)) {

            // STEP 3 PRINT AND FORMAT

            System.out.printf("%-20s | %-9s | %-7s | %-10s | %-7s | %-8s | %-9s | %-10s%n",
                    "Player", "Player ID", "Session", "Date", "Matches", "Game Fee", "Court Fee", "Total Fees");
            while (results.next()) {
                System.out.printf("%-20s | %-9d | %-7d | %-10s | %-7d | %-8.2f | %-9.2f | %-10.2f%n",
                        results.getString("player_name"),
                        results.getInt("player_id"),
                        results.getInt("session_id"),
                        results.getDate("session_date"),
                        results.getInt("number_of_matches"),
                        results.getDouble("game_fee"),
                        results.getDouble("court_fee"),
                        results.getDouble("total_fees"));

            }
        }
    }

    private static void player_match_history_report(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1, SET UP YOUR INPUTS
        System.out.print("Enter Year: ");
        int year = s.nextInt();
        System.out.print("Enter Month: ");
        int month = s.nextInt();

         // STEP 2 WRITE YO QUERY DOWN
        String query = 
            "WITH player_win_rate AS ( " +  
                "SELECT		p.player_id, p.skill_level, " +
							"ROUND((SUM(tp.is_winner='Winner')/COUNT(tp.match_id))*100, 2) as win_rate " +
                "FROM		player_record p " +
                "JOIN		team_partners tp ON p.player_id = tp.player_id " +
                "JOIN		queueing_match qm ON tp.match_id = qm.match_id " +
                "JOIN		queueing_sessions qs ON qm.session_id = qs.session_id " +
                "WHERE		YEAR(qs.session_date) = " + year + " " +
                            "AND MONTH(qs.session_date) = " + month + " " +
				"GROUP BY	p.player_id, p.skill_level " +
            ") " +
            "SELECT pr.player_id, pr.player_name, pw.skill_level, pw.win_rate " +
            "FROM player_win_rate pw " +
            "JOIN player_record pr ON pw.player_id=pr.player_id " +
            "ORDER BY win_rate DESC";

        try (Connection connection = DriverManager.getConnection(url, username, password);

            Statement statement = connection.createStatement();
            ResultSet results = statement.executeQuery(query)) {

            // STEP 4 PRINT AND FORMAT

            System.out.printf("%-7s | %-20s | %-15s | %10s%n",
                "ID", "Player Name", "Skill Level", "Win Rate");
            while (results.next()) {
                System.out.printf("%-7s | %-20s | %-15s | %10s%n",
                    results.getInt("player_id"),
                    results.getString("player_name"),
                    results.getString("skill_level"),
                    results.getString("win_rate")
                    );
            }
                    
        }
    }

    private static void skill_session_report(Scanner s, String url, String username, String password) throws Exception {
        // STEP 1, SET UP YOUR INPUTS
        System.out.print("Enter Year: ");
        int year = s.nextInt();
        System.out.print("Enter Month: ");
        int month = s.nextInt();

         // STEP 2 WRITE YO QUERY DOWN
        String query = 
            "WITH player_win_rate AS ( " +
                "SELECT		p.player_id, p.skill_level, " +
                            "ROUND((SUM(tp.is_winner='Winner')/COUNT(tp.match_id))*100, 2) as win_rate " +
                "FROM		player_record p " +
                "JOIN		team_partners tp ON p.player_id = tp.player_id " +
                "JOIN		queueing_match qm ON tp.match_id = qm.match_id " +
                "JOIN		queueing_sessions qs ON qm.session_id = qs.session_id " +
                "WHERE		YEAR(qs.session_date) = " + year + " " +
                            "AND MONTH(qs.session_date) = " + month + " " +
                "GROUP BY	p.player_id, p.skill_level " +
                "ORDER BY	p.player_id" +
            ") " +
            "SELECT		skill_level, COUNT(player_id) AS total_players, " +
                        "ROUND(AVG(win_rate), 2) AS avg_win_rate " +
            "FROM		player_win_rate " +
            "GROUP BY	skill_level";

        try (Connection connection = DriverManager.getConnection(url, username, password);

            Statement statement = connection.createStatement();
            ResultSet results = statement.executeQuery(query)) {

            // STEP 4 PRINT AND FORMAT

            System.out.printf("%-15s | %-15s | %20s%n",
                    "Skill Level", "Total Players", "Average Win Rate");
            while (results.next()) {
                System.out.printf("%-15s | %-15s | %20s%n",
                        results.getString("skill_level"),
                        results.getInt("total_players"),
                        results.getString("avg_win_rate")
                    );
            }
        }
    }

    private static void CREATE_menu(Scanner s, String url, String username, String password) throws Exception {
        System.out.println("CREATE Menu");
        System.out.println("[1] Create Session");
        System.out.println("[2] Create Player");
        System.out.println("[3] Create Team");
        System.out.println("[4] Create Partners");
        System.out.println("[5] Create Match");
        System.out.println("[6] Create Transaction");
        System.out.println("[7] Back to Main Menu");
        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1:
                CREATE_session(s, url, username, password);
                break;
            case 2:
                CREATE_player(s, url, username, password);
                break;
            case 3:
                CREATE_team(s, url, username, password);
                break;
            case 4:
                CREATE_partners(s, url, username, password);
                break;
            case 5:
                CREATE_match(s, url, username, password);
                break;
            case 6:
                CREATE_transaction(s, url, username, password);
                break;
            case 7:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    private static void VIEW_menu(Scanner s, String url, String username, String password) throws Exception {
        System.out.println("VIEW Menu");
        System.out.println("[1] View Sessions");
        System.out.println("[2] View Players");
        System.out.println("[3] View Teams");
        System.out.println("[4] View Partners");
        System.out.println("[5] View Matches");
        System.out.println("[6] View Transactions");
        System.out.println("[7] Back to Main Menu");
        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1:
                VIEW_session(s, url, username, password);
                break;
            case 2:
                VIEW_player(s, url, username, password);
                break;
            case 3:
                VIEW_team(s, url, username, password);
                break;
            case 4:
                VIEW_partners(s, url, username, password);
                break;
            case 5:
                VIEW_match(s, url, username, password);
                break;
            case 6:
                VIEW_fees(s, url, username, password);
                break;
            case 7:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    public static void UPDATE_menu(Scanner s, String url, String username, String password) throws Exception {
        System.out.println("UPDATE Menu");
        System.out.println("[1] Update Sessions");
        System.out.println("[2] Update Players");
        System.out.println("[3] Update Teams");
        System.out.println("[4] Update Partners");
        System.out.println("[5] Update Matches");
        System.out.println("[6] Update Fees");
        System.out.println("[7] Back to Main Menu");
        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1:
                UPDATE_session(s, url, username, password);
                break;
            case 2:
                UPDATE_player(s, url, username, password);
                break;
            case 3:
                UPDATE_team(s, url, username, password);
                break;
            case 4:
                UPDATE_partners(s, url, username, password);
                break;
            case 5:
                UPDATE_match(s, url, username, password);
                break;
            case 6:
                UPDATE_fee(s, url, username, password);
                break;
            case 7:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    public static void DELETE_menu(Scanner s, String url, String username, String password) throws Exception {
        System.out.println("DELETE Menu");
        System.out.println("[1] Delete Sessions");
        System.out.println("[2] Delete Players");
        System.out.println("[3] Delete Teams");
        System.out.println("[4] Delete Partners");
        System.out.println("[5] Delete Matches");
        System.out.println("[6] Delete Transactions");
        System.out.println("[7] Back to Main Menu");
        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1:
                DELETE_session(s, url, username, password);
                break;
            case 2:
                DELETE_player(s, url, username, password);
                break;
            case 3:
                DELETE_team(s, url, username, password);
                break;
            case 4:
                DELETE_partners(s, url, username, password);
                break;
            case 5:
                DELETE_match(s, url, username, password);
                break;
            case 6:
                DELETE_transaction(s, url, username, password);
                break;
            case 7:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    public static void REPORT_menu(Scanner s, String url, String username, String password) throws Exception {
        System.out.println("REPORT Menu");
        System.out.println("[1] Court and Match Report");
        System.out.println("[2] Queueing Master Billing Report");
        System.out.println("[3] Player Match History Report");
        System.out.println("[4] Skill Session Report");
        System.out.println("[5] Back to Main Menu");
        System.out.print("Enter your choice: ");
        int choice = s.nextInt();
        s.nextLine();
        switch (choice) {
            case 1:
                court_and_match_report(s, url, username, password);
                break;
            case 2:
                queueing_master_billing_report(s, url, username, password);
                break;
            case 3:
                player_match_history_report(s, url, username, password);
                break;
            case 4:
                skill_session_report(s, url, username, password);
                break;
            case 5:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }
    public static void main(String[] args) throws Exception {
        // LOG IN CODE
        String url = "jdbc:mysql://localhost:3306/badmintonDB";
        String username = "root";
        String password = "ASSWORD";
        Scanner s = new Scanner(System.in);

        // main loop
        boolean running = true;
        int choice;

        while (running) {
            System.out.println("Badminton Database Simulator\n");
            System.out.println("[1] CREATE");
            System.out.println("[2] READ");
            System.out.println("[3] UPDATE");
            System.out.println("[4] DELETE");
            System.out.println("[5] Report");
            System.out.println("[6] EXIT");
            System.out.print("Enter your choice: ");
            choice = s.nextInt();
            switch (choice) {
                case 1:
                    CREATE_menu(s, url, username, password);
                    break;
                case 2:
                    VIEW_menu(s, url, username, password);
                    break;
                case 3:
                    UPDATE_menu(s, url, username, password);
                    break;
                case 4:
                    DELETE_menu(s, url, username, password);
                    break;
                case 5:
                    REPORT_menu(s, url, username, password);
                    break;
                case 6:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

       
    }
}
