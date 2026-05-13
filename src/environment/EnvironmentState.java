package environment;

public class EnvironmentState {

    // Core environmental classification
    private String biome;            // forest, desert, urban, coastal, mountain
    private String weather;          // clear, rain, storm, snow
    private String timeOfDay;        // morning, afternoon, evening, night

    // Physical conditions
    private double temperature;      // Celsius
    private int humidity;            // Percentage (0–100)

    // Tactical flags
    private boolean nearWater;
    private boolean highGround;
    private boolean hostilePresence;

    // --- Constructors ---
    public EnvironmentState() {
    }

    // --- Getters & Setters ---
    public String getBiome() { return biome; }
    public void setBiome(String biome) { this.biome = biome; }

    public String getWeather() { return weather; }
    public void setWeather(String weather) { this.weather = weather; }

    public String getTimeOfDay() { return timeOfDay; }
    public void setTimeOfDay(String timeOfDay) { this.timeOfDay = timeOfDay; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }

    public boolean isNearWater() { return nearWater; }
    public void setNearWater(boolean nearWater) { this.nearWater = nearWater; }

    public boolean isHighGround() { return highGround; }
    public void setHighGround(boolean highGround) { this.highGround = highGround; }

    public boolean isHostilePresence() { return hostilePresence; }
    public void setHostilePresence(boolean hostilePresence) { this.hostilePresence = hostilePresence; }
}
