import java.io.File;
import java.io.PrintWriter;

public class Main {

    public static void main(String[] args) throws Exception {
            //Danh sách 10 file dữ liệu
            String[] datasets = {
                    "data/ds01_20.txt",
                    "data/ds02_30.txt",
                    "data/ds03_40.txt",
                    "data/ds04_50.txt",
                    "data/ds05_60.txt",
                    "data/ds06_70.txt",
                    "data/ds07_80.txt",
                    "data/ds08_90.txt",
                    "data/ds09_100.txt",
                    "data/ds10_120.txt"
            };

            //Tham số ACO (giữ cố định)
            int nAnts = 10;
            int nIterations = 50;
            double a = 1.0; //Muc do anh huong cua pheromone
            double b = 5.0; // Muc do anh huong cua heuristic = 1/distance
            double evaporation = 0.5; // He so bay hoi => Tranh phu thuoc qua nhieu ao nghiem cu
            double Q = 500.0; //Hang so tinh luong pheromone cap nhat

            // Mỗi dataset chạy nhiều lần để lấy thống kê
            int runsPerDataset = 10; //Moi file chay 10 lan => Cho ket qua co the khac nhau

            // Ghi kết quả ra CSV
            // File sẽ nằm ở working directory của chương trình
            try (PrintWriter out = new PrintWriter("results.csv")) {

                // Header cột
                out.println("dataset,nCities,run,bestLength,timeMs,bestTour");

                // Lap lai 10 dataset
                for (String file : datasets) {
                    //Neu khong thay file se in thong bao => Tranh loi FileNotFoundException
                    if (!new File(file).exists()) {
                        System.out.println("Khong tim thay file: " + file);
                        System.out.println("-----------------------------------");
                        continue;
                    }

                    Cities[] cities = DataLoader.load(file);
                    double[][] distances = buildDistanceMatrix(cities);

                    // Chạy nhiều lần
                    for (int run = 1; run <= runsPerDataset; run++) {

                        long t0 = System.nanoTime();

                        ACO_TSP_Solver solver = new ACO_TSP_Solver(
                                distances, nAnts, nIterations, a, b, evaporation, Q
                        );

                        solver.setVerbose(false); //tat log de tranh qua nhieu output

                        int[] bestTour = solver.solve();
                        double bestLength = solver.getBestLength(); //Tra ev tour tot nhat

                        // Vẽ biểu đồ hội tụ cho 1 trường hợp demo
                        if (file.equals("data/ds01_20.txt") && run == 1) {
                            try {
                                double[] history = solver.getBestHistory();
                                ChartUtils.saveConvergenceChart(history, "convergence_chart.png");
                            } catch (Exception exChart) {
                                System.err.println("Loi khi ve bieu do hoi tu: " + exChart.getMessage());
                            }
                        }

                        //In ket qua ra man hinh
                        System.out.println("Best length: " + bestLength);
                        System.out.println("Best tour: " + tourToString(bestTour));

                        printTourCost(cities, bestTour, distances);

                        long timeMs = (System.nanoTime() - t0) / 1_000_000; //Thoi gian chay

                        String tourText = tourToText(bestTour);

                        // Ghi 1 dòng CSV
                        out.println(file + "," + cities.length + "," + run + "," + bestLength + "," + timeMs + "," + tourText);

                        // In ra màn hình
                        System.out.println("Saved -> " + file + " | run=" + run + " | best=" + bestLength + " | " + timeMs + "ms");
                    }

                    System.out.println("-----------------------------------");
                }
            }catch (Exception e) {
                System.err.println("Loi khi chay dataset " + e.getMessage());
                e.printStackTrace();
            }


        try {
            ChartUtils.saveRuntimeChartFromCsv("results.csv", "runtime_chart.png");
        } catch (Exception e) {
            System.err.println("Loi khi ve bieu do runtime: " + e.getMessage());
        }
    }

        //Chuyen tour thanh chuoi
        private static String tourToText ( int[] tour){
            if (tour == null) return "";
            StringBuilder sb = new StringBuilder(); //Ghep cac chi so thanh pho thanh chuoi
            for (int i = 0; i < tour.length; i++) {
                sb.append(tour[i]);
                if (i < tour.length - 1) sb.append("-");
            }
            return sb.toString();
        }

        //Ma tran khoang cach
        private static double[][] buildDistanceMatrix (Cities[]cities){
            int n = cities.length;
            double[][] distances = new double[n][n]; // Ma tran n x n
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    distances[i][j] = (i == j) ? 0.0 : cities[i].Distance(cities[j]);
                }
            }
            return distances;
        }

        //In chi phi
        private static void printTourCost (Cities[]cities,int[] tour, double[][] distances){
            if (tour == null || tour.length == 0) {
                System.out.println("Tour rong");
                return;
            }

            double total = 0.0;
            System.out.println("Best tour:");
            for (int i = 0; i < tour.length - 1; i++) {
                int from = tour[i];
                int to = tour[i + 1];
                double cost = distances[from][to];
                total += cost;

                System.out.printf("  %s -> %s | cost = %.4f | sum = %.4f%n",
                        cities[from], cities[to], cost, total);
            }

            // Quay về điểm xuất phát
            int last = tour[tour.length - 1];
            int first = tour[0];
            double back = distances[last][first];
            total += back;

            System.out.printf("  %s -> %s | cost = %.4f | sum = %.4f%n",
                    cities[last], cities[first], back, total);

            System.out.printf("Total = %.4f%n", total);
        }

        //In tour ra man hinh
        private static String tourToString ( int[] tour){
            if (tour == null) return "null";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < tour.length; i++) {
                sb.append(tour[i]);
                if (i < tour.length - 1) sb.append(" -> ");
            }
            if (tour.length > 0) sb.append(" -> ").append(tour[0]);
            return sb.toString();
        }
}
