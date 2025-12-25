import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;

public class ChartUtils {

    // Đọc results.csv, tính thời gian trung bình theo nCities và vẽ biểu đồ runtime
    public static void saveRuntimeChartFromCsv(String csvPath, String outputPng) throws Exception {
        // Đọc CSV
        BufferedReader br = new BufferedReader(new FileReader(csvPath));
        String header = br.readLine(); // bỏ dòng tiêu đề

        // Map: nCities -> list(timeMs)
        Map<Integer, List<Double>> map = new TreeMap<>();

        String line;
        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(",");
            if (parts.length < 5) continue;

            int nCities = Integer.parseInt(parts[1].trim());  // cột nCities
            double timeMs = Double.parseDouble(parts[4].trim()); // cột timeMs

            map.computeIfAbsent(nCities, k -> new ArrayList<>()).add(timeMs);
        }
        br.close();

        // Tính trung bình
        int n = map.size();
        double[] xs = new double[n];
        double[] ys = new double[n];
        int idx = 0;
        for (Map.Entry<Integer, List<Double>> e : map.entrySet()) {
            xs[idx] = e.getKey();
            double sum = 0;
            for (double t : e.getValue()) sum += t;
            ys[idx] = sum / e.getValue().size();
            idx++;
        }

        // Vẽ line chart đơn giản
        saveLineChart(xs, ys,
                "Runtime theo số thành phố (ACO-TSP)",
                "Số thành phố (nCities)",
                "Thời gian trung bình (ms)",
                outputPng);
    }

    public static void saveConvergenceChart(double[] bestPerIter, String outputPng) throws Exception {
        int n = bestPerIter.length;
        double[] xs = new double[n];
        for (int i = 0; i < n; i++) {
            xs[i] = i + 1; // iteration 1..n
        }

        saveLineChart(
                xs,
                bestPerIter,
                "Biểu đồ hội tụ thuật toán ACO",
                "Vòng lặp (iteration)",
                "Best length",
                outputPng
        );
    }

    // Hàm vẽ line chart chung
    private static void saveLineChart(double[] xs, double[] ys,
                                      String title, String xLabel, String yLabel,
                                      String outputPng) throws Exception {

        int width = 800, height = 600;
        int left = 80, right = 40, top = 60, bottom = 80;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // nền
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // title
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (width - tw) / 2, top - 20);

        int plotX1 = left;
        int plotY1 = top;
        int plotX2 = width - right;
        int plotY2 = height - bottom;
        int plotW = plotX2 - plotX1;
        int plotH = plotY2 - plotY1;

        // khung
        g.setColor(Color.LIGHT_GRAY);
        g.drawRect(plotX1, plotY1, plotW, plotH);

        double minX = Arrays.stream(xs).min().orElse(0);
        double maxX = Arrays.stream(xs).max().orElse(1);
        double minY = Arrays.stream(ys).min().orElse(0);
        double maxY = Arrays.stream(ys).max().orElse(1);
        if (minY == maxY) { minY -= 1; maxY += 1; }

        // trục
        g.setColor(Color.BLACK);
        g.drawLine(plotX1, plotY2, plotX2, plotY2); // X
        g.drawLine(plotX1, plotY1, plotX1, plotY2); // Y

        // nhãn trục
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        int xlw = g.getFontMetrics().stringWidth(xLabel);
        g.drawString(xLabel, (width - xlw) / 2, height - 30);
        g.drawString(yLabel, 10, (height / 2));

        // ticks đơn giản
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int ticks = 5;
        // X ticks
        for (int i = 0; i <= ticks; i++) {
            double t = minX + i * (maxX - minX) / ticks;
            int x = (int) (plotX1 + (t - minX) / (maxX - minX) * plotW);
            g.setColor(Color.GRAY);
            g.drawLine(x, plotY2, x, plotY2 + 5);
            String lbl = String.format("%.0f", t);
            int w = g.getFontMetrics().stringWidth(lbl);
            g.setColor(Color.BLACK);
            g.drawString(lbl, x - w / 2, plotY2 + 20);
        }
        // Y ticks
        for (int i = 0; i <= ticks; i++) {
            double t = minY + i * (maxY - minY) / ticks;
            int y = (int) (plotY2 - (t - minY) / (maxY - minY) * plotH);
            g.setColor(Color.GRAY);
            g.drawLine(plotX1 - 5, y, plotX1, y);
            String lbl = String.format("%.1f", t);
            int w = g.getFontMetrics().stringWidth(lbl);
            g.setColor(Color.BLACK);
            g.drawString(lbl, plotX1 - 10 - w, y + 4);
        }

        // vẽ đường
        g.setColor(Color.BLUE);
        for (int i = 0; i < xs.length - 1; i++) {
            int x1 = (int) (plotX1 + (xs[i] - minX) / (maxX - minX) * plotW);
            int y1 = (int) (plotY2 - (ys[i] - minY) / (maxY - minY) * plotH);
            int x2 = (int) (plotX1 + (xs[i + 1] - minX) / (maxX - minX) * plotW);
            int y2 = (int) (plotY2 - (ys[i + 1] - minY) / (maxY - minY) * plotH);
            g.drawLine(x1, y1, x2, y2);
            g.fillOval(x1 - 3, y1 - 3, 6, 6);
        }
        // điểm cuối
        int lx = (int) (plotX1 + (xs[xs.length - 1] - minX) / (maxX - minX) * plotW);
        int ly = (int) (plotY2 - (ys[ys.length - 1] - minY) / (maxY - minY) * plotH);
        g.fillOval(lx - 3, ly - 3, 6, 6);

        g.dispose();
        ImageIO.write(img, "png", new File(outputPng));
        System.out.println("Đã lưu biểu đồ: " + outputPng);
    }
}

