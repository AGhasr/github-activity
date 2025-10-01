import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

public class GitHubActivityCLI {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: GitHubActivityCLI <username>");
            return;
        }
        String username = args[0];
        String apiUrl = "https://api.github.com/users/" + username + "/events";

        try {
            URL url = new URL(apiUrl);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("User-Agent", "Java-CLI-App");

            int responseCode = con.getResponseCode();
            if (responseCode != 200) {
                System.out.println("Error: HTTP " + responseCode + ".");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            String json = response.toString();
//            System.out.println(json);
            String[] events = json.split("\\},\\{");
//            for (String event : events) {
//                System.out.println(event);
//                System.out.println("-------------");
//            }
            for (int i = 0; i < Math.min(5, events.length); i++) { // show first 5
                String event = events[i];

                if (event.contains("\"type\":\"PushEvent\"")) {
                    String repo = extract(event, "\"name\":\"", "\"");
                    String commits = extract(event, "\"size\":", ",");
                    System.out.println("- Pushed " + commits + " commits to " + repo);
                } else if (event.contains("\"type\":\"IssuesEvent\"")) {
                    String repo = extract(event, "\"name\":\"", "\"");
                    System.out.println("- Opened a new issue in " + repo);
                } else if (event.contains("\"type\":\"WatchEvent\"")) {
                    String repo = extract(event, "\"name\":\"", "\"");
                    System.out.println("- Starred " + repo);
                } else if (event.contains("\"type\":\"ForkEvent\"")) {
                    String repo = extract(event, "\"name\":\"", "\"");
                    System.out.println("- Forked " + repo);
                }
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());        }
    }

    private static String extract(String text, String start, String end) {
        int startIndex = text.indexOf(start);
        if (startIndex == -1) return "";
        startIndex += start.length();
        int endIndex = text.indexOf(end, startIndex);
        if (endIndex == -1) return text.substring(startIndex);
        return text.substring(startIndex, endIndex);
    }
}
