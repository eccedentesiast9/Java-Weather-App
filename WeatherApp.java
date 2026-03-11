import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class WeatherApp extends JFrame {

    private JTextField cityField;
    private JButton searchButton, clearButton, unitToggle;
    private JLabel titleLabel, tempLabel, humidityLabel, conditionLabel, statusLabel;

    private boolean isCelsius = true;


    private String apiKey = "031439b0a6128db4d20f8fc95ae7cb3f";

    public WeatherApp() {
        super("Weather App");
        initializeUI();
        setupListeners();
    }

    private void initializeUI() {

        setSize(450,450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.gridx = 0;
        gbc.gridy = 0;

        titleLabel = new JLabel("Real Time Weather App");
        titleLabel.setFont(new Font("Arial",Font.BOLD,24));
        add(titleLabel,gbc);

        gbc.gridy++;

        JPanel searchPanel = new JPanel();

        cityField = new JTextField(15);

        searchButton = new JButton("Search");
        clearButton = new JButton("Clear");

        searchPanel.add(cityField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        add(searchPanel,gbc);

        gbc.gridy++;

        tempLabel = new JLabel("-- °C");
        tempLabel.setFont(new Font("Arial",Font.BOLD,40));
        add(tempLabel,gbc);

        gbc.gridy++;

        conditionLabel = new JLabel("Weather Condition");
        conditionLabel.setFont(new Font("Arial",Font.PLAIN,18));
        add(conditionLabel,gbc);

        gbc.gridy++;

        humidityLabel = new JLabel("Humidity: -- %");
        add(humidityLabel,gbc);

        gbc.gridy++;

        statusLabel = new JLabel("Ready");
        add(statusLabel,gbc);

        gbc.gridy++;

        unitToggle = new JButton("°C");
        add(unitToggle,gbc);

    }

    private void setupListeners() {

        searchButton.addActionListener(e -> fetchWeather());

        cityField.addActionListener(e -> fetchWeather());

        clearButton.addActionListener(e -> {

            cityField.setText("");
            tempLabel.setText("-- °C");
            humidityLabel.setText("Humidity: -- %");
            conditionLabel.setText("Weather Condition");
            statusLabel.setText("Cleared");

        });

        unitToggle.addActionListener(e -> {

            isCelsius = !isCelsius;

            if(isCelsius)
                unitToggle.setText("°C");
            else
                unitToggle.setText("°F");

        });

    }

    private void fetchWeather() {

        String city = cityField.getText();

        if(city.isEmpty()){

            statusLabel.setText("Enter a city name");
            return;

        }

        statusLabel.setText("Fetching weather...");

        try{

            String unit = isCelsius ? "metric" : "imperial";

            String urlString =
                    "https://api.openweathermap.org/data/2.5/weather?q="
                            + city
                            + "&appid="
                            + apiKey
                            + "&units="
                            + unit;

            URL url = new URL(urlString);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(conn.getInputStream()));

            String line;
            String response = "";

            while((line = reader.readLine()) != null){

                response += line;

            }

            reader.close();

            String temp = response.split("\"temp\":")[1].split(",")[0];
            String humidity = response.split("\"humidity\":")[1].split(",")[0];
            String weather = response.split("\"main\":\"")[1].split("\"")[0];

            if(isCelsius)
                tempLabel.setText(temp + " °C");
            else
                tempLabel.setText(temp + " °F");

            humidityLabel.setText("Humidity: " + humidity + " %");
            conditionLabel.setText(weather);

            statusLabel.setText("Weather Updated");

        }

        catch(Exception ex){

            statusLabel.setText("Error fetching weather");

        }

    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            WeatherApp app = new WeatherApp();
            app.setVisible(true);

        });

    }

}