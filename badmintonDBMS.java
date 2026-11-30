import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;
// java -cp ".;C:\rav\zzMisc\mysql-connector-j-26.10.0\mysql-connector-j-26.10.0.jar" badmintonDBMS
public class badmintonDBMS {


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
                "FROM queueingsessions qs " +
                "LEFT JOIN queueing_match qm ON qs.session_id = qm.session_id " +
                "WHERE YEAR(qs.session_date) = " + year + " " +
                "AND MONTH(qs.session_date) = "  + month + " " +
                "GROUP BY qs.session_id, qs.session_date, qs.location_name, qs.time_in, qs.time_out " +
                "ORDER BY qs.session_date, qs.time_in";

       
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
        String query = "SELECT * FROM *";

        try (Connection connection = DriverManager.getConnection(url, username, password);

            Statement statement = connection.createStatement();
            ResultSet results = statement.executeQuery(query)) {

            // STEP 4 PRINT AND FORMAT

            System.out.printf("");
            while (results.next()) {
                System.out.printf(""

                    );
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
            "WITH player_win_rate AS (" +  
                "SELECT		p.player_id, p.skill_level," +
							"ROUND((SUM(tp.is_winner='Winner')/COUNT(tp.match_id))*100, 2) as win_rate" +
                "FROM		playerrecord p" +
                "JOIN		team_partners tp ON p.player_id = tp.player_id" +
                "JOIN		queueing_match qm ON tp.match_id = qm.match_id" +
                "JOIN		queueingsessions qs ON qm.session_id = qs.session_id" +
                "WHERE		YEAR(qs.session_date) = " + year + " " +
                            "AND MONTH(qs.session_date) = " + month + " " +
				"GROUP BY	p.player_id, p.skill_level" +
                "ORDER BY	p.player_id" +
            ")" +
            
            "SELECT pr.player_name, pw.win_rate" +
            "FROM player_win_rate pw" +
            "JOIN playerrecord pr ON pw.player_id=pr.player_id;";

        try (Connection connection = DriverManager.getConnection(url, username, password);

            Statement statement = connection.createStatement();
            ResultSet results = statement.executeQuery(query)) {

            // STEP 4 PRINT AND FORMAT

            System.out.printf("%-15s | %-10s%n",
                    "Player Name", "Win Rate");
            while (results.next()) {
                System.out.printf("%-15s | %-15s | %20s%n",
                        results.getString("player_name"),
                        results.getInt("win_rate")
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
                "FROM		playerrecord p " +
                "JOIN		team_partners tp ON p.player_id = tp.player_id " +
                "JOIN		queueing_match qm ON tp.match_id = qm.match_id " +
                "JOIN		queueingsessions qs ON qm.session_id = qs.session_id " +
                "WHERE		YEAR(qs.session_date) = " + year + " " +
                            "AND MONTH(qs.session_date) = " + month + " " +
                "GROUP BY	p.player_id, p.skill_level " +
                "ORDER BY	p.player_id" +
            ")" +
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
                        results.getInt("avg_win_rate")
                    );
            }
        }
    }
    public static void main(String[] args) throws Exception {
        // LOG IN CODE
        String url = "jdbc:mysql://localhost:3306/badmintonDB";
        String username = "root";
        String password = "poopoo";
        Scanner s = new Scanner(System.in);

        court_and_match_report(s, url, username, password);

       
    }
}
