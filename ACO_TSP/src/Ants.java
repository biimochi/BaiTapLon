
import java.util.Arrays;
import java.util.Random;

public class Ants {
    int[] tour; //thu tu cac thanh pho
    boolean[] visited; //cac thanh pho da di qua
    double tourLength; //do dai chuyen di

    public Ants(int nCities){
        this.tour = new int[nCities];
        this.visited = new boolean[nCities];
        this.tourLength =  Double.POSITIVE_INFINITY;
    }

    //Reset kien cho 1 vong lap moi
    public void reset(int startCity) {
        Arrays.fill(visited, false); //Gan toan bo visited bang false
        visited[startCity] = true; //thanh pho bat dau coi nhu con kien da di qua
        tour[0] = startCity; //bat dau tu startCity

        //Dat cac buoc tiep theo la -1
        for (int i = 1; i < tour.length; i++) {
            tour[i] = -1;
        }

        tourLength = Double.POSITIVE_INFINITY;
    }

        public void buildTour(double[][] pheromone, double [][] distances, double a, double b, Random random){
            int nCities = distances.length;
            int currentCity = tour[0];

            for(int step = 1; step < nCities; step++){
                int nextCity = selectnextCity(currentCity, pheromone, distances, a, b, random);
                tour[step] = nextCity;
                visited[nextCity] = true;
                currentCity = nextCity;
            }
        }

        //Chon thanh pho tiep theo theo xac suat
        private int selectnextCity(int currentCity, double[][] pheromone, double[][] distances, double a, double b, Random random){
            int nCities = distances.length;
            double[] probabilities = new double[nCities];
            double sum = 0;

            //Tinh suc hap dan cho moi thanh pho chua tham
            for (int city = 0; city < nCities; city++) {
                if(!visited[city] && city != currentCity){
                    double tau = Math.pow(pheromone[currentCity][city], a);
                    double eta = 0;
                    if(distances[currentCity][city] > 0){
                        eta = Math.pow(1.0 / distances[currentCity][city], b);
                    }
                    probabilities[city] = tau * eta;
                    sum = sum + probabilities[city];
                }
                else {
                    probabilities[city] = 0;
                }
            }

            if(sum == 0){
                int city;
                do {
                    city = random.nextInt(nCities);
                }
                while(visited[city] || city == currentCity);
                return city;
            }

            //Chuan hoa va quay rolette
            double r = random.nextDouble();
            double cumulative = 0;
            for (int city = 0; city < nCities; city++) {
                if (probabilities[city] > 0) {
                    cumulative += probabilities[city] / sum;
                    if (r <= cumulative) {
                        return city;
                    }
                }
            }

            //Du phong do loi so thuc
            for (int city = nCities - 1; city >= 0; city--) {
                if (!visited[city] && city != currentCity) {
                    return city;
                }
            }

            //Return 0 tranh loi
            return 0;
        }

    //Tinh do dai tour
    public double calculateTourLength(double[][] distances) {
        double length = 0.0;
        int nCities = tour.length;

        for (int i = 0; i < nCities - 1; i++) {
            length += distances[tour[i]][tour[i + 1]];
        }
        // quay về thành phố đầu
        length += distances[tour[nCities - 1]][tour[0]];

        this.tourLength = length;
        return length;
    }
}
