import java.util.Random;

public class EnvironmentalMonitoringSystem {

    static class Monitor extends Thread {
        String sensor;
        int delay;
        int normal = 0, warning = 0, critical = 0;
        Random random = new Random();

        Monitor(String sensor, int delay) {
            this.sensor = sensor;
            this.delay = delay;
        }

        public void run() {
            for (int i = 1; i <= 10; i++) {
                int value;
                String status;

                if (sensor.equals("Temperature")) {
                    value = 10 + random.nextInt(31); // 10-40
                    status = (value < 18 || value > 30) ? "WARNING" : "NORMAL";
                } else if (sensor.equals("Humidity")) {
                    value = 10 + random.nextInt(81); // 10-90
                    status = (value < 30 || value > 70) ? "WARNING" : "NORMAL";
                } else {
                    value = random.nextInt(301); // AQI 0-300
                    if (value > 200) status = "CRITICAL";
                    else if (value > 100) status = "WARNING";
                    else status = "NORMAL";
                }

                if (status.equals("NORMAL")) normal++;
                else if (status.equals("WARNING")) warning++;
                else critical++;

                System.out.println(sensor + " reading " + i + ": "
                        + value + " - " + status);

                if (!status.equals("NORMAL")) {
                    System.out.println("ALERT: Check " + sensor + " level!");
                }

                if (i < 10) {
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException e) {
                        System.out.println(sensor + " thread interrupted.");
                        return;
                    }
                }
            }
        }
    }

    static class TemperatureMonitor extends Monitor {
        TemperatureMonitor() { super("Temperature", 1000); }
    }

    static class HumidityMonitor extends Monitor {
        HumidityMonitor() { super("Humidity", 2000); }
    }

    static class AirQualityMonitor extends Monitor {
        AirQualityMonitor() { super("Air Quality", 3000); }
    }

    public static void main(String[] args) {
        TemperatureMonitor temperature = new TemperatureMonitor();
        HumidityMonitor humidity = new HumidityMonitor();
        AirQualityMonitor air = new AirQualityMonitor();

        temperature.start();
        humidity.start();
        air.start();

        try {
            temperature.join();
            humidity.join();
            air.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted.");
            return;
        }

        System.out.println("\n===== FINAL REPORT =====");
        showReport("Temperature", temperature);
        showReport("Humidity", humidity);
        showReport("Air Quality", air);

        int alerts = temperature.warning + humidity.warning + air.warning
                + temperature.critical + humidity.critical + air.critical;

        System.out.println("Total readings: 30");
        System.out.println("Total alerts: " + alerts);
    }

    static void showReport(String name, Monitor m) {
        System.out.println(name + " - Total: "
                + (m.normal + m.warning + m.critical)
                + ", Normal: " + m.normal
                + ", Warning: " + m.warning
                + ", Critical: " + m.critical);
    }
}